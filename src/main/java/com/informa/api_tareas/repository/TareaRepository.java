package com.informa.api_tareas.repository;

import com.informa.api_tareas.entity.Tarea;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Repositorio de tareas que extiende JpaRepository para proporcionar operaciones CRUD y consultas personalizadas.
 */
@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByEstado(EstadoTarea estado);
    Boolean existsByTitulo(String titulo);
    List<Tarea> findByTituloContainingIgnoreCase(String titulo);

}
