package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.RegisterRequest;
import com.LaCafetalera.API_REST.DTO.UsuarioResponse;
import com.LaCafetalera.API_REST.exceptions.BusinessException;
import com.LaCafetalera.API_REST.exceptions.ResourceNotFoundException;
import com.LaCafetalera.API_REST.models.Rol;
import com.LaCafetalera.API_REST.models.Usuario;
import com.LaCafetalera.API_REST.repositories.IUsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService implements IUsuarioService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(IUsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> getAll() {
        return usuarioRepository.findAll(Sort.by("idUsuario")).stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse getById(Long id) {
        return UsuarioResponse.from(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse getByEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @Override
    public UsuarioResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Ya existe una cuenta registrada con ese correo");
        }
        Usuario usuario = new Usuario(
                request.nombre().trim(),
                request.apellido().trim(),
                request.telefono().trim(),
                email,
                passwordEncoder.encode(request.contrasena())
        );
        // El rol nunca se toma del cliente: todo registro publico es CLIENTE.
        usuario.setRol(Rol.CLIENTE);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponse setHabilitado(Long id, boolean habilitado, String emailSolicitante) {
        Usuario usuario = find(id);
        protegerCuenta(usuario, emailSolicitante);
        usuario.setHabilitado(habilitado);
        return UsuarioResponse.from(usuario);
    }

    @Override
    public void deleteById(Long id, String emailSolicitante) {
        Usuario usuario = find(id);
        protegerCuenta(usuario, emailSolicitante);
        usuarioRepository.delete(usuario);
    }

    /** Un administrador no puede modificarse a si mismo ni a otros administradores desde la API. */
    private void protegerCuenta(Usuario objetivo, String emailSolicitante) {
        if (objetivo.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new BusinessException("No puede modificar o eliminar su propia cuenta");
        }
        if (objetivo.getRol() == Rol.ADMIN) {
            throw new BusinessException("Las cuentas de administrador no pueden modificarse desde la API");
        }
    }

    private Usuario find(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
    }
}
