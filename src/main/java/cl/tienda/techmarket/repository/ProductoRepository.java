package cl.tienda.techmarket.repository;

import cl.tienda.techmarket.model.Categoria;
import cl.tienda.techmarket.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a datos de los productos.
 *
 * Al extender JpaRepository, Spring genera por sí solo las operaciones
 * básicas: findAll, findById, save, deleteById y varias más.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Spring deduce la consulta a partir del nombre del método. */
    List<Producto> findByCategoria(Categoria categoria);

    /** Busca por coincidencia parcial en el título, sin distinguir mayúsculas. */
    List<Producto> findByTituloContainingIgnoreCase(String texto);
}
