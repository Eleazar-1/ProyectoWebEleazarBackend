package com.eleazar.triplan.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data 
@NoArgsConstructor
@AllArgsConstructor  
public class UsuarioDto {

    private String nombre;
    @NotBlank(message = "El email no puede estar vacío")
    private String email;
    // Se puede recibir (alta/actualización) pero nunca se devuelve en las respuestas
    // ni aparece en los logs
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    @NotBlank(message = "La contraseña no puede estar vacía")
    private String password;
    private String avatar;
    private LocalDateTime fechaRegistro;
    // Código de verificación de email (solo en el alta; no se devuelve).
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    private String codigo;

}
