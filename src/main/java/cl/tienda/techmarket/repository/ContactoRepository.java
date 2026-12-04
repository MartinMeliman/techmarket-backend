package cl.tienda.techmarket.repository;

import cl.tienda.techmarket.model.Contacto;
import cl.tienda.techmarket.model.EstadoContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a datos de las consultas del formulario de contacto. */
@Repository
public interface ContactoRepository extends JpaRepository<Contacto, Long> {

    List<Contacto> findByEstado(EstadoContacto estado);

    /** Devuelve las consultas más recientes primero. */
    List<Contacto> findAllByOrderByFechaCreacionDesc();
}
