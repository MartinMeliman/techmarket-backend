package cl.tienda.techmarket.service;

import cl.tienda.techmarket.exception.RecursoNoEncontradoException;
import cl.tienda.techmarket.model.Contacto;
import cl.tienda.techmarket.model.EstadoContacto;
import cl.tienda.techmarket.repository.ContactoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica de negocio de las consultas del formulario de contacto. */
@Service
public class ContactoService {

    private final ContactoRepository repositorio;

    public ContactoService(ContactoRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Guarda una consulta nueva, siempre en estado PENDIENTE. */
    @Transactional
    public Contacto guardar(Contacto contacto) {
        contacto.setId(null);
        contacto.setEstado(EstadoContacto.PENDIENTE);
        return repositorio.save(contacto);
    }

    @Transactional(readOnly = true)
    public List<Contacto> listar() {
        return repositorio.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public List<Contacto> listarPorEstado(EstadoContacto estado) {
        return repositorio.findByEstado(estado);
    }

    @Transactional(readOnly = true)
    public Contacto obtenerPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una consulta con el id " + id));
    }

    /** Marca una consulta como atendida. */
    @Transactional
    public Contacto marcarComoAtendido(Long id) {
        Contacto contacto = obtenerPorId(id);
        contacto.setEstado(EstadoContacto.ATENDIDO);
        return repositorio.save(contacto);
    }

    @Transactional
    public void eliminar(Long id) {
        Contacto contacto = obtenerPorId(id);
        repositorio.delete(contacto);
    }
}
