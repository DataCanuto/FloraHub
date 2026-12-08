package florahub.backend.App.recommendation;

/**
 * Origem de uma informação exibida ao usuário. url pode ser null quando não há página para linkar.
 */
public record FonteDTO(
        String nome,
        String url
) {
}
