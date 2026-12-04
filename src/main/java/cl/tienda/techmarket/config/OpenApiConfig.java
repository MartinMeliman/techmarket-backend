package cl.tienda.techmarket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger.
 *
 * Define la portada de la documentación y el esquema de seguridad, que
 * es lo que hace aparecer el botón Authorize en la interfaz: ahí se pega
 * el token obtenido en el login para probar los endpoints protegidos.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de TechMarket")
                        .version("1.0.0")
                        .description(
                                "Backend de la tienda online TechMarket.\n\n"
                                + "Las consultas del catálogo son públicas. Crear, editar y "
                                + "eliminar productos requiere un token de un usuario con rol ADMIN.\n\n"
                                + "Para probar los endpoints protegidos: usa POST /api/auth/login, "
                                + "copia el valor de 'token' y pégalo en el botón Authorize.\n\n"
                                + "Usuarios de prueba:\n"
                                + "- admin@techmarket.cl / admin1234 (ADMIN)\n"
                                + "- cliente@techmarket.cl / cliente1234 (CLIENTE)")
                        .contact(new Contact()
                                .name("Equipo TechMarket - DSY1104 Duoc UC")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8082")
                                .description("Servidor local de desarrollo")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pega aquí el token devuelto por /api/auth/login")));
    }
}
