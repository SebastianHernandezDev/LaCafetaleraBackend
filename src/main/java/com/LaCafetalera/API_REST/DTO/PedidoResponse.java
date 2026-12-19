package com.LaCafetalera.API_REST.DTO;

import com.LaCafetalera.API_REST.models.Pedido;
import com.LaCafetalera.API_REST.models.Usuario;

import java.util.Date;
import java.util.List;

public record PedidoResponse(
        Long id,
        Date fechaPedido,
        Long total,
        String cliente,
        String email,
        String telefono,
        List<DetallePedidoResponse> items
) {
    public static PedidoResponse from(Pedido p) {
        Usuario u = p.getUsuario();
        return new PedidoResponse(
                p.getId(),
                p.getFechaPedido(),
                p.getTotal(),
                u.getNombre() + " " + u.getApellido(),
                u.getEmail(),
                u.getTelefono(),
                p.getDetallePedidoList().stream().map(DetallePedidoResponse::from).toList()
        );
    }
}
