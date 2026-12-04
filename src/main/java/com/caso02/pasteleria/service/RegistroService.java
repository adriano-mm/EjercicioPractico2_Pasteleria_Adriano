package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.Usuario;
import com.Caso02.pasteleria.domain.Rol;
import com.Caso02.pasteleria.repository.UsuarioRepository;
import com.Caso02.pasteleria.repository.RolRepository;
import jakarta.mail.MessagingException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final CorreoService correoService;
    private final PasswordEncoder passwordEncoder;

    @Value("${servidor.http}")
    private String servidor;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            CorreoService correoService,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.correoService = correoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public void crearUsuario(Usuario usuario) throws MessagingException {
        if (usuarioRepository.existsByUsernameOrCorreo(
                usuario.getUsername(), usuario.getCorreo())) {
            throw new IllegalArgumentException(
                    "El nombre de usuario o el correo ya están registrados.");
        }
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el rol CLIENTE en la base de datos."));
        String token = UUID.randomUUID().toString();
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(token);
        usuario.getRoles().clear();
        usuario.getRoles().add(rolCliente);
        usuarioRepository.save(usuario);
        String enlace = servidor + "/registro/activar?token=" + token;
        String contenido = """
                <h2>Bienvenido a Dulce Antojo</h2>
                <p>Gracias por registrarte.</p>
                <p>Para activar tu cuenta, utiliza el siguiente enlace:</p>
                <a href="%s">Activar mi cuenta</a>
                <p>Si no solicitaste este registro, ignorara este correo.</p>
                """.formatted(enlace);
        correoService.enviarCorreoHtml(
                usuario.getCorreo(),
                "Activación de cuenta - Dulce Antojo",
                contenido
        );
    }

    @Transactional
    public boolean activarUsuario(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        var usuarioOpt = usuarioRepository.findByTokenActivacion(token);
        if (usuarioOpt.isEmpty()) {
            return false;
        }
        Usuario usuario = usuarioOpt.get();
        if (Boolean.TRUE.equals(usuario.getActivo())) {
            return false;
        }
        usuario.setActivo(true);
        usuario.setTokenActivacion(null);
        usuarioRepository.save(usuario);
        return true;
    }
}