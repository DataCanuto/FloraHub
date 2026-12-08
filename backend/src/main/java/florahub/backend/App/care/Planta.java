package florahub.backend.App.care;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "plantas")
@Getter
@Setter
@NoArgsConstructor
public class Planta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_cientifico", nullable = false, unique = true)
    private String nomeCientifico;

    private String nomePopular;
    private String genero;
    private String especie;
    private String continenteOrigem;

    /** Referências botânicas externas (ver V10); null quando ainda não consultadas ou não encontradas. */
    private Long gbifKey;
    private String nomeAceito;
    private String familia;
    private String statusTaxonomico;
    private Long inaturalistTaxonId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
