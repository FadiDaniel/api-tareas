package com.informa.api_tareas.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones.
 * Centraliza el manejo de errores y proporciona respuestas consistentes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Constantes de mensajes
    private static final String RECURSO_NO_ENCONTRADO_MSG = "El recurso solicitado no existe en la base de datos.";
    private static final String REGLA_NEGOCIO_VIOLADA_MSG = "Regla de negocio violada.";
    private static final String DATOS_INVALIDOS_MSG = "Datos de entrada inválidos";
    private static final String ERROR_JSON_MSG = "Error en el formato del JSON";
    private static final String RECURSO_NO_ENCONTRADO_STATIC_MSG = "Recurso estático o endpoint no encontrado";
    private static final String ERROR_INTERNO_MSG = "Ocurrió un error interno inesperado";

    // Rutas protegidas de infraestructura
    private static final String[] PROTECTED_PATHS = {"h2-console", "swagger", "actuator"};

    /**
     * Maneja excepciones de recursos no encontrados en la base de datos.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(ex.getMessage(), RECURSO_NO_ENCONTRADO_MSG, HttpStatus.NOT_FOUND);
    }

    /**
     * Maneja excepciones de violación de reglas de negocio.
     */
    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorResponse> handleBusinessLogic(BusinessLogicException ex) {
        return buildErrorResponse(ex.getMessage(), REGLA_NEGOCIO_VIOLADA_MSG, HttpStatus.CONFLICT);
    }

    /**
     * Maneja errores de validación de argumentos en peticiones.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return buildErrorResponse(DATOS_INVALIDOS_MSG, details, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja errores en formato de JSON, incluyendo enumeraciones inválidas.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidEnumValue(HttpMessageNotReadableException ex) {
        String userMessage = ERROR_JSON_MSG;
        String technicalDetails = ex.getMessage();

        if (ex.getCause() instanceof InvalidFormatException invalidFormatEx) {
            userMessage = buildEnumErrorMessage(invalidFormatEx);
            technicalDetails = buildEnumErrorDetails(invalidFormatEx);
        }

        return buildErrorResponse(userMessage, technicalDetails, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja recursos no encontrados protegiendo rutas de infraestructura (H2, Swagger, Actuator).
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex) throws NoResourceFoundException {
        if (isProtectedPath(ex.getResourcePath())) {
            throw ex;
        }

        return buildErrorResponse(RECURSO_NO_ENCONTRADO_STATIC_MSG, ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    /**
     * Maneja todas las demás excepciones no capturadas.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex) {
        return buildErrorResponse(ERROR_INTERNO_MSG, ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Constructor privado de ErrorResponse para evitar redundancia.
     */
    private ResponseEntity<ErrorResponse> buildErrorResponse(String message, String details, HttpStatus status) {
        ErrorResponse error = new ErrorResponse(
                message,
                status.value(),
                System.currentTimeMillis(),
                details
        );
        return new ResponseEntity<>(error, status);
    }

    /**
     * Construye un mensaje de error para enumeraciones inválidas.
     */
    private String buildEnumErrorMessage(InvalidFormatException ex) {
        if (!ex.getTargetType().isEnum() || ex.getPath().isEmpty()) {
            return ERROR_JSON_MSG;
        }
        return String.format("Valor inválido para el campo '%s'", ex.getPath().get(0).getFieldName());
    }

    /**
     * Construye los detalles técnicos para enumeraciones inválidas.
     */
    private String buildEnumErrorDetails(InvalidFormatException ex) {
        if (!ex.getTargetType().isEnum()) {
            return ex.getMessage();
        }

        Object[] enumConstants = ex.getTargetType().getEnumConstants();
        return String.format("El valor '%s' no es válido. Los valores permitidos son: %s",
                ex.getValue(),
                Arrays.toString(enumConstants));
    }

    /**
     * Verifica si una ruta pertenece a rutas protegidas de infraestructura.
     */
    private boolean isProtectedPath(String resourcePath) {
        return Arrays.stream(PROTECTED_PATHS).anyMatch(resourcePath::contains);
    }
}
