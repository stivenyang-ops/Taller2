package org.example.taller2.Controller;

import java.util.List;
import org.example.taller2.Model.Empleado;
import org.example.taller2.repository.EmpleadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empleados")
@CrossOrigin(origins = "*")
public class EmpleadoController {
    private final EmpleadoRepository empleadoRepository;

    public EmpleadoController(EmpleadoRepository empleadoRepository) {
        this.empleadoRepository = empleadoRepository;
    }

    @GetMapping
    public List<Empleado> listarTodos() {
        return empleadoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empleado> obtenerPorId(@PathVariable Long id) {
        return empleadoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/proyecto/{proyectoId}")
    public List<Empleado> listarPorProyecto(@PathVariable Long proyectoId) {
        return empleadoRepository.findByProyectoId(proyectoId);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Empleado empleado) {
        if (empleado.getCorreo() != null && empleadoRepository.existsByCorreo(empleado.getCorreo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un empleado registrado con ese correo.");
        }
        empleado.setId(null);
        Empleado guardado = empleadoRepository.save(empleado);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Empleado datos) {
        return empleadoRepository.findById(id)
                .map(existente -> {
                    if (datos.getCorreo() != null
                            && !datos.getCorreo().equalsIgnoreCase(existente.getCorreo())
                            && empleadoRepository.existsByCorreo(datos.getCorreo())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Ya existe otro empleado con ese correo.");
                    }
                    existente.setNombre(datos.getNombre());
                    existente.setCorreo(datos.getCorreo());
                    existente.setCargo(datos.getCargo());
                    return ResponseEntity.ok(empleadoRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!empleadoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Empleado empleado = empleadoRepository.findById(id).orElseThrow();
        // Limpia la relación N:M antes de borrar para evitar fallos de clave foránea
        empleado.getProyectos().forEach(proyecto -> proyecto.getEmpleados().remove(empleado));
        empleado.getProyectos().clear();
        empleadoRepository.delete(empleado);
        return ResponseEntity.noContent().build();
    }
}
