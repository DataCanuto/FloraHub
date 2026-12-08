package florahub.backend.App.recommendation;

import florahub.backend.App.medicinal.UsoFitoterapico;

import java.util.Arrays;
import java.util.List;

/**
 * Uso fitoterápico da espécie segundo fonte oficial. encontrado = false quando a espécie
 * não está na base; nesse caso só o aviso vem preenchido.
 */
public record UsoFitoterapicoDTO(
        boolean encontrado,
        String partesUsadas,
        String sintomas,
        String efeitos,
        String contraindicacoes,
        List<String> preparos,
        String aviso,
        FonteDTO fonte
) {

    static final String AVISO = "Informação de referência. Não substitui orientação médica.";
    static final String NAO_ENCONTRADO = "Não encontramos uso fitoterápico registrado em fonte oficial para esta espécie. "
            + "Não use a planta com fins medicinais sem orientação de um profissional de saúde.";

    public static UsoFitoterapicoDTO naoEncontrado() {
        return new UsoFitoterapicoDTO(false, null, null, null, null, List.of(), NAO_ENCONTRADO, null);
    }

    public static UsoFitoterapicoDTO from(UsoFitoterapico uso) {
        List<String> preparos = Arrays.stream(uso.getPreparos().split(",(?![^(]*\\))"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new UsoFitoterapicoDTO(
                true,
                uso.getPartesUsadas(),
                uso.getSintomas(),
                uso.getEfeitos(),
                uso.getContraindicacoes(),
                preparos,
                AVISO,
                new FonteDTO(uso.getFonte() + ", monografia " + uso.getCodigoMonografia(), uso.getUrlFonte())
        );
    }
}
