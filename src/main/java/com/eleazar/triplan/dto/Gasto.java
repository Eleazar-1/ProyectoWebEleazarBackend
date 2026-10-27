package com.eleazar.triplan.dto;

import java.time.LocalDate;

import lombok.Data;

public class Gasto {
    private String concepto;
    private double cantidad;
    private LocalDate fecha;
    private String categoria;
    
    public Gasto(String concepto, double cantidad, LocalDate fecha, String categoria) {
        this.concepto = concepto;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.categoria = categoria;
    }
}
