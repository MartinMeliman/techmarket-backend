package cl.tienda.techmarket.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Creación y validación de los tokens JWT.
 *
 * Un JWT es un texto firmado que viaja en cada petición. Contiene el
 * correo del usuario, su rol y una fecha de expiración. Como está firmado
 * con una clave secreta que solo conoce el servidor, nadie puede alterarlo
 * sin que la verificación falle.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long duracionMs;

    public JwtService(
            @Value("${techmarket.jwt.secret}") String secreto,
            @Value("${techmarket.jwt.expiracion-ms}") long duracionMs) {
        // La clave se guarda en application.properties codificada en Base64.
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.duracionMs = duracionMs;
    }

    /** Genera un token para el usuario autenticado, incluyendo su rol. */
    public String generarToken(UserDetails usuario, String rol, Long idUsuario) {
        Map<String, Object> datosExtra = new HashMap<>();
        datosExtra.put("rol", rol);
        datosExtra.put("id", idUsuario);

        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + duracionMs);

        return Jwts.builder()
                .claims(datosExtra)
                .subject(usuario.getUsername())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(clave)
                .compact();
    }

    /** Extrae el correo del usuario guardado dentro del token. */
    public String extraerCorreo(String token) {
        return extraerDato(token, Claims::getSubject);
    }

    /** Extrae la fecha de expiración del token. */
    public Date extraerExpiracion(String token) {
        return extraerDato(token, Claims::getExpiration);
    }

    /** Extrae el rol guardado dentro del token. */
    public String extraerRol(String token) {
        Object rol = extraerTodos(token).get("rol");
        return rol == null ? null : rol.toString();
    }

    /**
     * Comprueba que el token corresponda al usuario indicado y que
     * todavía no haya expirado.
     */
    public boolean esValido(String token, UserDetails usuario) {
        final String correo = extraerCorreo(token);
        return correo.equals(usuario.getUsername()) && !estaExpirado(token);
    }

    public long getDuracionMs() {
        return duracionMs;
    }

    // ---------------------------------------------------------------

    private boolean estaExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    private <T> T extraerDato(String token, Function<Claims, T> extractor) {
        return extractor.apply(extraerTodos(token));
    }

    /**
     * Lee el contenido del token verificando la firma.
     * Si el token fue alterado o expiró, lanza una excepción.
     */
    private Claims extraerTodos(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
