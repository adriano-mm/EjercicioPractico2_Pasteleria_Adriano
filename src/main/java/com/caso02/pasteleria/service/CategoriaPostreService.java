package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {

    public List<CategoriaPostre> getCategorias(boolean activo);
    public Optional<CategoriaPostre> getCategoria(Integer idCategoria);
    public void save(CategoriaPostre categoriaPostre);
    public void delete(Integer idCategoria);

}