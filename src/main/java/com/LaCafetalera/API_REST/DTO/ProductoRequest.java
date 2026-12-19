package com.LaCafetalera.API_REST.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 120, message = "El nombre admite maximo 120 caracteres")
        String nombre,

        @NotNull(message = "La categoria es obligatoria")
        Long idCategoria,

        @NotNull(message = "El precio es obligatorio")
        @Min(value = 1, message = "El precio debe ser mayor que cero")
        Long precioUnitario,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        @Max(value = 100000, message = "El stock maximo es 100000")
        Integer stock,

        @Size(max = 2000, message = "La descripcion admite maximo 2000 caracteres")
        String descripcion,

        @Size(max = 3_000_000, message = "La imagen supera el tamano permitido (aprox. 2 MB)")
        String imagen
) {
}
