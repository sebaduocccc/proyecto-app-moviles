package cl.mastermartini.ms_catalogo.repository;

import cl.mastermartini.ms_catalogo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE :recetaId MEMBER OF p.recetaIds")
    List<Producto> findByRecetaId(@Param("recetaId") Long recetaId);
}
