package com.eleazar.triplan.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "votacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VotacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_viaje")
    private ViajeEntity viaje;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", length = 10)
    private String hora;

    @Column(name = "ubicacion", length = 150)
    private String ubicacion;

    @Column(name = "categoria", length = 50)
    private String categoria;

    @Column(name = "coste", nullable = false, precision = 10, scale = 2)
    private BigDecimal coste;

    @Column(name = "creado_por", length = 150)
    private String creadoPor;
}
