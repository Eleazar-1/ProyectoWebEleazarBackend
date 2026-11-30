package com.eleazar.triplan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Rol del usuario que consulta en un viaje. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolDto {
    /** ORGANIZADOR | EDITOR | VOTANTE | NINGUNO */
    private String rol;
}
