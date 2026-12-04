package cl.tienda.techmarket.controller;

import cl.tienda.techmarket.model.Categoria;
import cl.tienda.techmarket.model.Producto;
import cl.tienda.techmarket.service.ProductoService;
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
 * Endpoints del catálogo de productos.
 *
 * Las consultas (GET) son públicas, porque cualquier visitante puede ver
 * el catálogo. Crear, modificar y eliminar exige rol ADMIN, y eso lo
 * controla SecurityConfig.
 */
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Operaciones CRUD sobre el catálogo de TechMarket")
public class ProductoController {

    private final ProductoService servicio;

    // Spring inyecta el servicio mediante el constructor.
    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Devuelve todo el catálogo. Con el parámetro categoria "
                    + "filtra por una categoría, y con buscar filtra por título. Público.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public List<Producto> listar(
            @RequestParam(required = false) Categoria categoria,
            @RequestParam(required = false) String buscar) {

        if (categoria != null) {
            return servicio.listarPorCategoria(categoria);
        }
        if (buscar != null && !buscar.isBlank()) {
            return servicio.buscarPorTexto(buscar);
        }
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener un producto por su id",
            description = "Devuelve el detalle de un producto. Público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    })
    public Producto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Crear un producto",
            description = "Agrega un producto nuevo al catálogo. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Falta el token"),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    })
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        Producto creado = servicio.crear(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Actualizar un producto",
            description = "Modifica los datos de un producto existente. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    })
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return servicio.actualizar(id, producto);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Eliminar un producto",
            description = "Borra un producto del catálogo. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
