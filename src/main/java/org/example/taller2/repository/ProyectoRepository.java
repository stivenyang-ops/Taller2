package org.example.taller2.repository;

import java.util.List;
import org.example.taller2.Model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    List<Proyecto> findByNombreContainingIgnoreCase(String nombre);

    List<Proyecto> findByEmpresaId(Long empresaId);
}
