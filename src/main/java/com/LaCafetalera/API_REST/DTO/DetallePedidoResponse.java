package com.LaCafetalera.API_REST.DTO;

import com.LaCafetalera.API_REST.models.DetallePedido;

public record DetallePedidoResponse(
        Long idProducto,
        String nombreProducto,
        int cantidad,
        Long precioUnitario,
        Long subtotal
) {
    public static DetallePedidoResponse from(DetallePedido d) {
        Long precio = d.getPrecioUnitario() != null
                ? d.getPrecioUnitario()
                : (d.getCantidad() > 0 ? d.getSubtotal() / d.getCantidad() : 0L);
        return new DetallePedidoResponse(
                d.getProducto() != null ? d.getProducto().getId() : null,
                d.getProducto() != null ? d.getProducto().getNombre() : "Producto no disponible",
                d.getCantidad(),
                precio,
                d.getSubtotal()
        );
    }
}
