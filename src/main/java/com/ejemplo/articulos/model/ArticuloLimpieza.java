package com.ejemplo.articulos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "articulos_limpieza")
public class ArticuloLimpieza extends Articulo {

    @Positive(message = "El volumen en litros debe ser mayor a 0")
    @Column(name = "volumen_litros", nullable = false)
    private double volumenLitros;

    public ArticuloLimpieza() {}

    @Override
    public String getTipoArticulo() { return "Limpieza"; }

    @Override
    public String getDetalleEspecifico() {
        return "Volumen en litros: " + volumenLitros;
    }

    public double getVolumenLitros() { return volumenLitros; }
    public void setVolumenLitros(double volumenLitros) { this.volumenLitros = volumenLitros; }
}
