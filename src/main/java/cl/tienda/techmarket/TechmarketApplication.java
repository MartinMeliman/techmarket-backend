package cl.tienda.techmarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend de TechMarket.
 *
 * Al ejecutarse levanta el servidor Tomcat embebido en el puerto 8082,
 * conecta con MySQL y deja que Flyway aplique las migraciones pendientes.
 */
@SpringBootApplication
public class TechmarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechmarketApplication.class, args);
    }
}
