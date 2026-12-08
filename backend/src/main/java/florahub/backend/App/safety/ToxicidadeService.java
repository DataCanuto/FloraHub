package florahub.backend.App.safety;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
public class ToxicidadeService {

    static final double CONFIANCA_MINIMA_PARA_SEGURA = 0.6;
    static final String FONTE_IA = "Estimativa da IA (não verificada)";

    private final ToxicidadePlantaRepository repository;

    public ToxicidadeService(ToxicidadePlantaRepository repository) {
        this.repository = repository;
    }

    /**
     * Procura a planta na base curada (espécie exata e depois gênero inteiro). Se não encontrar,
     * usa a estimativa da IA marcada como não verificada, que nunca resulta em SEGURA.
     */
    public AvaliacaoToxicidade avaliar(String nomeCientifico, String genero, Double confianca,
                                       EstimativaToxicidade estimativaIa) {
        AvaliacaoToxicidade avaliacao = buscarNaBase(nomeCientifico, genero)
                .map(this::daBase)
                .orElseGet(() -> daEstimativa(estimativaIa));

        avaliacao.setNivelAlerta(calcularNivelAlerta(avaliacao, confianca));
        return avaliacao;
    }

    NivelAlerta calcularNivelAlerta(AvaliacaoToxicidade avaliacao, Double confianca) {
        boolean algumaToxica = avaliacao.getCaes() == NivelToxicidade.TOXICA
                || avaliacao.getGatos() == NivelToxicidade.TOXICA;
        if (algumaToxica) {
            return NivelAlerta.PERIGO;
        }

        boolean todasNaoToxicas = avaliacao.getCaes() == NivelToxicidade.NAO_TOXICA
                && avaliacao.getGatos() == NivelToxicidade.NAO_TOXICA;
        boolean identificacaoConfiavel = confianca != null && confianca >= CONFIANCA_MINIMA_PARA_SEGURA;

        if (todasNaoToxicas && Boolean.TRUE.equals(avaliacao.getVerificado()) && identificacaoConfiavel) {
            return NivelAlerta.SEGURA;
        }
        return NivelAlerta.ATENCAO;
    }

    private Optional<ToxicidadePlanta> buscarNaBase(String nomeCientifico, String genero) {
        String binomio = binomio(nomeCientifico);
        Optional<ToxicidadePlanta> porEspecie = binomio == null
                ? Optional.empty()
                : repository.findFirstByNomeCientificoIgnoreCase(binomio);
        if (porEspecie.isPresent()) {
            return porEspecie;
        }

        String generoNormalizado = genero != null && !genero.isBlank()
                ? genero.trim()
                : (binomio == null ? null : binomio.split(" ")[0]);
        if (generoNormalizado == null) {
            return Optional.empty();
        }
        return repository.findFirstByGeneroIgnoreCaseAndAplicaAoGeneroTrue(generoNormalizado);
    }

    /** "Epipremnum aureum 'Golden' (Linden & André)" -> "epipremnum aureum" */
    static String binomio(String nomeCientifico) {
        if (nomeCientifico == null || nomeCientifico.isBlank()) {
            return null;
        }
        String[] partes = nomeCientifico.trim().toLowerCase(Locale.ROOT).split("\\s+");
        if (partes.length < 2) {
            return partes[0];
        }
        return partes[0] + " " + partes[1];
    }

    private AvaliacaoToxicidade daBase(ToxicidadePlanta registro) {
        AvaliacaoToxicidade avaliacao = new AvaliacaoToxicidade();
        avaliacao.setCaes(registro.getCaes());
        avaliacao.setGatos(registro.getGatos());
        avaliacao.setPrincipiosToxicos(registro.getPrincipiosToxicos());
        avaliacao.setSintomas(registro.getSintomas());
        avaliacao.setFonte(registro.getFonte());
        avaliacao.setUrlFonte(registro.getUrlFonte());
        avaliacao.setVerificado(true);
        return avaliacao;
    }

    private AvaliacaoToxicidade daEstimativa(EstimativaToxicidade estimativa) {
        AvaliacaoToxicidade avaliacao = new AvaliacaoToxicidade();
        avaliacao.setCaes(ouDesconhecida(estimativa == null ? null : estimativa.caes()));
        avaliacao.setGatos(ouDesconhecida(estimativa == null ? null : estimativa.gatos()));
        if (estimativa != null) {
            avaliacao.setPrincipiosToxicos(vazioParaNulo(estimativa.principiosToxicos()));
            avaliacao.setSintomas(vazioParaNulo(estimativa.sintomas()));
        }
        avaliacao.setFonte(FONTE_IA);
        avaliacao.setVerificado(false);
        return avaliacao;
    }

    private static NivelToxicidade ouDesconhecida(NivelToxicidade nivel) {
        return nivel == null ? NivelToxicidade.DESCONHECIDA : nivel;
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto;
    }
}
