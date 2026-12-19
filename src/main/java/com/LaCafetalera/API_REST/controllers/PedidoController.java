package com.LaCafetalera.API_REST.controllers;

import com.LaCafetalera.API_REST.DTO.PedidoRequest;
import com.LaCafetalera.API_REST.DTO.PedidoResponse;
import com.LaCafetalera.API_REST.services.IPedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pedidos")
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final IPedidoService pedidoService;

    public PedidoController(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(summary = "Crear un pedido con sus productos (usuario autenticado)")
    @PostMapping
    public ResponseEntity<PedidoResponse> create(Authentication authentication,
                                                 @Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.create(authentication.getName(), request));
    }

    @Operation(summary = "Pedidos del usuario autenticado")
    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> mine(Authentication authentication) {
        return pedidoService.getByCliente(authentication.getName());
    }

    @Operation(summary = "Detalle de un pedido (propio, o cualquiera si es ADMIN)")
    @GetMapping("/{id}")
    public PedidoResponse getById(@PathVariable Long id, Authentication authentication) {
        return pedidoService.getById(id, authentication.getName(), isAdmin(authentication));
    }

    @Operation(summary = "Listar todos los pedidos (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<PedidoResponse> getAll() {
        return pedidoService.getAll();
    }

    @Operation(summary = "Cancelar un pedido y devolver stock (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pedidoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
