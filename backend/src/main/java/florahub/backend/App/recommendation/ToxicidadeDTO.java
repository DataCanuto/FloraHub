package florahub.backend.App.recommendation;

import florahub.backend.App.safety.AuxilioRapido;
import florahub.backend.App.safety.AvaliacaoToxicidade;
import florahub.backend.App.safety.NivelAlerta;
import florahub.backend.App.safety.NivelToxicidade;
import florahub.backend.App.safety.RecomendacaoSeguranca;

/**
 * Toxicidade da planta para cães e gatos. verificado = false indica estimativa da IA, sem fonte confirmada.
 */
public record ToxicidadeDTO(
        NivelToxicidade caes,
        NivelToxicidade gatos,
        NivelAlerta nivelAlerta,
        String mensagem,
        String principiosToxicos,
        String sintomas,
        boolean verificado,
        FonteDTO fonte,
        AuxilioRapido auxilioRapido
) {

    public static ToxicidadeDTO from(AvaliacaoToxicidade avaliacao) {
        if (avaliacao == null) {
            return null;
        }
        return new ToxicidadeDTO(
                avaliacao.getCaes(),
                avaliacao.getGatos(),
                avaliacao.getNivelAlerta(),
                RecomendacaoSeguranca.mensagem(avaliacao).orElse(null),
                avaliacao.getPrincipiosToxicos(),
                avaliacao.getSintomas(),
                Boolean.TRUE.equals(avaliacao.getVerificado()),
                new FonteDTO(avaliacao.getFonte(), avaliacao.getUrlFonte()),
                AuxilioRapido.para(avaliacao)
        );
    }
}
