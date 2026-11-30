package com.eleazar.triplan.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Invitación pendiente de un usuario a un viaje.
 * Solo existen filas para invitaciones pendientes: al aceptar o denegar se borra.
 */
@Entity
@Table(name = "invitacion", uniqueConstraints = @UniqueConstraint(name = "uk_invitacion", columnNames = { "id_viaje", "id_usuario" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvitacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_viaje")
    private ViajeEntity viaje;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private UsuarioEntity usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;
}
