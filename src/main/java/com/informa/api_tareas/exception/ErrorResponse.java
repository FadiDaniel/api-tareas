package com.informa.api_tareas.exception;

public record ErrorResponse( // Clase que normalmente ubicaría en el package dto, pero para facilitar una revision global del proyecto la dejare aqui
        String mensaje,
        int codigoEstado,
        long timestamp,
        String detalle
) {}