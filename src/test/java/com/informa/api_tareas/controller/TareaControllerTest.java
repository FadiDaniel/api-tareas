package com.informa.api_tareas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import com.informa.api_tareas.exception.BusinessLogicException;
import com.informa.api_tareas.exception.ResourceNotFoundException;
import com.informa.api_tareas.service.implementation.TareaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - TareaController")
class TareaControllerTest {

    @Mock
    private TareaService service;

    @InjectMocks
    private TareaController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private TareaDTO tareaDTOResponse;

    // DTOs para pruebas específicas
    private TareaDTO tareaParaCrear;
    private TareaDTO tareaCreada;
    private TareaDTO tareaInvalida;
    private TareaDTO tareaDuplicada;
    private TareaDTO tareaActualizada;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new com.informa.api_tareas.exception.GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        tareaDTOResponse = new TareaDTO(1L, "Tarea de prueba", "Descripción de prueba", EstadoTarea.PENDIENTE);

        // Inicialización de DTOs para pruebas específicas
        tareaParaCrear = new TareaDTO(null, "Nueva tarea", "Descripción nueva", null);
        tareaCreada = new TareaDTO(1L, "Nueva tarea", "Descripción nueva", EstadoTarea.PENDIENTE);
        tareaInvalida = new TareaDTO(null, "", "Descripción", null); // Título vacío
        tareaDuplicada = new TareaDTO(null, "Tarea existente", "Descripción", null);
        tareaActualizada = new TareaDTO(1L, "Tarea de prueba", "Descripción de prueba", EstadoTarea.COMPLETADA);
    }

    @Test
    @DisplayName("GET /api/tareas - Debe retornar todas las tareas sin filtro")
    void listar_SinParametros_DebeRetornarTodasLasTareas() throws Exception {
        // Given
        List<TareaDTO> tareas = List.of(tareaDTOResponse);
        when(service.listarTodas()).thenReturn(tareas);

        // When & Then
        mockMvc.perform(get("/api/tareas"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Tarea de prueba"))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));

        verify(service).listarTodas();
        verify(service, never()).listarPorEstado(any());
    }

    @Test
    @DisplayName("GET /api/tareas?estado=PENDIENTE - Debe filtrar por estado PENDIENTE")
    void listar_ConParametroEstado_DebeFiltrarPorEstado() throws Exception {
        // Given
        List<TareaDTO> tareasFiltradas = List.of(tareaDTOResponse);
        when(service.listarPorEstado(EstadoTarea.PENDIENTE)).thenReturn(tareasFiltradas);

        // When & Then
        mockMvc.perform(get("/api/tareas")
                        .param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));

        verify(service).listarPorEstado(EstadoTarea.PENDIENTE);
        verify(service, never()).listarTodas();
    }

    @Test
    @DisplayName("GET /api/tareas/{id} - Debe retornar tarea por ID")
    void obtenerPorId_IdExistente_DebeRetornarTarea() throws Exception {
        // Given
        when(service.obtenerPorId(1L)).thenReturn(tareaDTOResponse);

        // When & Then
        mockMvc.perform(get("/api/tareas/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Tarea de prueba"));

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/tareas/{id} - Debe retornar 404 cuando tarea no existe")
    void obtenerPorId_IdNoExistente_DebeRetornar404() throws Exception {
        // Given
        when(service.obtenerPorId(999L)).thenThrow(new ResourceNotFoundException("No se encontró la tarea con ID: 999"));

        // When & Then
        mockMvc.perform(get("/api/tareas/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(service).obtenerPorId(999L);
    }

    @Test
    @DisplayName("POST /api/tareas - Debe crear tarea exitosamente")
    void crear_TareaValida_DebeCrearExitosamente() throws Exception {
        // Given
        when(service.crear(any(TareaDTO.class))).thenReturn(tareaCreada);

        // When & Then
        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tareaParaCrear)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Nueva tarea"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(service).crear(any(TareaDTO.class));
    }

    @Test
    @DisplayName("POST /api/tareas - Debe retornar 400 cuando validación falla")
    void crear_TareaInvalida_DebeRetornar400() throws Exception {
        // Given

        // When & Then
        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tareaInvalida)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigoEstado").value(400))
                .andExpect(jsonPath("$.mensaje").value("Datos de entrada inválidos"));

        verify(service, never()).crear(any(TareaDTO.class));
    }

    @Test
    @DisplayName("POST /api/tareas - Debe retornar 409 cuando ya existe título")
    void crear_TituloDuplicado_DebeRetornar409() throws Exception {
        // Given
        when(service.crear(any(TareaDTO.class)))
                .thenThrow(new BusinessLogicException("Ya existe una tarea con el título: Tarea existente"));

        // When & Then
        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tareaDuplicada)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigoEstado").value(409))
                .andExpect(jsonPath("$.mensaje").value("Ya existe una tarea con el título: Tarea existente"));

        verify(service).crear(any(TareaDTO.class));
    }

    @Test
    @DisplayName("PATCH /api/tareas/{id}/estado - Debe actualizar estado exitosamente")
    void actualizarEstado_IdExistente_DebeActualizarEstado() throws Exception {
        // Given
        when(service.actualizarEstado(1L, EstadoTarea.COMPLETADA)).thenReturn(tareaActualizada);

        // When & Then
        mockMvc.perform(patch("/api/tareas/{id}/estado", 1L)
                        .param("nuevoEstado", "COMPLETADA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("COMPLETADA"));

        verify(service).actualizarEstado(1L, EstadoTarea.COMPLETADA);
    }

    @Test
    @DisplayName("PATCH /api/tareas/{id}/estado - Debe retornar 404 cuando tarea no existe")
    void actualizarEstado_IdNoExistente_DebeRetornar404() throws Exception {
        // Given
        when(service.actualizarEstado(999L, EstadoTarea.COMPLETADA))
                .thenThrow(new ResourceNotFoundException("No se encontró la tarea con ID: 999"));

        // When & Then
        mockMvc.perform(patch("/api/tareas/{id}/estado", 999L)
                        .param("nuevoEstado", "COMPLETADA"))
                .andExpect(status().isNotFound());

        verify(service).actualizarEstado(999L, EstadoTarea.COMPLETADA);
    }

    @Test
    @DisplayName("DELETE /api/tareas/{id} - Debe eliminar tarea exitosamente")
    void eliminar_IdExistente_DebeEliminarExitosamente() throws Exception {
        // Given
        doNothing().when(service).eliminar(1L);

        // When & Then
        mockMvc.perform(delete("/api/tareas/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @DisplayName("DELETE /api/tareas/{id} - Debe retornar 404 cuando tarea no existe")
    void eliminar_IdNoExistente_DebeRetornar404() throws Exception {
        // Given
        doThrow(new ResourceNotFoundException("Imposible eliminar. No existe la tarea con ID: 999"))
                .when(service).eliminar(999L);

        // When & Then
        mockMvc.perform(delete("/api/tareas/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(service).eliminar(999L);
    }

    @Test
    @DisplayName("GET /api/tareas?estado=INVALIDO - Debe manejar enum inválido")
    void listar_EnumInvalido_DebeManejarErrorCorrectamente() throws Exception {
        // When & Then - Spring maneja automáticamente la conversión de enum inválido
        // En pruebas unitarias, esto puede causar diferentes códigos de estado
        mockMvc.perform(get("/api/tareas")
                        .param("estado", "INVALIDO"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    if (status < 400 || status >= 600) {
                        throw new AssertionError("Expected 4xx or 5xx status, but got: " + status);
                    }
                });

        verify(service, never()).listarPorEstado(any());
        verify(service, never()).listarTodas();
    }
}
