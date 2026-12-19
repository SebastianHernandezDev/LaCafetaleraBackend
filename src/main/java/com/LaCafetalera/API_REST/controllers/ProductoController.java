package com.LaCafetalera.API_REST.controllers;

import com.LaCafetalera.API_REST.DTO.ProductoRequest;
import com.LaCafetalera.API_REST.DTO.ProductoResponse;
import com.LaCafetalera.API_REST.services.IProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Productos")
@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final IProductoService productoService;

    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }

    @Operation(summary = "Listar productos activos (publico)")
    @SecurityRequirements
    @GetMapping
    public List<ProductoResponse> getAll() {
        return productoService.getAll();
    }

    @Operation(summary = "Obtener un producto (publico)")
    @SecurityRequirements
    @GetMapping("/{id}")
    public ProductoResponse getById(@PathVariable Long id) {
        return productoService.getById(id);
    }

    @Operation(summary = "Crear producto (ADMIN)")
    @PostMapping
    public ResponseEntity<ProductoResponse> create(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.create(request));
    }

    @Operation(summary = "Actualizar producto (ADMIN)")
    @PutMapping("/{id}")
    public ProductoResponse update(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.update(id, request);
    }

    @Operation(summary = "Eliminar producto (ADMIN). Si tiene ventas se aplica borrado logico")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
