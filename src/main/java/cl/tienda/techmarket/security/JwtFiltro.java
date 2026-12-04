package cl.tienda.techmarket.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta en cada petición que llega al backend.
 *
 * Su trabajo es mirar la cabecera Authorization, y si trae un token JWT
 * válido, dejar al usuario autenticado para el resto de la petición.
 * Si no trae token, la petición sigue su curso como anónima y será
 * Spring Security quien decida si ese recurso es público o no.
 */
@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final DetalleUsuarioService detalleUsuarioService;

    public JwtFiltro(JwtService jwtService, DetalleUsuarioService detalleUsuarioService) {
        this.jwtService = jwtService;
        this.detalleUsuarioService = detalleUsuarioService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest peticion,
            @NonNull HttpServletResponse respuesta,
            @NonNull FilterChain cadena) throws ServletException, IOException {

        final String cabecera = peticion.getHeader("Authorization");

        // Sin cabecera, o con un formato distinto de "Bearer xxx",
        // no hay nada que validar: la petición continúa sin autenticar.
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            cadena.doFilter(peticion, respuesta);
            return;
        }

        final String token = cabecera.substring(7);

        try {
            final String correo = jwtService.extraerCorreo(token);

            // Solo autenticamos si todavía no hay nadie autenticado.
            if (correo != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails usuario = detalleUsuarioService.loadUserByUsername(correo);

                if (jwtService.esValido(token, usuario)) {
                    var autenticacion = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities());

                    autenticacion.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(peticion));

                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                }
            }
        } catch (Exception e) {
            // Token vencido, mal firmado o de un usuario que ya no existe.
            // No se corta la petición: se deja anónima y Spring responderá
            // 401 o 403 si el recurso lo requiere.
            SecurityContextHolder.clearContext();
        }

        cadena.doFilter(peticion, respuesta);
    }
}
