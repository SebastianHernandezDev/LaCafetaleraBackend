package com.LaCafetalera.API_REST.controllers;

import com.LaCafetalera.API_REST.DTO.AuthResponse;
import com.LaCafetalera.API_REST.DTO.LoginRequest;
import com.LaCafetalera.API_REST.DTO.RegisterRequest;
import com.LaCafetalera.API_REST.DTO.UsuarioResponse;
import com.LaCafetalera.API_REST.services.AuthService;
import com.LaCafetalera.API_REST.services.IUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticacion")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final IUsuarioService usuarioService;

    public AuthController(AuthService authService, IUsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Registrar un cliente nuevo")
    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.register(request));
    }

    @Operation(summary = "Iniciar sesion y obtener un token JWT")
    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Datos del usuario autenticado")
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return usuarioService.getByEmail(authentication.getName());
    }
}
