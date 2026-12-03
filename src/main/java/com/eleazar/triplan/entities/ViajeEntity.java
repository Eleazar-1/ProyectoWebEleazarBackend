package com.eleazar.triplan.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.math.BigDecimal;

@Entity
@Table(name = "viaje")
@AllArgsConstructor
@NoArgsConstructor 
@Getter
@Setter
public class ViajeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "destino", nullable = false, length = 150)
    private String destino;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "presupuesto", nullable = false, precision = 10, scale = 2)
    private BigDecimal presupuesto;

    @ManyToOne
    @JoinColumn(name = "creador_id")
    private UsuarioEntity creador;

    @ManyToMany
    @JoinTable(
        name = "viaje_participante",
        joinColumns = @JoinColumn(name = "id_viaje"),
        inverseJoinColumns = @JoinColumn(name = "id_usuario"),
        uniqueConstraints = @UniqueConstraint(
            name = "uk_viaje_participante",
            columnNames = {"id_viaje", "id_usuario"}
        )
    )
    private Set<UsuarioEntity> participantes = new HashSet<>();
}