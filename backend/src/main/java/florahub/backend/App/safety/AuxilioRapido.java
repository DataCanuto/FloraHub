package florahub.backend.App.safety;

import java.util.List;

/**
 * Orientações de primeiros socorros e contatos de emergência exibidos quando a planta
 * oferece risco a cães ou gatos (ou o risco não pôde ser descartado).
 */
public record AuxilioRapido(
        String titulo,
        List<String> passos,
        List<ContatoEmergencia> contatos
) {

    static final ContatoEmergencia VETERINARIO = new ContatoEmergencia(
            "Veterinário de emergência", null,
            "Cão ou gato que mastigou ou engoliu a planta, mesmo sem sintomas.");

    private static final List<String> PASSOS = List.of(
            "Afaste o animal da planta e retire da boca os pedaços que ainda estiverem lá.",
            "Não provoque vômito e não dê leite, óleo ou remédios caseiros sem orientação do veterinário.",
            "Se houve contato com a seiva, lave a pele, o pelo e os olhos do animal com bastante água corrente.",
            "Procure um veterinário imediatamente, mesmo que o animal pareça bem.",
            "Leve uma foto ou um pedaço da planta para mostrar ao atendimento.");

    public static AuxilioRapido para(AvaliacaoToxicidade avaliacao) {
        if (avaliacao == null || avaliacao.getNivelAlerta() == null
                || avaliacao.getNivelAlerta() == NivelAlerta.SEGURA) {
            return null;
        }

        String titulo = avaliacao.getNivelAlerta() == NivelAlerta.PERIGO
                ? "Em caso de ingestão ou contato"
                : "Por precaução, se houver ingestão ou contato";

        return new AuxilioRapido(titulo, PASSOS, List.of(VETERINARIO));
    }
}
