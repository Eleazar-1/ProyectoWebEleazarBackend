package com.eleazar.triplan.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table( name = "USUARIO")
@AllArgsConstructor
@NoArgsConstructor
@Getter 
@Setter 
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
 
    @Column(name = "email", nullable = false, length = 150, unique = true)
    private String email;
 
    @Column(name = "password", nullable = false, length = 255)
    private String contrasena;
 
    @Column(name = "avatar", length = 255)
    private String avatar;
 
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
    
}
