package com.LaCafetalera.API_REST.DTO;

import com.LaCafetalera.API_REST.models.Categoria;

public record CategoriaResponse(Long idCategoria, String nombreCategoria) {

    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(c.getIdCategoria(), c.getNombreCategoria());
    }
}
