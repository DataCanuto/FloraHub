package florahub.backend.App.medicinal;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Procura a espécie na base de usos fitoterápicos oficiais. Não existe fallback para IA:
 * se a espécie não está na base, o app informa que não há registro em fonte oficial.
 */
@Service
public class UsoFitoterapicoService {

    private final UsoFitoterapicoRepository repository;

    public UsoFitoterapicoService(UsoFitoterapicoRepository repository) {
        this.repository = repository;
    }

    /**
     * @param nomeCientifico nome dado pela IA (ex.: "Mentha × piperita L.")
     * @param nomeGbif       nome confirmado no GBIF, quando houver (ex.: "Coleus barbatus (Andrews) Benth.")
     */
    public Optional<UsoFitoterapico> buscar(String nomeCientifico, String nomeGbif) {
        var candidatos = Stream.of(binomio(nomeCientifico), binomio(nomeGbif))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (candidatos.isEmpty()) {
            return Optional.empty();
        }
        return repository.findAll().stream()
                .filter(uso -> candidatos.stream().anyMatch(nome -> corresponde(uso, nome)))
                .findFirst();
    }

    private static boolean corresponde(UsoFitoterapico uso, String binomio) {
        if (binomio.equals(uso.getNomeCientifico())) {
            return true;
        }
        return uso.getSinonimos() != null
                && Arrays.stream(uso.getSinonimos().split(";")).map(String::trim).anyMatch(binomio::equals);
    }

    /** "Mentha × piperita L." -> "mentha piperita"; "Aloe vera (L.) Burm.f." -> "aloe vera". */
    static String binomio(String nomeCientifico) {
        if (nomeCientifico == null || nomeCientifico.isBlank()) {
            return null;
        }
        var tokens = Arrays.stream(nomeCientifico.trim().toLowerCase(Locale.ROOT).replace("×", " ").split("\\s+"))
                .filter(p -> !p.equals("x") && !p.isBlank())
                .toList();
        if (tokens.size() < 2) {
            return null;
        }
        return tokens.get(0) + " " + tokens.get(1);
    }
}
