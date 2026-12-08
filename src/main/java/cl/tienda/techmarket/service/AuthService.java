package cl.tienda.techmarket.service;

import cl.tienda.techmarket.dto.AuthResponse;
import cl.tienda.techmarket.dto.LoginRequest;
import cl.tienda.techmarket.dto.RegistroRequest;
import cl.tienda.techmarket.model.Rol;
import cl.tienda.techmarket.model.Usuario;
import cl.tienda.techmarket.repository.UsuarioRepository;
import cl.tienda.techmarket.security.DetalleUsuarioService;
import cl.tienda.techmarket.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de registro e inicio de sesión.
 *
 * Es el único lugar donde se cifran contraseñas y se emiten tokens.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificador;
    private final AuthenticationManager administradorAutenticacion;
    private final DetalleUsuarioService detalleUsuarioService;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder codificador,
                       AuthenticationManager administradorAutenticacion,
                       DetalleUsuarioService detalleUsuarioService,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.administradorAutenticacion = administradorAutenticacion;
        this.detalleUsuarioService = detalleUsuarioService;
        this.jwtService = jwtService;
    }

    /**
     * Crea una cuenta nueva y devuelve el token, de modo que el usuario
     * quede con la sesión iniciada sin tener que escribir sus datos otra vez.
     *
     * Toda cuenta creada desde el sitio es de rol CLIENTE: el rol ADMIN
     * no se puede obtener registrándose.
     */
    @Transactional
    public AuthResponse registrar(RegistroRequest peticion) {
        if (usuarioRepository.existsByCorreo(peticion.getCorreo())) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(peticion.getNombre());
        usuario.setCorreo(peticion.getCorreo());
        // La contraseña se guarda cifrada, nunca en texto plano.
        usuario.setPassword(codificador.encode(peticion.getPassword()));
        usuario.setRol(Rol.CLIENTE);

        Usuario guardado = usuarioRepository.save(usuario);

        return construirRespuesta(guardado);
    }

    /**
     * Comprueba las credenciales y devuelve un token si son correctas.
     * Si no lo son, el administrador de autenticación lanza una excepción
     * y el controlador responde 401.
     */
    @Transactional(readOnly = true)
    public AuthResponse iniciarSesion(LoginRequest peticion) {
        administradorAutenticacion.authenticate(
                new UsernamePasswordAuthenticationToken(
                        peticion.getCorreo(), peticion.getPassword()));

        Usuario usuario = usuarioRepository.findByCorreo(peticion.getCorreo())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales incorrectas"));

        return construirRespuesta(usuario);
    }

    /**
     * Emite un token nuevo para quien ya tiene una sesión válida.
     *
     * No vuelve a pedir la contraseña: la credencial es el token vigente,
     * que el filtro de seguridad ya verificó antes de que la petición
     * llegara hasta acá. Si ese token estuviera vencido o mal firmado, la
     * petición nunca entra a este método y el servidor responde 401.
     *
     * Sirve para que una sesión en uso no se corte de golpe al cumplirse
     * las ocho horas: el frontend pide un token nuevo y sigue trabajando.
     */
    @Transactional(readOnly = true)
    public AuthResponse renovar(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException("La cuenta ya no existe"));

        return construirRespuesta(usuario);
    }

    // ---------------------------------------------------------------

    private AuthResponse construirRespuesta(Usuario usuario) {
        UserDetails detalle = detalleUsuarioService.loadUserByUsername(usuario.getCorreo());

        String token = jwtService.generarToken(
                detalle, usuario.getRol().name(), usuario.getId());

        return new AuthResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().name(),
                jwtService.getDuracionMs()
        );
    }
}
