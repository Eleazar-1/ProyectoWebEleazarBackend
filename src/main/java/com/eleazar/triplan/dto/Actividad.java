package com.eleazar.triplan.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Actividad {

    private Long id;

    @NotBlank(message = "El título no puede estar vacío")
    private String titulo;

    private String descripcion;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    /** Hora en formato "HH:mm" (opcional). */
    private String hora;

    private String ubicacion;

    private String categoria;

    /** Coste total de la actividad para el grupo (0 si es gratuita). */
    private double coste;

    /** Nombre de quién creó la actividad. */
    private String creadoPor;

    /** Viajeros que participan y comparten el coste (vacío = todos). */
    private List<String> participantes;
}
