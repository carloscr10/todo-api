package todo_api.repository;

import todo_api.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Mensajero con MySQL: se encarga de guardar, buscar, actualizar y borrar tareas en la base de datos
public interface TareaRepository extends JpaRepository<Tarea, Integer> {
    // Filtra las tareas en MySQL para traer únicamente las que pertenecen al usuario que inició sesión
    List<Tarea> findByUsuarioId(Integer usuarioId);
    List<Tarea> findByUsuarioIdAndEstado(Integer usuarioId, String estado);
}
