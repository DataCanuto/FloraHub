package florahub.backend.App.safety;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ToxicidadePlantaRepository extends JpaRepository<ToxicidadePlanta, Long> {

    Optional<ToxicidadePlanta> findFirstByNomeCientificoIgnoreCase(String nomeCientifico);

    Optional<ToxicidadePlanta> findFirstByGeneroIgnoreCaseAndAplicaAoGeneroTrue(String genero);
}
