package todo_api.service;

import org.springframework.stereotype.Service;
import todo_api.model.Tarea;
import todo_api.model.Usuario;
import todo_api.repository.TareaRepository;
import todo_api.repository.UsuarioRepository;

import java.util.List;

@Service
public class TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;

    public TareaService(TareaRepository tareaRepository, UsuarioRepository usuarioRepository) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obtenerUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // Toma los datos de la tarea nueva, le asigna automáticamente el ID del usuario logueado y la guarda en MySQL
    public Tarea crearTarea(Tarea tarea, String correoUsuario) {
        Usuario usuario = obtenerUsuarioPorCorreo(correoUsuario);
        tarea.setUsuario(usuario);
        if (tarea.getEstado() == null || tarea.getEstado().isBlank()) {
            tarea.setEstado("pendiente");
        }
        return tareaRepository.save(tarea);
    }

    public List<Tarea> listarTareas(String correoUsuario, String estado) {
        Usuario usuario = obtenerUsuarioPorCorreo(correoUsuario);
        if (estado != null && !estado.isBlank()) {
            return tareaRepository.findByUsuarioIdAndEstado(usuario.getId(), estado);
        }
        return tareaRepository.findByUsuarioId(usuario.getId());
    }

    public Tarea obtenerTareaPorId(Integer id, String correoUsuario) {
        Usuario usuario = obtenerUsuarioPorCorreo(correoUsuario);
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

        if (!tarea.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para ver esta tarea");
        }
        return tarea;
    }

    // Primero busca la tarea por ID y verifica que pertenezca al usuario logueado (para que nadie borre o edite tareas ajenas)
    public Tarea actualizarTarea(Integer id, Tarea datosNuevos, String correoUsuario) {
        Tarea tarea = obtenerTareaPorId(id, correoUsuario);
        tarea.setTitulo(datosNuevos.getTitulo());
        tarea.setDescripcion(datosNuevos.getDescripcion());
        if (datosNuevos.getEstado() != null && !datosNuevos.getEstado().isBlank()) {
            tarea.setEstado(datosNuevos.getEstado());
        }
        return tareaRepository.save(tarea);
    }
    
    // Primero busca la tarea por ID y verifica que pertenezca al usuario logueado (para que nadie borre o edite tareas ajenas)
    public Tarea completarTarea(Integer id, String correoUsuario) {
        Tarea tarea = obtenerTareaPorId(id, correoUsuario);
        tarea.setEstado("completada");
        return tareaRepository.save(tarea);
    }

    // Primero busca la tarea por ID y verifica que pertenezca al usuario logueado (para que nadie borre o edite tareas ajenas)
    public void eliminarTarea(Integer id, String correoUsuario) {
        Tarea tarea = obtenerTareaPorId(id, correoUsuario);
        tareaRepository.delete(tarea);
    }
}
