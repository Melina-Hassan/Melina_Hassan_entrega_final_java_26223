package com.ejemplo.articulos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "articulos_textiles")
public class ArticuloTextil extends Articulo {

    @NotNull(message = "El talle es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Talle talle;

    @NotNull(message = "El material es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Material material;

    public ArticuloTextil() {}

    @Override
    public String getTipoArticulo() { return "Textil"; }

    @Override
    public String getDetalleEspecifico() {
        return "Talle: " + talle.getDescripcion() + ", Material: " + material.getNombre();
    }

    public Talle getTalle() { return talle; }
    public void setTalle(Talle talle) { this.talle = talle; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
}
