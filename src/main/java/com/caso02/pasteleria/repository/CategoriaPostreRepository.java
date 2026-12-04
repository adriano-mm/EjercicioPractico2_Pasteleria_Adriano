package com.Caso02.pasteleria.repository;

import java.util.List;
import com.Caso02.pasteleria.domain.CategoriaPostre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaPostreRepository
        extends JpaRepository<CategoriaPostre, Integer> {
    List<CategoriaPostre> findByActivoTrue();
}
