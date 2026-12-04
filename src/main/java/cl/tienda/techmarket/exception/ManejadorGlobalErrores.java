package cl.tienda.techmarket.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce las excepciones del backend a respuestas HTTP con sentido.
 *
 * Sin esto, cualquier error devolvería un 500 genérico con el detalle
 * técnico de Java, que no sirve al frontend ni es seguro mostrar.
 */
@RestControllerAdvice
public class ManejadorGlobalErrores {

    /** Un recurso que no existe devuelve 404. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(RecursoNoEncontradoException e) {
        return construir(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Las validaciones de los DTO y las entidades devuelven 400 con el
     * detalle de qué campo falló, para que el frontend pueda mostrarlo.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> errores = new HashMap<>();

        e.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage()));

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("momento", LocalDateTime.now().toString());
        cuerpo.put("estado", HttpStatus.BAD_REQUEST.value());
        cuerpo.put("error", "Datos inválidos");
        cuerpo.put("campos", errores);

        return ResponseEntity.badRequest().body(cuerpo);
    }

    /** Reglas de negocio incumplidas, como un correo ya registrado. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> peticionIncorrecta(IllegalArgumentException e) {
        return construir(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Credenciales incorrectas en el login. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> noAutenticado(AuthenticationException e) {
        return construir(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
    }

    /** Sesión iniciada, pero sin el rol necesario para ese recurso. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> sinPermiso(AccessDeniedException e) {
        return construir(HttpStatus.FORBIDDEN,
                "No tienes permiso para realizar esta operación");
    }

    // ---------------------------------------------------------------

    private ResponseEntity<Map<String, Object>> construir(HttpStatus estado, String mensaje) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("momento", LocalDateTime.now().toString());
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
