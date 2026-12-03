package com.eleazar.triplan.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Votación: una propuesta de actividad (mismos campos que una actividad) que los
 * viajeros votan a favor o en contra. Si gana, el organizador la convierte en actividad.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Votacion {

    private Long id;

    @NotBlank(message = "El título no puede estar vacío")
    private String titulo;

    private String descripcion;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    private String hora;

    private String ubicacion;

    private String categoria;

    /** Coste de la actividad propuesta (se informa para votar con criterio). */
    private double coste;

    private String creadoPor;

    // Solo lectura: se rellenan al listar.
    private Integer votosAFavor;
    private Integer votosEnContra;
    /** Voto del usuario que consulta: null = no ha votado; true/false = a favor/en contra. */
    private Boolean miVoto;
}
