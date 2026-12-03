package com.eleazar.triplan.exception;

/** Se lanza cuando el usuario no tiene permiso suficiente para la acción. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String mensaje) {
        super(mensaje);
    }
}
