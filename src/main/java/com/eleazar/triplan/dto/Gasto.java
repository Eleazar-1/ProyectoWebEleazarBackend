package com.eleazar.triplan.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Gasto {

    private Long id;

    @NotBlank(message = "El concepto no puede estar vacío")
    private String concepto;

    @Positive(message = "La cantidad debe ser mayor que cero")
    private double cantidad;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    private String categoria;

    private String pagadoPor;

    /** Viajeros que comparten el gasto (vacío = todos). */
    private List<String> participantes;
}
