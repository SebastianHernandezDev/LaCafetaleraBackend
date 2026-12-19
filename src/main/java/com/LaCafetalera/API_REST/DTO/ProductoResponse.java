package com.LaCafetalera.API_REST.DTO;

import com.LaCafetalera.API_REST.models.Producto;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        Long precioUnitario,
        int stock,
        String imagen,
        Long idCategoria,
        String nombreCategoria
) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecioUnitario(),
                p.getStock(),
                p.getImagen(),
                p.getCategoria() != null ? p.getCategoria().getIdCategoria() : null,
                p.getCategoria() != null ? p.getCategoria().getNombreCategoria() : null
        );
    }
}
