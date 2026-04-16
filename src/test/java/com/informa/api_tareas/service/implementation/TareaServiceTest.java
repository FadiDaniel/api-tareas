package com.informa.api_tareas.service.implementation;

import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.Tarea;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import com.informa.api_tareas.exception.BusinessLogicException;
import com.informa.api_tareas.exception.ResourceNotFoundException;
import com.informa.api_tareas.mapper.TareaMapper;
import com.informa.api_tareas.repository.TareaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - TareaService")
class TareaServiceTest {

    @Mock
    private TareaRepository repository;

    @Mock
    private TareaMapper mapper;

    @InjectMocks
    private TareaService service;

    // DTOs para pruebas específicas
    private TareaDTO tareaEntrada;
    private Tarea tareaEntity;
    private TareaDTO tareaSalida;

    private final OffsetDateTime fechaFija = OffsetDateTime.parse("2024-01-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        // Inicialización de DTOs para pruebas específicas
        tareaEntrada = new TareaDTO(null, "Nueva tarea", "Descripción de prueba", null);
        tareaEntity = new Tarea(1L, "Nueva tarea", "Descripción de prueba", EstadoTarea.PENDIENTE, fechaFija, fechaFija);
        tareaSalida = new TareaDTO(1L, "Nueva tarea", "Descripción de prueba", EstadoTarea.PENDIENTE);
    }

    @Test
    @DisplayName("crear() - Debe crear tarea correctamente")
    void crear_TareaValida_DebeCrear() {

        when(repository.existsByTitulo("Nueva tarea")).thenReturn(false);
        when(mapper.toEntity(tareaEntrada)).thenReturn(tareaEntity);
        when(repository.save(any(Tarea.class))).thenReturn(tareaEntity);
        when(mapper.toDto(any(Tarea.class))).thenReturn(tareaSalida);

        TareaDTO result = service.crear(tareaEntrada);

        assertThat(result)
                .isNotNull()
                .extracting(TareaDTO::id, TareaDTO::titulo, TareaDTO::estado)
                .containsExactly(1L, "Nueva tarea", EstadoTarea.PENDIENTE);

        verify(repository).existsByTitulo("Nueva tarea");
        verify(repository).save(any(Tarea.class));
        verify(mapper).toEntity(tareaEntrada);
        verify(mapper).toDto(any(Tarea.class));
    }

    @Test
    @DisplayName("crear() - Debe asignar estado PENDIENTE si viene null")
    void crear_SinEstado_DebeAsignarPendiente() {

        when(repository.existsByTitulo(anyString())).thenReturn(false);
        when(mapper.toEntity(tareaEntrada)).thenReturn(tareaEntity);
        when(repository.save(any(Tarea.class))).thenReturn(tareaEntity);

        service.crear(tareaEntrada);

        ArgumentCaptor<Tarea> captor = ArgumentCaptor.forClass(Tarea.class);
        verify(repository).save(captor.capture());

        assertThat(captor.getValue().getEstado())
                .isEqualTo(EstadoTarea.PENDIENTE);
    }

    @Test
    @DisplayName("crear() - Debe lanzar excepción si el título ya existe")
    void crear_TituloDuplicado_DebeFallar() {

        when(repository.existsByTitulo("Nueva tarea")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(tareaEntrada))
                .isInstanceOf(BusinessLogicException.class)
                .hasMessage("Ya existe una tarea con el título: Nueva tarea");

        verify(repository).existsByTitulo("Nueva tarea");
        verify(repository, never()).save(any());
        verify(mapper, never()).toEntity(any());
    }

    @Test
    @DisplayName("listarTodas() - Debe devolver lista de tareas")
    void listarTodas_DebeRetornarLista() {

        when(repository.findAll()).thenReturn(List.of(tareaEntity));
        when(mapper.toDto(tareaEntity)).thenReturn(tareaSalida);

        List<TareaDTO> result = service.listarTodas();

        assertThat(result)
                .hasSize(1)
                .first()
                .isEqualTo(tareaSalida);

        verify(repository).findAll();
        verify(mapper).toDto(tareaEntity);
    }

    @Test
    @DisplayName("listarPorEstado() - Debe filtrar por estado")
    void listarPorEstado_DebeFiltrar() {

        when(repository.findByEstado(EstadoTarea.PENDIENTE))
                .thenReturn(List.of(tareaEntity));
        when(mapper.toDto(tareaEntity)).thenReturn(tareaSalida);

        List<TareaDTO> result = service.listarPorEstado(EstadoTarea.PENDIENTE);

        assertThat(result)
                .hasSize(1)
                .first()
                .extracting(TareaDTO::estado)
                .isEqualTo(EstadoTarea.PENDIENTE);

        verify(repository).findByEstado(EstadoTarea.PENDIENTE);
    }

    @Test
    @DisplayName("obtenerPorId() - Debe devolver tarea existente")
    void obtenerPorId_DebeRetornar() {

        when(repository.findById(1L)).thenReturn(Optional.of(tareaEntity));
        when(mapper.toDto(tareaEntity)).thenReturn(tareaSalida);

        TareaDTO result = service.obtenerPorId(1L);

        assertThat(result).isEqualTo(tareaSalida);

        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("obtenerPorId() - Debe lanzar excepción si no existe")
    void obtenerPorId_NoExiste_DebeFallar() {

        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("No se encontró la tarea con ID: 999");

        verify(repository).findById(999L);
    }

    @Test
    @DisplayName("actualizarEstado() - Debe actualizar correctamente")
    void actualizarEstado_DebeActualizar() {

        when(repository.findById(1L)).thenReturn(Optional.of(tareaEntity));
        when(repository.save(any(Tarea.class))).thenReturn(tareaEntity);
        when(mapper.toDto(any(Tarea.class)))
                .thenReturn(new TareaDTO(1L, "Nueva tarea", "Descripción de prueba", EstadoTarea.COMPLETADA));

        TareaDTO result = service.actualizarEstado(1L, EstadoTarea.COMPLETADA);

        assertThat(result.estado()).isEqualTo(EstadoTarea.COMPLETADA);

        verify(repository).save(any(Tarea.class));
    }

    @Test
    @DisplayName("actualizarEstado() - Debe fallar si no existe")
    void actualizarEstado_NoExiste_DebeFallar() {

        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizarEstado(999L, EstadoTarea.COMPLETADA))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("eliminar() - Debe eliminar correctamente")
    void eliminar_DebeEliminar() {

        when(repository.existsById(1L)).thenReturn(true);

        service.eliminar(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminar() - Debe fallar si no existe")
    void eliminar_NoExiste_DebeFallar() {

        when(repository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.eliminar(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }
}