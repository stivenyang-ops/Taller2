package org.example.taller2.repository;

import java.util.List;
import java.util.Optional;
import org.example.taller2.Model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    Optional<Empleado> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Empleado> findByCargoContainingIgnoreCase(String cargo);

    // Consulta que combina Empleado y Proyecto para reportes o filtros
    @Query("SELECT DISTINCT e FROM Empleado e LEFT JOIN FETCH e.proyectos p WHERE p.id = :proyectoId")
    List<Empleado> findByProyectoId(@Param("proyectoId") Long proyectoId);
}
