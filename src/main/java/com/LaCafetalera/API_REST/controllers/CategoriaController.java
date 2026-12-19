package com.LaCafetalera.API_REST.controllers;

import com.LaCafetalera.API_REST.DTO.CategoriaRequest;
import com.LaCafetalera.API_REST.DTO.CategoriaResponse;
import com.LaCafetalera.API_REST.services.ICategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorias")
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final ICategoriaService categoriaService;

    public CategoriaController(ICategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Operation(summary = "Listar categorias (publico)")
    @SecurityRequirements
    @GetMapping
    public List<CategoriaResponse> getAll() {
        return categoriaService.getAll();
    }

    @Operation(summary = "Obtener una categoria (publico)")
    @SecurityRequirements
    @GetMapping("/{id}")
    public CategoriaResponse getById(@PathVariable Long id) {
        return categoriaService.getById(id);
    }

    @Operation(summary = "Crear categoria (ADMIN)")
    @PostMapping
    public ResponseEntity<CategoriaResponse> create(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.create(request));
    }

    @Operation(summary = "Actualizar categoria (ADMIN)")
    @PutMapping("/{id}")
    public CategoriaResponse update(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return categoriaService.update(id, request);
    }

    @Operation(summary = "Eliminar categoria sin productos activos (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoriaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
