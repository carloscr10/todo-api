package todo_api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import todo_api.model.Tarea;
import todo_api.service.TareaService;

import java.util.Map;

// Recepción de tareas: todas estas rutas están protegidas y piden Token JWT obligatorio
@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    // POST: recibe una tarea nueva en JSON y responde 201 Created al guardarla
    @PostMapping
    public ResponseEntity<?> crearTarea(@Valid @RequestBody Tarea tarea, Authentication auth) {
        try {
            Tarea creada = tareaService.crearTarea(tarea, auth.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET: consulta y devuelve la lista de tareas del usuario, una tarea por su ID, o filtradas por estado
    @GetMapping
    public ResponseEntity<?> listarTareas(@RequestParam(required = false) String estado, Authentication auth) {
        return ResponseEntity.ok(tareaService.listarTareas(auth.getName(), estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Integer id, Authentication auth) {
        try {
            return ResponseEntity.ok(tareaService.obtenerTareaPorId(id, auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // PUT: actualiza los datos completos (título y descripción) de una tarea existente y responde 200 OK
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarTarea(@PathVariable Integer id, @Valid @RequestBody Tarea tarea, Authentication auth) {
        try {
            return ResponseEntity.ok(tareaService.actualizarTarea(id, tarea, auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // PATCH: modifica un solo dato puntual, cambia el estado de la tarea a completada y responde 200 OK
    @PatchMapping("/{id}/completar")
    public ResponseEntity<?> completarTarea(@PathVariable Integer id, Authentication auth) {
        try {
            return ResponseEntity.ok(tareaService.completarTarea(id, auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // DELETE: elimina definitivamente de la base de datos la tarea con ese ID y responde 200 OK
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTarea(@PathVariable Integer id, Authentication auth) {
        try {
            tareaService.eliminarTarea(id, auth.getName());
            return ResponseEntity.ok(Map.of("mensaje", "Tarea eliminada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}
