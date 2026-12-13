package todo_api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import todo_api.model.Usuario;
import todo_api.repository.UsuarioRepository;
import todo_api.security.JwtUtil;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Regla de registro: verifica que el correo no exista, disfraza la clave con BCrypt y guarda al usuario en MySQL
    public Map<String, Object> registrar(Usuario usuario) {
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        Usuario guardado = usuarioRepository.save(usuario);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Usuario registrado correctamente");
        respuesta.put("id", guardado.getId());
        respuesta.put("nombre", guardado.getNombre());
        respuesta.put("correo", guardado.getCorreo());
        return respuesta;
    }

    // Regla de login: comprueba correo y contraseña; si coinciden, manda crear y devolver el Token JWT
    public Map<String, Object> login(String correo, String password) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtUtil.generarToken(usuario.getCorreo());

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Inicio de sesión exitoso");
        respuesta.put("token", token);
        respuesta.put("usuario", usuario.getNombre());
        respuesta.put("correo", usuario.getCorreo());
        return respuesta;
    }
}
