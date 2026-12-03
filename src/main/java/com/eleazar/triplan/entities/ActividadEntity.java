package com.eleazar.triplan.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
@Table(name = "actividad")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActividadEntity {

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

    /** Viajeros que participan en esta actividad y comparten su coste (vacío = todos). */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "actividad_participante", joinColumns = @JoinColumn(name = "id_actividad"))
    @Column(name = "email", length = 150)
    private List<String> participantes = new ArrayList<>();
}
