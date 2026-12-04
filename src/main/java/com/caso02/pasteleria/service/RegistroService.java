package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.Usuario;
import com.Caso02.pasteleria.domain.Rol;
import com.Caso02.pasteleria.repository.UsuarioRepository;
import com.Caso02.pasteleria.repository.RolRepository;
import jakarta.mail.MessagingException;
import java.util.HashSet;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            CorreoService correoService) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public void crearUsuario(Usuario usuario)
            throws MessagingException {

        if (usuarioRepository.findByUsername(
                usuario.getUsername()).isPresent()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado.");
        }
        
        if (usuarioRepository.findByCorreo(
                usuario.getCorreo()).isPresent()) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado.");
        }
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el rol CLIENTE."));
        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(
                UUID.randomUUID().toString());
        usuario.setRoles(new HashSet<>());
        usuario.getRoles().add(rolCliente);
        usuarioRepository.save(usuario);
        correoService.enviarCorreoActivacion(usuario);
    }

    @Transactional
    public boolean activarUsuario(String token) {
        Usuario usuario = usuarioRepository
                .findByTokenActivacion(token)
                .orElse(null);
        if (usuario == null) {
            return false;
        }

        if (Boolean.TRUE.equals(usuario.getActivo())) {
            return false;
        }
        usuario.setActivo(true);
        usuario.setTokenActivacion(null);
        usuarioRepository.save(usuario);
        return true;
    }
}