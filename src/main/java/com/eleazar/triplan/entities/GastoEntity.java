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
@Table(name = "gasto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GastoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_viaje")
    private ViajeEntity viaje;

    @Column(name = "concepto", nullable = false, length = 150)
    private String concepto;

    @Column(name = "cantidad", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "categoria", length = 50)
    private String categoria;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "pagado_por", length = 150)
    private String pagadoPor;

    /** Viajeros que comparten este gasto (vacío = todos). */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "gasto_participante", joinColumns = @JoinColumn(name = "id_gasto"))
    @Column(name = "email", length = 150)
    private List<String> participantes = new ArrayList<>();
}
