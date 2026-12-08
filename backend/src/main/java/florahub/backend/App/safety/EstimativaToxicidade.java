package florahub.backend.App.safety;

/**
 * Estimativa de toxicidade feita pela IA. Só é usada quando a planta não está na base curada.
 */
public record EstimativaToxicidade(
        NivelToxicidade caes,
        NivelToxicidade gatos,
        String principiosToxicos,
        String sintomas
) {
}
