package florahub.backend.App.reference;

import florahub.backend.App.recommendation.FonteDTO;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Monta os links de referência botânica exibidos na aba "Sobre".
 * Só gera link do GBIF e do iNaturalist quando o nome foi confirmado na respectiva base;
 * a busca no POWO (Kew) é sempre montada a partir do nome científico.
 */
public final class LinksReferencia {

    private LinksReferencia() {
    }

    public static List<FonteDTO> para(String nomeCientifico, Long gbifKey, Long inaturalistTaxonId) {
        List<FonteDTO> links = new ArrayList<>();
        if (inaturalistTaxonId != null) {
            links.add(new FonteDTO("iNaturalist: fotos de observações reais",
                    "https://www.inaturalist.org/taxa/" + inaturalistTaxonId));
        }
        if (nomeCientifico != null && !nomeCientifico.isBlank()) {
            links.add(new FonteDTO("POWO, Royal Botanic Gardens, Kew",
                    "https://powo.science.kew.org/results?q="
                            + URLEncoder.encode(nomeCientifico.trim(), StandardCharsets.UTF_8).replace("+", "%20")));
        }
        if (gbifKey != null) {
            links.add(new FonteDTO("GBIF: classificação e ocorrências",
                    "https://www.gbif.org/species/" + gbifKey));
        }
        return List.copyOf(links);
    }
}
