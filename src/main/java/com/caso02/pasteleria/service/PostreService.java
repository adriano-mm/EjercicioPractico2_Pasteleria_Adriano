package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PostreService {

    public List<Postre> getPostres(boolean activo);
    public Optional<Postre> getPostre(Integer idPostre);
    public void save(Postre postre);
    public void delete(Integer idPostre);
    public List<Postre> consultaDerivada(Integer idCategoria);
    public List<Postre> consultaJPQL(
            BigDecimal precioMinimo,
            BigDecimal precioMaximo
    );
    public List<Object[]> consultaSQL();
}