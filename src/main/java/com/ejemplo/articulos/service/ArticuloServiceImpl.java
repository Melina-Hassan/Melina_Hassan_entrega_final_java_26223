
// Paquete del servicio de implementación
package com.ejemplo.articulos.service;

import com.ejemplo.articulos.model.Articulo;
import com.ejemplo.articulos.model.ArticuloAlimenticio;
import com.ejemplo.articulos.model.ArticuloElectronico;
import com.ejemplo.articulos.model.ArticuloLimpieza;
import com.ejemplo.articulos.model.ArticuloTextil;
import com.ejemplo.articulos.model.Categoria;
import com.ejemplo.articulos.repository.ArticuloRepository;
import com.ejemplo.articulos.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Anotación que indica que esta clase es un servicio de Spring
@Service
public class ArticuloServiceImpl implements ArticuloService {

    // Inyección del repositorio que maneja los datos
    private final ArticuloRepository articuloRepository;
    private final CategoriaRepository categoriaRepository;

    // Constructor con @Autowired para inyectar dependencias
    @Autowired
    public ArticuloServiceImpl(ArticuloRepository articuloRepository, CategoriaRepository categoriaRepository) {
        this.articuloRepository = articuloRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // Implementación para listar artículos
    @Override
    public List<Articulo> listarArticulos() {
        return articuloRepository.findAll();
    }

    // Implementación para buscar artículo por ID
    @Override
    // que es Optional?
    // Optional es una clase que representa un valor que puede o no estar presente.
    // Se usa para evitar NullPointerExceptions al trabajar con valores que pueden ser nulos.
    // En este caso, devuelve un Optional<Articulo> que puede contener un artículo
    // si se encuentra, o estar vacío si no se encuentra.
    // ¿Por qué usar Optional?
    // Permite manejar de manera segura la ausencia de un valor sin usar null.
    // Esto es útil para evitar errores comunes de programación relacionados con null.
    public Optional<Articulo> obtenerArticuloPorId(Long id) {
        return articuloRepository.findById(id);
    }

    // Implementación para guardar un nuevo artículo
   @Override
    public Articulo guardarArticulo(Articulo articulo) {
    
        if (articulo.getCategoria() == null || articulo.getCategoria().getCodigo() == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }         
        Long catCodigo = articulo.getCategoria().getCodigo();
        Categoria categoria = categoriaRepository.findById(catCodigo)
            .orElseThrow(() -> new IllegalArgumentException("La categoría ingresada no existe."));

        String nombreLimpio = articulo.getNombre().trim();
        if (articuloRepository.existsByNombreIgnoreCaseAndCategoriaCodigo(nombreLimpio, catCodigo)) {
            throw new IllegalArgumentException("Ya existe un artículo con ese nombre dentro de esa categoría.");
        }

        articulo.setNombre(nombreLimpio);
        articulo.setCategoria(categoria);
        return articuloRepository.save(articulo);
    }
    
    // Implementación para actualizar artículo
    @Override
    public Articulo actualizarArticulo(Long codigo, Articulo datosNuevos) {
    
        Articulo existente = articuloRepository.findById(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe un artículo con ese código."));

        Long catCodigo = datosNuevos.getCategoria().getCodigo();
        Categoria categoria = categoriaRepository.findById(catCodigo)
                .orElseThrow(() -> new IllegalArgumentException("La categoría ingresada no existe."));

        String nombreLimpio = datosNuevos.getNombre().trim();
        if (articuloRepository.existsByNombreIgnoreCaseAndCategoriaCodigoAndCodigoNot(nombreLimpio, catCodigo, codigo)) {
            throw new IllegalArgumentException("Ya existe otro artículo con ese nombre dentro de esa categoría.");
        }

        existente.setNombre(nombreLimpio);
        existente.setPrecio(datosNuevos.getPrecio());
        existente.setCategoria(categoria);

        if (existente instanceof ArticuloElectronico && datosNuevos instanceof ArticuloElectronico) {
            ArticuloElectronico elecExistente = (ArticuloElectronico) existente;
            ArticuloElectronico elecNuevo = (ArticuloElectronico) datosNuevos;
            elecExistente.setGarantiaMeses(elecNuevo.getGarantiaMeses());
        }

        if (existente instanceof ArticuloAlimenticio && datosNuevos instanceof ArticuloAlimenticio) {
            ArticuloAlimenticio alimExistente = (ArticuloAlimenticio) existente;
            ArticuloAlimenticio alimNuevo = (ArticuloAlimenticio) datosNuevos;
            alimExistente.setFechaCaducidad(alimNuevo.getFechaCaducidad());
        }

        if (existente instanceof ArticuloLimpieza && datosNuevos instanceof ArticuloLimpieza) {
            ArticuloLimpieza limpExistente = (ArticuloLimpieza) existente;
            ArticuloLimpieza limpNuevo = (ArticuloLimpieza) datosNuevos;
            limpExistente.setVolumenLitros(limpNuevo.getVolumenLitros());
        }

        if (existente instanceof ArticuloTextil && datosNuevos instanceof ArticuloTextil) {
            ArticuloTextil texExistente = (ArticuloTextil) existente;
            ArticuloTextil texNuevo = (ArticuloTextil) datosNuevos;
            texExistente.setTalle(texNuevo.getTalle());
            texExistente.setMaterial(texNuevo.getMaterial());
        }

        if (datosNuevos.getImagen() != null && !datosNuevos.getImagen().isEmpty()) {
        existente.setImagen(datosNuevos.getImagen());
        }

        return articuloRepository.save(existente);
    }

    // Implementación para eliminar artículo
    @Override
    public void eliminarArticulo(Long id) {
        articuloRepository.deleteById(id);
    }
}
