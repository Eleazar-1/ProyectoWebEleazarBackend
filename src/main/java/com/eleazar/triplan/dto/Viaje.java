package com.eleazar.triplan.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class Viaje {
    private String nombre;
    private String destino;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private double presupuesto;
    private Usuario creador;
    
    public Viaje(String nombre, String destino, LocalDateTime fechaInicio, LocalDateTime fechaFin, double presupuesto,
            Usuario creador) {
        super();
        this.nombre = nombre;
        this.destino = destino;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.presupuesto = presupuesto;
        this.creador = creador;
    }
    
}
