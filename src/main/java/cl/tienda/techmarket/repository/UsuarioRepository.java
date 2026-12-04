package cl.tienda.techmarket.repository;

import cl.tienda.techmarket.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Acceso a datos de los usuarios. */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** El correo identifica al usuario al iniciar sesión. */
    Optional<Usuario> findByCorreo(String correo);

    /** Permite rechazar un registro con un correo ya ocupado. */
    boolean existsByCorreo(String correo);
}
