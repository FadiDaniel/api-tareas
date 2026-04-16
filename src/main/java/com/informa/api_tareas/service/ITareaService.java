package com.informa.api_tareas.service;

import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import java.util.List;

public interface ITareaService {
    TareaDTO crear(TareaDTO dto);
    List<TareaDTO> listarTodas();
    List<TareaDTO> listarPorEstado(EstadoTarea estado);
    TareaDTO obtenerPorId(Long id);
    TareaDTO actualizarEstado(Long id, EstadoTarea nuevoEstado);
    void eliminar(Long id);
}