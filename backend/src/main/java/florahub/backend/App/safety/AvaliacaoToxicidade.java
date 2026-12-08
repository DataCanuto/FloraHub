package florahub.backend.App.safety;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Resultado da avaliação de toxicidade salvo junto da identificação e devolvido ao frontend.
 * verificado = true quando os dados vieram da base curada (ASPCA);
 * false quando são apenas uma estimativa da IA.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class AvaliacaoToxicidade {

    @Enumerated(EnumType.STRING)
    @Column(name = "toxicidade_caes")
    private NivelToxicidade caes;

    @Enumerated(EnumType.STRING)
    @Column(name = "toxicidade_gatos")
    private NivelToxicidade gatos;

    @Enumerated(EnumType.STRING)
    @Column(name = "toxicidade_nivel_alerta")
    private NivelAlerta nivelAlerta;

    @Column(name = "toxicidade_principios", length = 500)
    private String principiosToxicos;

    @Column(name = "toxicidade_sintomas", columnDefinition = "TEXT")
    private String sintomas;

    @Column(name = "toxicidade_fonte")
    private String fonte;

    @Column(name = "toxicidade_url_fonte", length = 500)
    private String urlFonte;

    @Column(name = "toxicidade_verificada")
    private Boolean verificado;
}
