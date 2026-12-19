package com.LaCafetalera.API_REST.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        Map<String, String> detalles
) {
    public static ApiError of(int status, String error, String mensaje, String path) {
        return new ApiError(Instant.now(), status, error, mensaje, path, Map.of());
    }
}
