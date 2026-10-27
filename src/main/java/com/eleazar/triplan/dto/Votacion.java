package com.eleazar.triplan.dto;
import java.time.LocalDateTime;

import lombok.Data;

public class Votacion {
    private String pregunta;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private boolean estado;
    
    public Votacion(String pregunta, LocalDateTime fechaInicio, LocalDateTime fechaFin, boolean estado) {
        this.pregunta = pregunta;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }
}
