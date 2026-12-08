package florahub.backend.App.medicinal;

import florahub.backend.App.recommendation.UsoFitoterapicoDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsoFitoterapicoServiceTest {

    @Mock
    private UsoFitoterapicoRepository repository;

    @InjectMocks
    private UsoFitoterapicoService service;

    private UsoFitoterapico uso(String nomeCientifico, String sinonimos) {
        UsoFitoterapico uso = new UsoFitoterapico();
        uso.setNomeCientifico(nomeCientifico);
        uso.setSinonimos(sinonimos);
        return uso;
    }

    @Test
    void encontraPeloBinomioIgnorandoAutorEHibrido() {
        when(repository.findAll()).thenReturn(List.of(uso("mentha piperita", null)));

        assertThat(service.buscar("Mentha × piperita L.", null)).isPresent();
    }

    @Test
    void encontraPeloSinonimoDaMonografia() {
        when(repository.findAll()).thenReturn(List.of(uso("matricaria chamomilla", "chamomilla recutita;matricaria recutita")));

        assertThat(service.buscar("Matricaria recutita", null)).isPresent();
    }

    @Test
    void encontraPeloNomeDoGbifQuandoAIaUsaOutroNome() {
        when(repository.findAll()).thenReturn(List.of(uso("plectranthus barbatus", "coleus barbatus")));

        assertThat(service.buscar("Boldo sp.", "Coleus barbatus (Andrews) Benth.")).isPresent();
    }

    @Test
    void naoInventaQuandoAEspecieNaoEstaNaBase() {
        when(repository.findAll()).thenReturn(List.of(uso("mentha piperita", null)));

        assertThat(service.buscar("Epipremnum aureum", null)).isEmpty();
    }

    @Test
    void semNomeNaoConsultaABase() {
        assertThat(service.buscar(null, " ")).isEmpty();
        verifyNoInteractions(repository);
    }

    @Test
    void preparosSeparadosSemQuebrarOsParenteses() {
        UsoFitoterapico uso = uso("matricaria chamomilla", null);
        uso.setPreparos("Infusão (chá, inalação, compressa, bochecho), Tintura");
        uso.setFonte("Formulário");
        uso.setCodigoMonografia("FT047-00");
        uso.setUrlFonte("https://exemplo");

        assertThat(UsoFitoterapicoDTO.from(uso).preparos())
                .containsExactly("Infusão (chá, inalação, compressa, bochecho)", "Tintura");
    }
}
