package cl.tienda.techmarket.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Usuario registrado en la tienda.
 *
 * La contraseña nunca se guarda tal como la escribe la persona:
 * se almacena cifrada con BCrypt desde el servicio de autenticación.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    // El correo identifica al usuario, por eso es único.
    @Column(nullable = false, length = 150, unique = true)
    private String correo;

    @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /** Asigna la fecha automáticamente antes de insertar el registro. */
    @PrePersist
    protected void asignarFechaRegistro() {
        this.fechaRegistro = LocalDateTime.now();
    }
}
