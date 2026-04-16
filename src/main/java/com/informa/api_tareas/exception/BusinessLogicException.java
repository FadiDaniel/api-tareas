package com.informa.api_tareas.exception;

// 409 - Violación de Reglas de Negocio
public class BusinessLogicException extends RuntimeException {
    public BusinessLogicException(String message) {
        super(message);
    }
}
