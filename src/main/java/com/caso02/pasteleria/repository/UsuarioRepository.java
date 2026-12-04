package com.Caso02.pasteleria.repository;

import com.Caso02.pasteleria.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByCorreo(String correo);
    Optional<Usuario> findByTokenActivacion(String tokenActivacion);
    boolean existsByUsernameOrCorreo(String username, String correo);
}