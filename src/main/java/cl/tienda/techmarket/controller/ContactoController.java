package cl.tienda.techmarket.controller;

import cl.tienda.techmarket.model.Contacto;
import cl.tienda.techmarket.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints del formulario de contacto.
 *
 * Enviar una consulta es público, porque cualquier visitante debe poder
 * escribir. Leerlas, marcarlas como atendidas y borrarlas exige rol ADMIN.
 */
@RestController
@RequestMapping("/api/contactos")
@Tag(name = "Contactos", description = "Consultas recibidas desde el formulario de contacto")
public class ContactoController {

    private final ContactoService servicio;

    public ContactoController(ContactoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @Operation(
            summary = "Enviar una consulta",
            description = "Registra una consulta nueva en estado PENDIENTE. Público.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Consulta registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<Contacto> guardar(@Valid @RequestBody Contacto contacto) {
        Contacto guardado = servicio.guardar(contacto);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Listar las consultas",
            description = "Devuelve todas las consultas, de la más reciente a la más antigua. "
                    + "Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    })
    public List<Contacto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Obtener una consulta por su id", description = "Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una consulta con ese id")
    })
    public Contacto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}/atender")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Marcar una consulta como atendida",
            description = "Cambia el estado de PENDIENTE a ATENDIDO. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta actualizada"),
            @ApiResponse(responseCode = "404", description = "No existe una consulta con ese id")
    })
    public Contacto atender(@PathVariable Long id) {
        return servicio.marcarComoAtendido(id);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar una consulta", description = "Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Consulta eliminada"),
            @ApiResponse(responseCode = "404", description = "No existe una consulta con ese id")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
