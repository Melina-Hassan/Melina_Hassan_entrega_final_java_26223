package com.ejemplo.articulos.controller;

import com.ejemplo.articulos.model.Categoria;
import com.ejemplo.articulos.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Autowired
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<Categoria> listar() {
        return categoriaService.listarCategorias();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Categoria> obtenerPorCodigo(@PathVariable Long codigo) {
        return categoriaService.obtenerCategoriaPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Categoria crear(@RequestBody @Valid Categoria categoria) {
        return categoriaService.guardarCategoria(categoria);
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<Categoria> actualizar(@PathVariable Long codigo, @RequestBody @Valid Categoria categoria) {
        if (categoriaService.obtenerCategoriaPorCodigo(codigo).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(categoriaService.actualizarCategoria(codigo, categoria));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> eliminar(@PathVariable Long codigo) {
        if (categoriaService.obtenerCategoriaPorCodigo(codigo).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        categoriaService.eliminarCategoria(codigo);
        return ResponseEntity.noContent().build();
    }
}
