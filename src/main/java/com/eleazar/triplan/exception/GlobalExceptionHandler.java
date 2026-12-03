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

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handlerNoSuchElement(NoSuchElementException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handlerValidations(MethodArgumentNotValidException ex) {

        StringBuilder errores = new StringBuilder("Error de validacion: ");
        for (FieldError error : ex.getFieldErrors()) {
            errores.append("'" + error.getDefaultMessage() + "'; ");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, errores.toString());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handlerUnauthorized(UnauthorizedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handlerForbidden(ForbiddenException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handlerIllegalArgument(IllegalArgumentException ex) {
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
        if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                    "Ya existe un usuario con este email.");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, causa.getMessage());
    }
}
