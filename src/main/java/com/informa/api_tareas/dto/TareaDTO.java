package com.informa.api_tareas.dto;

import com.informa.api_tareas.entity.enums.EstadoTarea;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TareaDTO(
        Long id,

        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 100)
        String titulo,

        @Size(max = 1500)
        String descripcion,

        EstadoTarea estado
) {}
