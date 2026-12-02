package cl.mastermartini.ms_catalogo.repository;

import cl.mastermartini.ms_catalogo.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepository extends JpaRepository<Receta, Long> {
}
