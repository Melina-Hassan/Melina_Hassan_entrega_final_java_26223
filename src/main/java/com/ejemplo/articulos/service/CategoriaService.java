package com.ejemplo.articulos.service;

import com.ejemplo.articulos.model.Categoria;
import java.util.List;
import java.util.Optional;

public interface CategoriaService {
    List<Categoria> listarCategorias();
    Optional<Categoria> obtenerCategoriaPorCodigo(Long codigo);
    Categoria guardarCategoria(Categoria categoria);
    Categoria actualizarCategoria(Long codigo, Categoria categoria);
    void eliminarCategoria(Long codigo);
}