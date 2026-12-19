package com.LaCafetalera.API_REST.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Error de regla de negocio con un codigo HTTP asociado (por defecto 409 Conflict).
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String mensaje) {
        this(HttpStatus.CONFLICT, mensaje);
    }

    public BusinessException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
