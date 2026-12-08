package florahub.backend.App.reference;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

/**
 * Confirma o nome científico identificado pela IA em bases botânicas abertas:
 * GBIF (backbone taxonômico mundial) e iNaturalist (fotos de observações para comparar).
 * Falhas de rede não interrompem a análise: o campo correspondente fica null.
 */
@Service
public class ReferenciaBotanicaService {

    private static final Logger log = LoggerFactory.getLogger(ReferenciaBotanicaService.class);

    /** Abaixo disso o GBIF está "chutando" um nome parecido, então não usamos o resultado. */
    static final int CONFIANCA_MINIMA_GBIF = 90;

    private final RestClient gbif;
    private final RestClient inaturalist;

    public ReferenciaBotanicaService(@Value("${gbif.api.url:https://api.gbif.org/v1}") String gbifUrl,
                                     @Value("${inaturalist.api.url:https://api.inaturalist.org/v1}") String inaturalistUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.gbif = RestClient.builder().baseUrl(gbifUrl).requestFactory(requestFactory).build();
        this.inaturalist = RestClient.builder().baseUrl(inaturalistUrl).requestFactory(requestFactory)
                .defaultHeader("User-Agent", "FloraHub/1.0").build();
    }

    public ReferenciaBotanica buscar(String nomeCientifico) {
        if (nomeCientifico == null || nomeCientifico.isBlank()) {
            return ReferenciaBotanica.VAZIA;
        }
        GbifMatch gbifMatch = consultarGbif(nomeCientifico.trim());
        Long inaturalistId = consultarInaturalist(gbifMatch != null && gbifMatch.canonicalName() != null
                ? gbifMatch.canonicalName()
                : nomeCientifico.trim());

        if (gbifMatch == null) {
            return new ReferenciaBotanica(null, null, null, null, inaturalistId);
        }
        return new ReferenciaBotanica(gbifMatch.usageKey(), gbifMatch.scientificName(), gbifMatch.family(),
                gbifMatch.status(), inaturalistId);
    }

    private GbifMatch consultarGbif(String nomeCientifico) {
        try {
            GbifMatch match = gbif.get()
                    .uri(uri -> uri.path("/species/match")
                            .queryParam("name", nomeCientifico)
                            .queryParam("kingdom", "Plantae")
                            .build())
                    .retrieve()
                    .body(GbifMatch.class);
            return aceitavel(match) ? match : null;
        } catch (Exception e) {
            log.warn("GBIF indisponível para '{}': {}", nomeCientifico, e.getMessage());
            return null;
        }
    }

    static boolean aceitavel(GbifMatch match) {
        return match != null
                && match.usageKey() != null
                && !"NONE".equals(match.matchType())
                && match.confidence() != null
                && match.confidence() >= CONFIANCA_MINIMA_GBIF;
    }

    private Long consultarInaturalist(String nomeCientifico) {
        try {
            InaturalistTaxa taxa = inaturalist.get()
                    .uri(uri -> uri.path("/taxa")
                            .queryParam("q", nomeCientifico)
                            .queryParam("per_page", 5)
                            .build())
                    .retrieve()
                    .body(InaturalistTaxa.class);
            if (taxa == null || taxa.results() == null) {
                return null;
            }
            return taxa.results().stream()
                    .filter(t -> nomeCientifico.equalsIgnoreCase(t.name()))
                    .map(InaturalistTaxon::id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.warn("iNaturalist indisponível para '{}': {}", nomeCientifico, e.getMessage());
            return null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GbifMatch(Long usageKey, String scientificName, String canonicalName, String family,
                     String status, String matchType, Integer confidence) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record InaturalistTaxa(List<InaturalistTaxon> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record InaturalistTaxon(Long id, String name) {
    }
}
