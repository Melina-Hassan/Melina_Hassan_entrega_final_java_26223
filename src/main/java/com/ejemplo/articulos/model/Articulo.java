
package com.ejemplo.articulos.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "articulos")
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ArticuloAlimenticio.class, name = "ALIMENTICIO"),
    @JsonSubTypes.Type(value = ArticuloElectronico.class, name = "ELECTRONICO"),
    @JsonSubTypes.Type(value = ArticuloLimpieza.class, name = "LIMPIEZA"),
    @JsonSubTypes.Type(value = ArticuloTextil.class, name = "TEXTIL")
})
public abstract class Articulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long codigo;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    @Column(nullable = false, length = 50)
    protected String nombre;

    @PositiveOrZero(message = "El precio no puede ser negativo")
    @Column(nullable = false)
    protected double precio;

    @NotNull(message = "La categoría es obligatoria")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_codigo", nullable = false)
    protected Categoria categoria;

    public Articulo() {}
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String imagen;

    @JsonProperty("tipoArticulo")
    public abstract String getTipoArticulo();

    @JsonProperty("detalleEspecifico")
    public abstract String getDetalleEspecifico();

    public Long getCodigo() { return codigo; }
    public void setCodigo(Long codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria;}
    public String getImagen() { return imagen;}
    public void setImagen(String imagen) { this.imagen = imagen; }
     
}