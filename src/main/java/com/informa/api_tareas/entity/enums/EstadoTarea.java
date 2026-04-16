package com.informa.api_tareas.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum EstadoTarea {
    PENDIENTE,
    COMPLETADA;

    @JsonCreator
    public static EstadoTarea fromValue(String value) {
        for (EstadoTarea estado : EstadoTarea.values()) {
            if (estado.name().equalsIgnoreCase(value)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + value);
    }
}