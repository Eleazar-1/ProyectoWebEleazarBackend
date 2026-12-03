package com.eleazar.triplan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Invitación pendiente tal como la ve el usuario invitado:
 * el id de la invitación (para aceptar/denegar) y los datos del viaje (incluido el organizador).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvitacionDto {
    private Long id;
    private Viaje viaje;
}
