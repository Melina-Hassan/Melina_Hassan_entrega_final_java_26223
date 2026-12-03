package com.ejemplo.articulos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "articulos_alimenticios")
public class ArticuloAlimenticio extends Articulo {

    @NotNull(message = "La fecha de caducidad es obligatoria")
    @Column(name = "fecha_caducidad", nullable = false)
    private LocalDate fechaCaducidad;

    public ArticuloAlimenticio() {}

    @Override
    public String getTipoArticulo() { return "Alimenticio"; }

    @Override
    public String getDetalleEspecifico() {
        return "Fecha de vencimiento: " + fechaCaducidad.format(DateTimeFormatter.ofPattern("dd/MM/uuuu"));
    }

    public LocalDate getFechaCaducidad() { return fechaCaducidad; }
    public void setFechaCaducidad(LocalDate fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }
}