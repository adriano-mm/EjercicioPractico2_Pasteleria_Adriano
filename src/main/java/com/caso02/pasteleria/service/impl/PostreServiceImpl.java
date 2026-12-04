package com.Caso02.pasteleria.service.impl;

import com.Caso02.pasteleria.domain.Postre;
import com.Caso02.pasteleria.repository.PostreRepository;
import com.Caso02.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Postre> getPostres(boolean activo) {
        if (activo) {
            return postreRepository.findByActivoTrue();
        }
        return postreRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Postre> getPostre(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Override
    @Transactional
    public void save(Postre postre) {
        postreRepository.save(postre);
    }

    @Override
    @Transactional
    public void delete(Integer idPostre) {

        if (!postreRepository.existsById(idPostre)) {
            throw new IllegalArgumentException(
                    "El postre con ID " + idPostre + " no existe."
            );
        }

        try {
            postreRepository.deleteById(idPostre);
            postreRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar el postre porque tiene detalles de pedidos asociados.",
                    e
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultaDerivada(Integer idCategoria) {
        return postreRepository
                .findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(
                        idCategoria
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultaJPQL(
            BigDecimal precioMinimo,
            BigDecimal precioMaximo
    ) {
        return postreRepository.buscarPorRangoPrecio(
                precioMinimo,
                precioMaximo
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> consultaSQL() {
        return postreRepository.obtenerReporteVentasPorPostre();
    }
}