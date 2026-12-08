package florahub.backend.App.medicinal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Uso fitoterápico de referência de uma espécie (dados em data.sql).
 * Resumo da monografia oficial; o texto completo (doses, modo de usar) fica no link da fonte.
 */
@Entity
@Table(name = "uso_fitoterapico")
@Getter
@Setter
@NoArgsConstructor
public class UsoFitoterapico {

    @Id
    private Long id;

    /** Binômio em minúsculas, sem o "x" de híbrido (ex.: "mentha piperita"). */
    @Column(nullable = false)
    private String nomeCientifico;

    /** Sinônimos da própria monografia, separados por ";" (ex.: "chamomilla recutita;matricaria recutita"). */
    @Column(length = 500)
    private String sinonimos;

    @Column(nullable = false)
    private String nomeCientificoCompleto;

    private String nomePopular;
    private String partesUsadas;

    /** Sintomas e queixas que a planta ajuda a aliviar. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String sintomas;

    /** Efeitos citados na monografia (ex.: antiespasmódico); null quando a fonte não descreve. */
    @Column(length = 500)
    private String efeitos;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contraindicacoes;

    /** Formas de preparo, separadas por vírgula (ex.: "Infusão (chá), Tintura"). */
    @Column(nullable = false, length = 500)
    private String preparos;

    /** Código da monografia no Formulário de Fitoterápicos (ex.: FT047-00). */
    @Column(nullable = false, length = 20)
    private String codigoMonografia;

    @Column(nullable = false)
    private String fonte;

    @Column(nullable = false, length = 500)
    private String urlFonte;
}
