package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.PedidoRequest;
import com.LaCafetalera.API_REST.DTO.PedidoResponse;

import java.util.List;

public interface IPedidoService {
    PedidoResponse create(String emailCliente, PedidoRequest request);
    List<PedidoResponse> getByCliente(String emailCliente);
    List<PedidoResponse> getAll();
    PedidoResponse getById(Long id, String emailSolicitante, boolean esAdmin);
    void deleteById(Long id);
}
