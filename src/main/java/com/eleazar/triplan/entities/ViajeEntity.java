package com.eleazar.triplan.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "viaje")
@AllArgsConstructor
@Getter
@Setter
public class ViajeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "destino")
    private String destino;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "presupuesto")
    private double presupuesto;

    @ManyToOne
    @JoinColumn(name = "creador_id")
    private UsuarioEntity creador;

}