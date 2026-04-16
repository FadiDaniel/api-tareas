package com.informa.api_tareas.controller;

import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import com.informa.api_tareas.service.implementation.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
@Tag(name = "Tareas", description = "API para la gestion de tareas") // Swagger
public class TareaController {

    private final TareaService service;

    @Operation(
            summary = "Listar tareas (filtradas o no)",
            description = "Cuando recibe un parametro de Estado [PENDIENTE,COMPLETADA], se filtra por ese estado, si no, se listan todas las tareas")
    @GetMapping
    public ResponseEntity<List<TareaDTO>> listar(@RequestParam(required = false) EstadoTarea estado) {
        if (estado != null) {
            return ResponseEntity.ok(service.listarPorEstado(estado));
        }
        return ResponseEntity.ok(service.listarTodas());
    }

    @Operation(
            summary = "Obtener tarea por ID",
            description = "Se envia el ID de una tarea para obtener su información detallada")
    @GetMapping("/{id}")
    public ResponseEntity<TareaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(
            summary = "Crear nueva tarea",
            description = "Se envía un objeto JSON con los datos de la tarea a crear. El campo 'estado' es opcional y por defecto será PENDIENTE, el ID no se tendrá en cuenta")
    @PostMapping
    public ResponseEntity<TareaDTO> crear(@Valid @RequestBody TareaDTO dto) {
        return new ResponseEntity<>(service.crear(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar estado de tarea",
            description = "Se envía el ID de la tarea a actualizar y el nuevo estado como parámetro. Posibles estados son: [PENDIENTE,COMPLETADA]")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<TareaDTO> actualizarEstado(@PathVariable Long id, @RequestParam EstadoTarea nuevoEstado) {
        return ResponseEntity.ok(service.actualizarEstado(id, nuevoEstado));
    }

    @Operation(
            summary = "Eliminar tarea",
            description = "Se envía el ID de la tarea a eliminar. La tarea será eliminada permanentemente de la base de datos")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}