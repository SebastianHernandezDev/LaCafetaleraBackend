package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.CategoriaRequest;
import com.LaCafetalera.API_REST.DTO.CategoriaResponse;

import java.util.List;

public interface ICategoriaService {
    List<CategoriaResponse> getAll();
    CategoriaResponse getById(Long id);
    CategoriaResponse create(CategoriaRequest request);
    CategoriaResponse update(Long id, CategoriaRequest request);
    void deleteById(Long id);
}
