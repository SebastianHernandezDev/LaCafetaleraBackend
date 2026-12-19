package com.LaCafetalera.API_REST.DTO;

import com.LaCafetalera.API_REST.models.Usuario;

public record UsuarioResponse(
        Long idUsuario,
        String nombre,
        String apellido,
        String telefono,
        String email,
        String rol,
        boolean habilitado
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(),
                u.getNombre(),
                u.getApellido(),
                u.getTelefono(),
                u.getEmail(),
                u.getRol().name().toLowerCase(),
                u.isHabilitado()
        );
    }
}
