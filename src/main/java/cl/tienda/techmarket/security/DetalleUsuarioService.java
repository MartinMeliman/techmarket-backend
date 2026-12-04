package cl.tienda.techmarket.security;

import cl.tienda.techmarket.model.Usuario;
import cl.tienda.techmarket.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Puente entre la tabla usuario y Spring Security.
 *
 * Spring no sabe nada de nuestra entidad Usuario, así que acá la
 * traducimos a su propio formato, incluyendo el rol como autoridad.
 */
@Service
public class DetalleUsuarioService implements UserDetailsService {

    private final UsuarioRepository repositorio;

    public DetalleUsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = repositorio.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un usuario con el correo " + correo));

        // Spring Security espera el prefijo ROLE_ en las autoridades.
        var autoridad = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());

        return new User(
                usuario.getCorreo(),
                usuario.getPassword(),
                List.of(autoridad)
        );
    }
}
