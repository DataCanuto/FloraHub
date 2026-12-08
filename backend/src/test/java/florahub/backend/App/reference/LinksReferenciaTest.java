package florahub.backend.App.reference;

import florahub.backend.App.recommendation.FonteDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LinksReferenciaTest {

    @Test
    void montaLinksDasTresBasesQuandoONomeFoiConfirmado() {
        List<FonteDTO> links = LinksReferencia.para("Epipremnum aureum", 2868323L, 69223L);

        assertThat(links).extracting(FonteDTO::url).containsExactly(
                "https://www.inaturalist.org/taxa/69223",
                "https://powo.science.kew.org/results?q=Epipremnum%20aureum",
                "https://www.gbif.org/species/2868323");
    }

    @Test
    void semConfirmacaoNasBasesSobraApenasABuscaNoKew() {
        List<FonteDTO> links = LinksReferencia.para("Planta rara", null, null);

        assertThat(links).extracting(FonteDTO::url)
                .containsExactly("https://powo.science.kew.org/results?q=Planta%20rara");
    }

    @Test
    void semNomeCientificoNaoHaLinks() {
        assertThat(LinksReferencia.para(null, null, null)).isEmpty();
    }
}
