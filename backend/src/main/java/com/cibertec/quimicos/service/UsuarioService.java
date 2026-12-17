package com.cibertec.quimicos.service;

import com.cibertec.quimicos.dto.UsuarioRequest;
import com.cibertec.quimicos.dto.UsuarioResponse;
import com.cibertec.quimicos.exception.RecursoNoEncontradoException;
import com.cibertec.quimicos.exception.ReglaNegocioException;
import com.cibertec.quimicos.model.Usuario;
import com.cibertec.quimicos.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByUsernameAsc().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.password() == null || request.password().length() < 6) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres");
        }
        if (usuarioRepository.existsByUsername(request.username().trim())) {
            throw new ReglaNegocioException("Ya existe el usuario " + request.username());
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(request.username().trim());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setNombres(request.nombres().trim());
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioRequest request, String usernameActual) {
        Usuario usuario = buscar(id);
        if (usuario.getUsername().equals(usernameActual) && (!request.activo() || !"SISTEMAS".equals(request.rol()))) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el acceso de sistemas");
        }
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 6) {
                throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres");
            }
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        usuario.setNombres(request.nombres().trim());
        usuario.setRol(request.rol());
        usuario.setActivo(request.activo());
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));
    }

    private Usuario buscar(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }
}
