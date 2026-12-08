package florahub.backend.App.safety;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Base curada de toxicidade (seed em V8). Uma linha vale para uma espécie (nomeCientifico)
 * ou, quando aplicaAoGenero = true, para todas as espécies do gênero.
 */
@Entity
@Table(name = "toxicidade_planta")
@Getter
@Setter
@NoArgsConstructor
public class ToxicidadePlanta {

    @Id
    private Long id;

    private String nomeCientifico;
    private String genero;

    @Column(nullable = false)
    private boolean aplicaAoGenero;

    private String nomePopular;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelToxicidade caes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelToxicidade gatos;

    private String principiosToxicos;

    @Column(columnDefinition = "TEXT")
    private String sintomas;

    @Column(nullable = false)
    private String fonte;

    @Column(length = 500)
    private String urlFonte;
}
