package florahub.backend.App.care;

import florahub.backend.App.reference.ReferenciaBotanica;
import florahub.backend.App.reference.ReferenciaBotanicaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlantaServiceReferenciasTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private PlantaRepository plantaRepository;

    @Mock
    private CuidadosPlantaRepository cuidadosPlantaRepository;

    @Mock
    private ReferenciaBotanicaService referenciaBotanicaService;

    private PlantaService service;

    @BeforeEach
    void setUp() {
        service = new PlantaService(chatClientBuilder, plantaRepository, cuidadosPlantaRepository,
                referenciaBotanicaService);
    }

    private Planta planta(String nomeCientifico) {
        Planta planta = new Planta();
        planta.setId(1L);
        planta.setNomeCientifico(nomeCientifico);
        return planta;
    }

    @Test
    void salvaAsReferenciasNaPrimeiraConsulta() {
        Planta planta = planta("Epipremnum aureum");
        when(referenciaBotanicaService.buscar("Epipremnum aureum")).thenReturn(
                new ReferenciaBotanica(2868323L, "Epipremnum aureum (Linden & André) G.S.Bunting", "Araceae",
                        "ACCEPTED", 69223L));
        when(plantaRepository.save(any(Planta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Planta resultado = service.garantirReferencias(planta);

        assertThat(resultado.getGbifKey()).isEqualTo(2868323L);
        assertThat(resultado.getFamilia()).isEqualTo("Araceae");
        assertThat(resultado.getInaturalistTaxonId()).isEqualTo(69223L);
    }

    @Test
    void naoConsultaDeNovoQuandoJaTemReferencias() {
        Planta planta = planta("Epipremnum aureum");
        planta.setGbifKey(2868323L);

        service.garantirReferencias(planta);

        verifyNoInteractions(referenciaBotanicaService);
    }

    @Test
    void naoSalvaQuandoNenhumaBaseRespondeu() {
        Planta planta = planta("Planta rara");
        when(referenciaBotanicaService.buscar("Planta rara")).thenReturn(ReferenciaBotanica.VAZIA);

        service.garantirReferencias(planta);

        verify(plantaRepository, never()).save(any());
    }
}
