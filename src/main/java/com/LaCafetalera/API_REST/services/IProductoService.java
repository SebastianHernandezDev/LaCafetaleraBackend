package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.ProductoRequest;
import com.LaCafetalera.API_REST.DTO.ProductoResponse;

import java.util.List;

public interface IProductoService {
    List<ProductoResponse> getAll();
    ProductoResponse getById(Long id);
    ProductoResponse create(ProductoRequest request);
    ProductoResponse update(Long id, ProductoRequest request);
    void deleteById(Long id);
}
