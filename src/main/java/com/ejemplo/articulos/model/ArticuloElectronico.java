package com.ejemplo.articulos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "articulos_electronicos")
public class ArticuloElectronico extends Articulo {

    @PositiveOrZero(message = "La garantía no puede ser negativa")
    @Column(name = "garantia_meses", nullable = false)
    private int garantiaMeses;

    public ArticuloElectronico() {}

    @Override
    public String getTipoArticulo() { return "Electrónico"; }

    @Override
    public String getDetalleEspecifico() {
        return "Garantía: " + garantiaMeses + " meses";
    }

    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int garantiaMeses) { this.garantiaMeses = garantiaMeses; }
}