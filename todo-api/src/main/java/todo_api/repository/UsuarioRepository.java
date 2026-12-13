package todo_api.repository;

import todo_api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Mensajero con MySQL: hereda de JpaRepository los métodos ya hechos para guardar y buscar usuarios sin escribir SQL
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Busca un usuario en la base de datos usando su correo (se usa al iniciar sesión y para evitar correos repetidos)
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
}
