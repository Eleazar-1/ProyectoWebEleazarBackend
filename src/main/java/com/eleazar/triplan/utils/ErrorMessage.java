package com.eleazar.triplan.utils;

public abstract class ErrorMessage {
    public static final String USER0001 = "No existe un usario registrado con el email indicado.";
    public static final String USER0002 = "El usuario indicado no participa en el viaje indicado.";
    // Mensaje genérico: no revela si el usuario existe o si falla la contraseña
    public static final String AUTH0001 = "Credenciales incorrectas.";
}
