package com.informa.api_tareas.service.implementation;

import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.Tarea;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import com.informa.api_tareas.exception.BusinessLogicException;
import com.informa.api_tareas.exception.ResourceNotFoundException;
import com.informa.api_tareas.mapper.TareaMapper;
import com.informa.api_tareas.repository.TareaRepository;
import com.informa.api_tareas.service.ITareaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Implementación del servicio de tareas que maneja la lógica de negocio para la gestión de tareas.
 */
@Service
@RequiredArgsConstructor
public class TareaService implements ITareaService {

    private final TareaRepository repository;
    private final TareaMapper mapper;

    @Override
    @Transactional
    public TareaDTO crear(TareaDTO dto) {
        if (repository.existsByTitulo(dto.titulo())) {
            throw new BusinessLogicException("Ya existe una tarea con el título: " + dto.titulo());
        }
        Tarea tarea = mapper.toEntity(dto);
        if (tarea.getEstado() == null) {
            tarea.setEstado(EstadoTarea.PENDIENTE);
        }
        OffsetDateTime ahora = OffsetDateTime.now();
        tarea.setCreatedAt(ahora);
        tarea.setUpdatedAt(ahora);
        Tarea guardada = repository.save(tarea);
        return mapper.toDto(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TareaDTO> listarTodas() {
        return repository.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TareaDTO> listarPorEstado(EstadoTarea estado) {
            return repository.findByEstado(estado)
                    .stream()
                    .map(mapper::toDto)
                    .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TareaDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID: " + id));
    }

    @Override
    @Transactional
    public TareaDTO actualizarEstado(Long id, EstadoTarea nuevoEstado) {
        Tarea tarea = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID: " + id));

        OffsetDateTime ahora = OffsetDateTime.now();
        tarea.setEstado(nuevoEstado);
        tarea.setUpdatedAt(ahora);
        return mapper.toDto(repository.save(tarea));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Imposible eliminar. No existe la tarea con ID: " + id);
        }
        repository.deleteById(id);
    }
}
