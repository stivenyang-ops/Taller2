package org.example.taller2.repository;

import java.util.List;
import java.util.Optional;
import org.example.taller2.Model.Presupuesto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    Optional<Presupuesto> findByProyectoId(Long proyectoId);

    List<Presupuesto> findByEstado(String estado);
}
