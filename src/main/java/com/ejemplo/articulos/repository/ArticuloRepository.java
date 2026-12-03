
package com.ejemplo.articulos.repository;

import com.ejemplo.articulos.model.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticuloRepository extends JpaRepository<Articulo, Long> {

    // 1. Verifica si una categoría tiene artículos asociados (antes de borrar la categoría)
    boolean existsByCategoriaCodigo(Long categoriaCodigo);

    // 2. Verifica al CREAR si ya existe otro artículo con el mismo nombre en la misma categoría
    boolean existsByNombreIgnoreCaseAndCategoriaCodigo(String nombre, Long categoriaCodigo);

    // 3. Verifica al MODIFICAR si existe otro artículo (con distinto código) con el mismo nombre y categoría
    boolean existsByNombreIgnoreCaseAndCategoriaCodigoAndCodigoNot(String nombre, Long categoriaCodigo, Long codigo);
}