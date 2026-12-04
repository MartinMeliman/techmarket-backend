package cl.tienda.techmarket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Producto del catálogo de TechMarket.
 *
 * Es el mismo modelo que el frontend ya usaba en src/types/Producto.ts,
 * ahora persistido en MySQL. Las anotaciones de validación hacen que
 * Spring rechace los datos incorrectos antes de llegar a la base.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede superar los 150 caracteres")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    @Column(nullable = false)
    private Integer precio;

    // Puede venir vacío: no todo producto está en oferta.
    @Column(name = "precio_anterior")
    private Integer precioAnterior;

    @NotNull(message = "La categoría es obligatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    @NotBlank(message = "La marca es obligatoria")
    @Column(nullable = false, length = 80)
    private String marca;

    @NotNull(message = "El año es obligatorio")
    @Min(value = 2000, message = "El año debe ser 2000 o posterior")
    @Column(nullable = false)
    private Integer anio;

    @NotBlank(message = "La imagen es obligatoria")
    @Column(nullable = false, length = 255)
    private String imagen;

    /**
     * El estado NO se recibe desde el formulario: lo calcula el servidor
     * a partir del stock, en ProductoService.calcularEstado(). Por eso no
     * lleva @NotNull, aunque la columna sí sea obligatoria en la base de
     * datos: el servicio siempre le asigna un valor antes de guardar.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoProducto estado;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer stock;

    /**
     * Las especificaciones técnicas se guardan en una tabla aparte,
     * producto_spec, porque son varias por producto.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "producto_spec",
            joinColumns = @JoinColumn(name = "producto_id")
    )
    @Column(name = "spec", nullable = false, length = 200)
    @OrderColumn(name = "orden")
    private List<String> specs = new ArrayList<>();
}
