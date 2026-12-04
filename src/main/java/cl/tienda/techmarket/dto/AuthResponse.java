package cl.tienda.techmarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Respuesta que devuelve el backend tras un login o registro correcto.
 *
 * El token es la credencial que el frontend debe enviar en las peticiones
 * siguientes. Nunca se devuelve la contraseña.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String tipo;
    private Long id;
    private String nombre;
    private String correo;
    private String rol;
    private long expiraEn;
}
