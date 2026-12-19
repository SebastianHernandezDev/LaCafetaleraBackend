package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.RegisterRequest;
import com.LaCafetalera.API_REST.DTO.UsuarioResponse;

import java.util.List;

public interface IUsuarioService {
    List<UsuarioResponse> getAll();
    UsuarioResponse getById(Long id);
    UsuarioResponse getByEmail(String email);
    UsuarioResponse register(RegisterRequest request);
    UsuarioResponse setHabilitado(Long id, boolean habilitado, String emailSolicitante);
    void deleteById(Long id, String emailSolicitante);
}
