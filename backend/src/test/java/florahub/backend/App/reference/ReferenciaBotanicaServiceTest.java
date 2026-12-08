package florahub.backend.App.reference;

import florahub.backend.App.reference.ReferenciaBotanicaService.GbifMatch;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReferenciaBotanicaServiceTest {

    @Test
    void aceitaCorrespondenciaExataComAltaConfianca() {
        GbifMatch match = new GbifMatch(2868323L, "Epipremnum aureum (Linden & André) G.S.Bunting",
                "Epipremnum aureum", "Araceae", "ACCEPTED", "EXACT", 99);

        assertThat(ReferenciaBotanicaService.aceitavel(match)).isTrue();
    }

    @Test
    void rejeitaCorrespondenciaDeBaixaConfianca() {
        GbifMatch match = new GbifMatch(123L, "Outra planta", "Outra planta", "Araceae", "ACCEPTED", "FUZZY", 70);

        assertThat(ReferenciaBotanicaService.aceitavel(match)).isFalse();
    }

    @Test
    void rejeitaQuandoOGbifNaoEncontrouONome() {
        GbifMatch match = new GbifMatch(null, null, null, null, null, "NONE", 100);

        assertThat(ReferenciaBotanicaService.aceitavel(match)).isFalse();
    }
}
