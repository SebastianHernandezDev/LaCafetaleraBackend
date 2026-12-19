package com.LaCafetalera.API_REST.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PedidoRequest(
        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Size(max = 50, message = "El pedido admite maximo 50 lineas")
        List<@Valid ItemPedidoRequest> items
) {
}
