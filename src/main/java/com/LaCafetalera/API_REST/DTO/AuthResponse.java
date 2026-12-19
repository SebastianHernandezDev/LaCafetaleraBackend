package com.LaCafetalera.API_REST.DTO;

public record AuthResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String rol,
        String correo,
        String nombre,
        String apellido,
        String telefono
) {
}
