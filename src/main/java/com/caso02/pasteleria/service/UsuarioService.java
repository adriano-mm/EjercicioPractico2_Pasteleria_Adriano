package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.Usuario;
import com.Caso02.pasteleria.domain.Rol;
import com.Caso02.pasteleria.repository.UsuarioRepository;
import com.Caso02.pasteleria.repository.RolRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Transactional
    public void save(Usuario usuario, List<Integer> idRoles) {
        Integer idUsuario = usuario.getIdUsuario();
        Optional<Usuario> usuarioUsername =
                usuarioRepository.findByUsername(usuario.getUsername());
        if (usuarioUsername.isPresent()
                && !usuarioUsername.get().getIdUsuario().equals(idUsuario)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado.");
        }
        Optional<Usuario> usuarioCorreo =
                usuarioRepository.findByCorreo(usuario.getCorreo());
        if (usuarioCorreo.isPresent()
                && !usuarioCorreo.get().getIdUsuario().equals(idUsuario)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado.");
        }

        if (idUsuario != null) {
            Usuario usuarioActual = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El usuario no existe."));
            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {
                usuario.setPassword(usuarioActual.getPassword());
            } else {
                usuario.setPassword(
                        passwordEncoder.encode(usuario.getPassword()));
            }
            usuario.setActivo(usuarioActual.getActivo());
            usuario.setTokenActivacion(
                    usuarioActual.getTokenActivacion());

        } else {
            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {
                throw new IllegalArgumentException(
                        "La contraseña es obligatoria.");
            }
            usuario.setPassword(
                    passwordEncoder.encode(usuario.getPassword()));
            usuario.setActivo(false);
            usuario.setTokenActivacion(null);
        }
        
        if (idRoles == null || idRoles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un rol.");
        }
        List<Rol> roles = rolRepository.findAllById(idRoles);
        if (roles.size() != idRoles.size()) {
            throw new IllegalArgumentException(
                    "Uno o más roles seleccionados no existen.");
        }
        usuario.setRoles(new HashSet<>(roles));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarEstado(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe."));
        boolean nuevoEstado =
                !Boolean.TRUE.equals(usuario.getActivo());
        usuario.setActivo(nuevoEstado);
        if (nuevoEstado) {
            usuario.setTokenActivacion(null);
        }
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException(
                    "El usuario no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar el usuario porque tiene información asociada.",
                    e);
        }
    }
}