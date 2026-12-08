package cl.tienda.techmarket.controller;

import cl.tienda.techmarket.dto.AuthResponse;
import cl.tienda.techmarket.dto.LoginRequest;
import cl.tienda.techmarket.dto.RegistroRequest;
import cl.tienda.techmarket.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Endpoints de registro e inicio de sesión.
 *
 * Son públicos, porque son justamente los que permiten obtener el token
 * que después da acceso al resto de la API.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y perfil del usuario")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @Operation(
            summary = "Crear una cuenta",
            description = "Registra un usuario nuevo con rol CLIENTE y devuelve su token.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o correo ya registrado")
    })
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest peticion) {
        AuthResponse respuesta = servicio.registrar(peticion);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Comprueba correo y contraseña y devuelve el token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest peticion) {
        return servicio.iniciarSesion(peticion);
    }

    @PostMapping("/renovar")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Renovar el token",
            description = "Entrega un token nuevo a quien ya tiene una sesión válida, "
                    + "sin volver a pedir la contraseña. Permite que una sesión en uso "
                    + "no se corte al cumplirse las ocho horas de vigencia.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token renovado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido")
    })
    public AuthResponse renovar(Authentication autenticacion) {
        return servicio.renovar(autenticacion.getName());
    }

    @GetMapping("/perfil")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Ver el perfil del usuario autenticado",
            description = "Devuelve el correo y el rol que viajan en el token. "
                    + "El frontend lo usa para comprobar que la sesión sigue siendo válida.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token válido"),
            @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido")
    })
    public Map<String, Object> perfil(Authentication autenticacion) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("correo", autenticacion.getName());
        datos.put("roles", autenticacion.getAuthorities()
                .stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .toList());
        return datos;
    }
}
