package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.AuthResponse;
import com.LaCafetalera.API_REST.DTO.LoginRequest;
import com.LaCafetalera.API_REST.models.Usuario;
import com.LaCafetalera.API_REST.repositories.IUsuarioRepository;
import com.LaCafetalera.API_REST.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final IUsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       IUsuarioRepository usuarioRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    /**
     * Autentica contra la base de datos (BCrypt). No existe ningun usuario ni contrasena
     * embebidos en el codigo: el administrador es un registro mas con rol ADMIN.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.contrasena()));

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        return new AuthResponse(
                jwtService.generateToken(usuario),
                "Bearer",
                jwtService.getExpirationSeconds(),
                usuario.getRol().name().toLowerCase(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getTelefono()
        );
    }
}
