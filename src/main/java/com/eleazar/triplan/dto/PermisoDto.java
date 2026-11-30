package com.eleazar.triplan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Rol de un participante en un viaje. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PermisoDto {
    private String email;
    private String nombre;
    /** ORGANIZADOR | EDITOR | VOTANTE */
    private String rol;
}
