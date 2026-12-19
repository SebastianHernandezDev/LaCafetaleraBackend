package com.LaCafetalera.API_REST.controllers;

import com.LaCafetalera.API_REST.DTO.UsuarioResponse;
import com.LaCafetalera.API_REST.services.IUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Administracion de usuarios. Todas las rutas requieren rol ADMIN (ver SecurityConfig).
 * Las respuestas nunca incluyen el hash de la contrasena.
 */
@Tag(name = "Usuarios (ADMIN)")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar usuarios")
    @GetMapping
    public List<UsuarioResponse> getAll() {
        return usuarioService.getAll();
    }

    @Operation(summary = "Obtener un usuario")
    @GetMapping("/{id}")
    public UsuarioResponse getById(@PathVariable Long id) {
        return usuarioService.getById(id);
    }

    @Operation(summary = "Habilitar o deshabilitar un cliente")
    @PatchMapping("/{id}/estado")
    public UsuarioResponse setEstado(@PathVariable Long id,
                                     @RequestParam boolean habilitado,
                                     Authentication authentication) {
        return usuarioService.setHabilitado(id, habilitado, authentication.getName());
    }

    @Operation(summary = "Eliminar un cliente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        usuarioService.deleteById(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
