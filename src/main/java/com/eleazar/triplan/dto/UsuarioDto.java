package com.eleazar.triplan.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor  
public class UsuarioDto {

    private String nombre;
    private String email;
    private String password;
    private String avatar;
    private LocalDateTime fechaRegistro;
    
}
