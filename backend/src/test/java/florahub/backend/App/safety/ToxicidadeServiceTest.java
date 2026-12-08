package florahub.backend.App.safety;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ToxicidadeServiceTest {

    @Mock
    private ToxicidadePlantaRepository repository;

    @InjectMocks
    private ToxicidadeService service;

    private static final EstimativaToxicidade IA_DIZ_SEGURA = new EstimativaToxicidade(
            NivelToxicidade.NAO_TOXICA, NivelToxicidade.NAO_TOXICA, null, null);

    private ToxicidadePlanta registro(NivelToxicidade caes, NivelToxicidade gatos) {
        ToxicidadePlanta registro = new ToxicidadePlanta();
        registro.setCaes(caes);
        registro.setGatos(gatos);
        registro.setFonte("ASPCA");
        return registro;
    }

    @Test
    void baseCuradaTemPrioridadeSobreAIa() {
        when(repository.findFirstByNomeCientificoIgnoreCase("epipremnum aureum"))
                .thenReturn(Optional.of(registro(NivelToxicidade.TOXICA, NivelToxicidade.TOXICA)));

        AvaliacaoToxicidade avaliacao = service.avaliar("Epipremnum aureum 'Golden'", "Epipremnum", 0.9, IA_DIZ_SEGURA);

        assertThat(avaliacao.getGatos()).isEqualTo(NivelToxicidade.TOXICA);
        assertThat(avaliacao.getVerificado()).isTrue();
        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.PERIGO);
    }

    @Test
    void encontraPeloGeneroQuandoAEspecieNaoEstaNaBase() {
        when(repository.findFirstByGeneroIgnoreCaseAndAplicaAoGeneroTrue("philodendron"))
                .thenReturn(Optional.of(registro(NivelToxicidade.TOXICA, NivelToxicidade.TOXICA)));

        AvaliacaoToxicidade avaliacao = service.avaliar("Philodendron hederaceum", null, 0.8, IA_DIZ_SEGURA);

        assertThat(avaliacao.getVerificado()).isTrue();
        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.PERIGO);
    }

    @Test
    void estimativaDaIaNuncaResultaEmSegura() {
        AvaliacaoToxicidade avaliacao = service.avaliar("Planta rara", "Planta", 0.95, IA_DIZ_SEGURA);

        assertThat(avaliacao.getVerificado()).isFalse();
        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.ATENCAO);
    }

    @Test
    void semEstimativaDaIaTudoFicaDesconhecido() {
        AvaliacaoToxicidade avaliacao = service.avaliar("Planta rara", "Planta", 0.95, null);

        assertThat(avaliacao.getCaes()).isEqualTo(NivelToxicidade.DESCONHECIDA);
        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.ATENCAO);
    }

    @Test
    void plantaNaoToxicaVerificadaComBoaConfiancaESegura() {
        when(repository.findFirstByNomeCientificoIgnoreCase("chlorophytum comosum"))
                .thenReturn(Optional.of(registro(NivelToxicidade.NAO_TOXICA, NivelToxicidade.NAO_TOXICA)));

        AvaliacaoToxicidade avaliacao = service.avaliar("Chlorophytum comosum", "Chlorophytum", 0.9, null);

        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.SEGURA);
        assertThat(AuxilioRapido.para(avaliacao)).isNull();
    }

    @Test
    void plantaNaoToxicaComIdentificacaoIncertaFicaEmAtencao() {
        when(repository.findFirstByNomeCientificoIgnoreCase("chlorophytum comosum"))
                .thenReturn(Optional.of(registro(NivelToxicidade.NAO_TOXICA, NivelToxicidade.NAO_TOXICA)));

        AvaliacaoToxicidade avaliacao = service.avaliar("Chlorophytum comosum", "Chlorophytum", 0.3, null);

        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.ATENCAO);
        assertThat(RecomendacaoSeguranca.mensagem(avaliacao)).hasValueSatisfying(
                mensagem -> assertThat(mensagem).contains("identificação"));
    }

    @Test
    void auxilioRapidoIndicaVeterinarioQuandoSoGatosCorremRisco() {
        when(repository.findFirstByGeneroIgnoreCaseAndAplicaAoGeneroTrue("Lilium"))
                .thenReturn(Optional.of(registro(NivelToxicidade.NAO_TOXICA, NivelToxicidade.TOXICA)));

        AvaliacaoToxicidade avaliacao = service.avaliar("Lilium longiflorum", "Lilium", 0.9, null);
        AuxilioRapido auxilio = AuxilioRapido.para(avaliacao);

        assertThat(avaliacao.getNivelAlerta()).isEqualTo(NivelAlerta.PERIGO);
        assertThat(auxilio.contatos()).containsExactly(AuxilioRapido.VETERINARIO);
        assertThat(RecomendacaoSeguranca.mensagem(avaliacao)).hasValue(
                "Tóxica para gatos. Mantenha em local alto ou fechado, fora do alcance, e recolha folhas e flores caídas.");
    }
}
