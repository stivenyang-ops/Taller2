package org.example.taller2.Controller;

import java.util.List;
import org.example.taller2.Model.Empresa;
import org.example.taller2.Model.Proyecto;
import org.example.taller2.repository.EmpresaRepository;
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
@RequestMapping("/api/proyectos")
@CrossOrigin(origins = "*")
public class ProyectoController {

    private final ProyectoRepository proyectoRepository;
    private final EmpresaRepository empresaRepository;

    public ProyectoController(ProyectoRepository proyectoRepository, EmpresaRepository empresaRepository) {
        this.proyectoRepository = proyectoRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping
    public List<Proyecto> listar() {
        return proyectoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Proyecto> obtenerPorId(@PathVariable Long id) {
        return proyectoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/empresa/{empresaId}")
    public List<Proyecto> listarPorEmpresa(@PathVariable Long empresaId) {
        return proyectoRepository.findByEmpresaId(empresaId);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Proyecto proyecto) {
        if (proyecto.getEmpresa() == null || proyecto.getEmpresa().getId() == null) {
            return ResponseEntity.badRequest().body("La empresa (empresa.id) es obligatoria.");
        }
        Empresa empresa = empresaRepository.findById(proyecto.getEmpresa().getId()).orElse(null);
        if (empresa == null) {
            return ResponseEntity.badRequest()
                    .body("La empresa con id " + proyecto.getEmpresa().getId() + " no existe.");
        }
        proyecto.setId(null);
        proyecto.setEmpresa(empresa);
        Proyecto guardado = proyectoRepository.save(proyecto);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Proyecto datos) {
        return proyectoRepository.findById(id)
                .map(existente -> {
                    if (datos.getEmpresa() != null && datos.getEmpresa().getId() != null) {
                        Empresa empresa = empresaRepository.findById(datos.getEmpresa().getId()).orElse(null);
                        if (empresa == null) {
                            return ResponseEntity.badRequest()
                                    .body("La empresa con id " + datos.getEmpresa().getId() + " no existe.");
                        }
                        existente.setEmpresa(empresa);
                    }
                    existente.setNombre(datos.getNombre());
                    existente.setDescripcion(datos.getDescripcion());
                    existente.setFechaInicio(datos.getFechaInicio());
                    existente.setFechaFin(datos.getFechaFin());
                    return ResponseEntity.ok(proyectoRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!proyectoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        proyectoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
