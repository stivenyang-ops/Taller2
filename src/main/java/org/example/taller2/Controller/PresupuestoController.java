package org.example.taller2.Controller;

import java.util.List;
import org.example.taller2.Model.Presupuesto;
import org.example.taller2.Model.Proyecto;
import org.example.taller2.repository.PresupuestoRepository;
import org.example.taller2.repository.ProyectoRepository;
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
@RequestMapping("/api/presupuestos")
@CrossOrigin(origins = "*")
public class PresupuestoController {

    private final PresupuestoRepository presupuestoRepository;
    private final ProyectoRepository proyectoRepository;

    public PresupuestoController(PresupuestoRepository presupuestoRepository, ProyectoRepository proyectoRepository) {
        this.presupuestoRepository = presupuestoRepository;
        this.proyectoRepository = proyectoRepository;
    }

    @GetMapping
    public List<Presupuesto> listar() {
        return presupuestoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Presupuesto> obtenerPorId(@PathVariable Long id) {
        return presupuestoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<Presupuesto> obtenerPorProyecto(@PathVariable Long proyectoId) {
        return presupuestoRepository.findByProyectoId(proyectoId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Presupuesto presupuesto) {
        if (presupuesto.getProyecto() == null || presupuesto.getProyecto().getId() == null) {
            return ResponseEntity.badRequest().body("El proyecto (proyecto.id) es obligatorio.");
        }
        Proyecto proyecto = proyectoRepository.findById(presupuesto.getProyecto().getId()).orElse(null);
        if (proyecto == null) {
            return ResponseEntity.badRequest()
                    .body("El proyecto con id " + presupuesto.getProyecto().getId() + " no existe.");
        }
        if (presupuestoRepository.findByProyectoId(proyecto.getId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El proyecto ya tiene un presupuesto asignado.");
        }
        presupuesto.setId(null);
        presupuesto.setProyecto(proyecto);
        Presupuesto guardado = presupuestoRepository.save(presupuesto);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Presupuesto datos) {
        return presupuestoRepository.findById(id)
                .map(existente -> {
                    if (datos.getProyecto() != null && datos.getProyecto().getId() != null
                            && !datos.getProyecto().getId().equals(existente.getProyecto().getId())) {
                        Proyecto proyecto = proyectoRepository.findById(datos.getProyecto().getId()).orElse(null);
                        if (proyecto == null) {
                            return ResponseEntity.badRequest()
                                    .body("El proyecto con id " + datos.getProyecto().getId() + " no existe.");
                        }
                        if (presupuestoRepository.findByProyectoId(proyecto.getId()).isPresent()) {
                            return ResponseEntity.status(HttpStatus.CONFLICT)
                                    .body("El proyecto ya tiene un presupuesto asignado.");
                        }
                        existente.setProyecto(proyecto);
                    }
                    existente.setMonto(datos.getMonto());
                    existente.setMoneda(datos.getMoneda());
                    existente.setFechaAprobacion(datos.getFechaAprobacion());
                    existente.setEstado(datos.getEstado());
                    return ResponseEntity.ok(presupuestoRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!presupuestoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        presupuestoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
