package florahub.backend.App.recommendation;

import java.util.List;

/**
 * Identificação feita pela IA a partir da foto. referencias são links (iNaturalist, POWO, GBIF)
 * para a pessoa comparar a espécie com outras fotos e fontes botânicas.
 */
public record IdentificacaoDTO(
        String nomePopular,
        String nomeCientifico,
        String genero,
        String especie,
        Boolean aparenciaSaudavel,
        String recomendacaoTratamento,
        Double confianca,
        List<FonteDTO> referencias
) {
}
