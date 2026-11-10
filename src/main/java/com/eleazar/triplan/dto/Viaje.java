package com.eleazar.triplan.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Viaje {
    private String nombre;
    private String destino;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private double presupuesto;
    private UsuarioDto creador;
    
}
