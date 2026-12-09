package com.eleazar.triplan.exception;

import java.sql.SQLException;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handlerNoSuchElement(NoSuchElementException ex) {
        log.warn("404 No encontrado: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handlerValidations(MethodArgumentNotValidException ex) {

        StringBuilder errores = new StringBuilder("Error de validacion: ");
        for (FieldError error : ex.getFieldErrors()) {
            errores.append("'" + error.getDefaultMessage() + "'; ");
        }
        log.warn("400 {}", errores);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, errores.toString());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handlerUnauthorized(UnauthorizedException ex) {
        log.warn("401 No autorizado: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handlerForbidden(ForbiddenException ex) {
        log.warn("403 Prohibido: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handlerIllegalArgument(IllegalArgumentException ex) {
        log.warn("400 Petición inválida: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Violaciones de integridad en la BD. Hibernate/Spring envuelven la
     * excepción del driver (una SQLException) dentro de DataIntegrityViolationException.
     * El SQLState 23505 corresponde a una violación de clave única (unique_violation),
     * p. ej. intentar crear un usuario con un email ya registrado.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handlerDataIntegrity(DataIntegrityViolationException ex) {
        Throwable causa = ex.getMostSpecificCause();
        log.warn("409 Conflicto de integridad: {}", causa.getMessage());
        if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                    "Ya existe un usuario con este email.");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, causa.getMessage());
    }

    /** Cualquier error no previsto: se registra con su traza completa y se devuelve 500. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handlerGenerico(Exception ex) {
        log.error("500 Error no controlado", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor.");
    }
}
