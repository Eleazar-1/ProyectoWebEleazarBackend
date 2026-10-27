package com.eleazar.triplan.dto;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

public class Actividad {
    private String titulo;
    private String discripcion;
    private LocalDate fecha;
    private LocalDateTime hora; 
    private String ubicacion;
    private String categoria;
    
    public Actividad(String titulo, String discripcion, LocalDate fecha, LocalDateTime hora, String ubicacion,
            String categoria) {
        this.titulo = titulo;
        this.discripcion = discripcion;
        this.fecha = fecha;
        this.hora = hora;
        this.ubicacion = ubicacion;
        this.categoria = categoria;
    }
}
