package com.eleazar.triplan.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data 
public class Usuario {
    private String nombre;
    private String email;
    private String password;
    private String avatar;
    private LocalDateTime fechaRegistro;
    
    public Usuario(String nombre, String email, String password, String avatar, LocalDateTime fechaRegistro) {
        super();
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.avatar = avatar;
        this.fechaRegistro = fechaRegistro;
    }

    
}
