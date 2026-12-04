package com.Caso02.pasteleria.repository;

import com.Caso02.pasteleria.domain.Rol;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolRepository
        extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombre(String nombre);
}
