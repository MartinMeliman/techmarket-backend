package cl.tienda.techmarket.service;

import cl.tienda.techmarket.exception.RecursoNoEncontradoException;
import cl.tienda.techmarket.model.Categoria;
import cl.tienda.techmarket.model.EstadoProducto;
import cl.tienda.techmarket.model.Producto;
import cl.tienda.techmarket.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio del catálogo.
 *
 * El controlador no habla nunca directamente con el repositorio: pasa
 * por acá, que es donde viven las reglas propias de la tienda.
 */
@Service
public class ProductoService {

    private final ProductoRepository repositorio;

    // Spring inyecta el repositorio mediante el constructor.
    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> listarPorCategoria(Categoria categoria) {
        return repositorio.findByCategoria(categoria);
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorTexto(String texto) {
        return repositorio.findByTituloContainingIgnoreCase(texto);
    }

    @Transactional(readOnly = true)
    public Producto obtenerPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un producto con el id " + id));
    }

    /**
     * Crea un producto nuevo.
     *
     * Regla de negocio: el estado no se acepta tal cual viene, se deduce
     * del stock, para que el catálogo nunca muestre como disponible algo
     * que ya no queda.
     */
    @Transactional
    public Producto crear(Producto producto) {
        producto.setId(null);
        producto.setEstado(calcularEstado(producto.getStock()));
        return repositorio.save(producto);
    }

    /**
     * Actualiza un producto existente.
     *
     * Se buscan primero los datos actuales para que un id inexistente
     * devuelva 404 en lugar de crear un registro nuevo por accidente.
     */
    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto actual = obtenerPorId(id);

        actual.setTitulo(datos.getTitulo());
        actual.setDescripcion(datos.getDescripcion());
        actual.setPrecio(datos.getPrecio());
        actual.setPrecioAnterior(datos.getPrecioAnterior());
        actual.setCategoria(datos.getCategoria());
        actual.setMarca(datos.getMarca());
        actual.setAnio(datos.getAnio());
        actual.setImagen(datos.getImagen());
        actual.setStock(datos.getStock());
        actual.setEstado(calcularEstado(datos.getStock()));

        // Se reemplaza el contenido de la lista en vez de la lista completa,
        // porque Hibernate necesita seguir administrando la misma colección.
        actual.getSpecs().clear();
        if (datos.getSpecs() != null) {
            actual.getSpecs().addAll(datos.getSpecs());
        }

        return repositorio.save(actual);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = obtenerPorId(id);
        repositorio.delete(producto);
    }

    /**
     * Regla de negocio del estado comercial:
     * sin stock es AGOTADO, con tres o menos es ULTIMAS_UNIDADES,
     * y sobre eso es DISPONIBLE.
     */
    private EstadoProducto calcularEstado(Integer stock) {
        if (stock == null || stock <= 0) {
            return EstadoProducto.AGOTADO;
        }
        if (stock <= 3) {
            return EstadoProducto.ULTIMAS_UNIDADES;
        }
        return EstadoProducto.DISPONIBLE;
    }
}
