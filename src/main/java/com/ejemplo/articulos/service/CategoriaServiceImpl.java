package com.ejemplo.articulos.service;

import com.ejemplo.articulos.model.Categoria;
import com.ejemplo.articulos.repository.ArticuloRepository;
import com.ejemplo.articulos.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ArticuloRepository articuloRepository;

    @Autowired
    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, ArticuloRepository articuloRepository) {
        this.categoriaRepository = categoriaRepository;
        this.articuloRepository = articuloRepository;
    }

    @Override
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Override
    public Optional<Categoria> obtenerCategoriaPorCodigo(Long codigo) {
        return categoriaRepository.findById(codigo);
    }

    @Override
    public Categoria guardarCategoria(Categoria categoria) {
        String nombreLimpio = categoria.getNombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
        }
        categoria.setNombre(nombreLimpio);
        categoria.setDescripcion(categoria.getDescripcion().trim());
        return categoriaRepository.save(categoria);
    }

    @Override
    public Categoria actualizarCategoria(Long codigo, Categoria datosNuevos) {
        Categoria existente = categoriaRepository.findById(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe una categoría con ese código."));
        String nombreLimpio = datosNuevos.getNombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCaseAndCodigoNot(nombreLimpio, codigo)) {
            throw new IllegalArgumentException("Ya existe otra categoría con ese nombre.");
        }
        existente.setNombre(nombreLimpio);
        existente.setDescripcion(datosNuevos.getDescripcion().trim());
        return categoriaRepository.save(existente);
    }

    @Override
    public void eliminarCategoria(Long codigo) {
        if (articuloRepository.existsByCategoriaCodigo(codigo)) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene artículos asociados.");
        }
        categoriaRepository.deleteById(codigo);
    }
}
