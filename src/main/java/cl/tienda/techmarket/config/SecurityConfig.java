package cl.tienda.techmarket.config;

import cl.tienda.techmarket.security.JwtFiltro;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de seguridad del backend.
 *
 * Define qué rutas son públicas, cuáles exigen haber iniciado sesión y
 * cuáles requieren el rol ADMIN, además del cifrado de contraseñas y
 * los permisos CORS para que el frontend de Vite pueda llamar a la API.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFiltro jwtFiltro;

    public SecurityConfig(JwtFiltro jwtFiltro) {
        this.jwtFiltro = jwtFiltro;
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                // La API no usa formularios ni cookies de sesión, así que
                // la protección CSRF no aplica y se desactiva.
                .csrf(csrf -> csrf.disable())

                .cors(cors -> cors.configurationSource(configuracionCors()))

                // Sin estado: cada petición se autentica con su propio token.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(rutas -> rutas

                        // --- Rutas públicas ---
                        // Solo registro e inicio de sesión son públicos. Se
                        // nombran uno por uno y no con /api/auth/**, porque
                        // con el comodín las rutas que comprueban la sesión
                        // (perfil y renovar) quedarían abiertas y
                        // responderían 200 incluso con el token vencido, en
                        // vez del 401 que el frontend necesita para cerrar
                        // la sesión.
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/contactos").permitAll()

                        // Documentación de la API
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**").permitAll()

                        // --- Solo ADMIN ---
                        .requestMatchers(HttpMethod.POST, "/api/productos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers("/api/contactos/**").hasRole("ADMIN")

                        // --- Todo lo demás exige sesión iniciada ---
                        .anyRequest().authenticated()
                )

                // El filtro JWT se ejecuta antes del de usuario y contraseña.
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Permite que el frontend de Vite, que corre en otro puerto,
     * pueda llamar a esta API desde el navegador.
     */
    @Bean
    public CorsConfigurationSource configuracionCors() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173"
        ));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        configuracion.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }

    /** BCrypt cifra las contraseñas de forma irreversible. */
    @Bean
    public PasswordEncoder codificadorPassword() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider proveedorAutenticacion(
            UserDetailsService detalleUsuarioService,
            PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(detalleUsuarioService);
        proveedor.setPasswordEncoder(codificador);
        return proveedor;
    }

    @Bean
    public AuthenticationManager administradorAutenticacion(
            AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }
}
