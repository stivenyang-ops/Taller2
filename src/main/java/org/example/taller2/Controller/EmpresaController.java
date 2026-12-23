package org.example.taller2.Controller;

import java.util.List;
import org.example.taller2.Model.Empresa;
import org.example.taller2.repository.EmpresaRepository;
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
@RequestMapping("/api/empresas")
@CrossOrigin(origins = "*")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;

    public EmpresaController(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @GetMapping
    public List<Empresa> listar() {
        return empresaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empresa> obtenerPorId(@PathVariable Long id) {
        return empresaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Empresa empresa) {
        if (empresa.getRuc() != null && empresaRepository.existsByRuc(empresa.getRuc())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe una empresa registrada con ese RUC.");
        }
        empresa.setId(null);
        Empresa guardada = empresaRepository.save(empresa);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Empresa datos) {
        return empresaRepository.findById(id)
                .map(existente -> {
                    if (datos.getRuc() != null
                            && !datos.getRuc().equalsIgnoreCase(existente.getRuc())
                            && empresaRepository.existsByRuc(datos.getRuc())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Ya existe otra empresa con ese RUC.");
                    }
                    existente.setNombre(datos.getNombre());
                    existente.setRuc(datos.getRuc());
                    existente.setDireccion(datos.getDireccion());
                    return ResponseEntity.ok(empresaRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!empresaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        empresaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
