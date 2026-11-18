package com.eleazar.triplan.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Viaje {
    @NotBlank(message = "El nombre del viaje no puede estar vacío")
    private String nombre;

    @NotBlank(message = "El destino no puede estar vacío")
    private String destino;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDateTime fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDateTime fechaFin;

    @Positive(message = "El presupuesto debe ser mayor que cero")
    private double presupuesto;
    
    private UsuarioDto creador;
}