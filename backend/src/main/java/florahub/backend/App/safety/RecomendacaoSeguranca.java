package florahub.backend.App.safety;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Texto da recomendação de segurança (cães e gatos) que entra junto das recomendações de cuidado.
 */
public final class RecomendacaoSeguranca {

    private RecomendacaoSeguranca() {
    }

    public static Optional<String> mensagem(AvaliacaoToxicidade avaliacao) {
        if (avaliacao == null || avaliacao.getNivelAlerta() == null) {
            return Optional.empty();
        }
        return Optional.of(switch (avaliacao.getNivelAlerta()) {
            case PERIGO -> "Tóxica para " + juntar(publicos(avaliacao, NivelToxicidade.TOXICA))
                    + ". Mantenha em local alto ou fechado, fora do alcance, e recolha folhas e flores caídas.";
            case ATENCAO -> mensagemAtencao(avaliacao);
            case SEGURA -> "Não tóxica para cães e gatos segundo " + avaliacao.getFonte() + ".";
        });
    }

    private static String mensagemAtencao(AvaliacaoToxicidade avaliacao) {
        if (!Boolean.TRUE.equals(avaliacao.getVerificado())) {
            return "A toxicidade desta planta não foi confirmada em uma fonte confiável. "
                    + "Por precaução, mantenha fora do alcance de cães e gatos.";
        }
        List<String> semDados = publicos(avaliacao, NivelToxicidade.DESCONHECIDA);
        if (!semDados.isEmpty()) {
            return "Não há dados confirmados de toxicidade para " + juntar(semDados)
                    + ". Por precaução, mantenha fora do alcance.";
        }
        return "A espécie não é tóxica, mas a identificação pela foto não é certeira. "
                + "Confirme a espécie antes de deixar ao alcance de cães e gatos.";
    }

    private static List<String> publicos(AvaliacaoToxicidade avaliacao, NivelToxicidade nivel) {
        List<String> publicos = new ArrayList<>();
        if (avaliacao.getCaes() == nivel) {
            publicos.add("cães");
        }
        if (avaliacao.getGatos() == nivel) {
            publicos.add("gatos");
        }
        return publicos;
    }

    private static String juntar(List<String> itens) {
        if (itens.size() <= 1) {
            return String.join("", itens);
        }
        return String.join(", ", itens.subList(0, itens.size() - 1)) + " e " + itens.get(itens.size() - 1);
    }
}
