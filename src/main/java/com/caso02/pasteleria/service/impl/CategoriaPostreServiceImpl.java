package com.caso02.pasteleria.service.impl;

import com.Caso02.pasteleria.domain.CategoriaPostre;
import com.Caso02.pasteleria.repository.CategoriaPostreRepository;
import com.Caso02.pasteleria.service.CategoriaPostreService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaPostreRepository;
    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> getCategorias(boolean activo) {
        if (activo) {
            return categoriaPostreRepository.findByActivoTrue();
        }
        return categoriaPostreRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> getCategoria(Integer idCategoria) {
        return categoriaPostreRepository.findById(idCategoria);
    }

    @Override
    @Transactional
    public void save(CategoriaPostre categoriaPostre) {
        categoriaPostreRepository.save(categoriaPostre);
    }

    @Override
    @Transactional
    public void delete(Integer idCategoria) {

        if (!categoriaPostreRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException(
                    "La categoria ID: " + idCategoria + " no existe."
            );
        }
        try {
            categoriaPostreRepository.deleteById(idCategoria);
            categoriaPostreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar la categoria porque tiene postres asociados en este.",
                    e
            );
        }
    }
}