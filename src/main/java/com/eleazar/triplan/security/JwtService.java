package com.eleazar.triplan.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * Genera y valida los JSON Web Tokens de autenticación.
 *
 * El token lleva en el "subject" el email del usuario y una fecha de caducidad.
 * Se firma con una clave secreta (HS256) que vive solo en el servidor.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${triplan.jwt.secret}") String secretBase64,
            @Value("${triplan.jwt.expiration-ms:86400000}") long expiracionMs) {
        // La clave debe tener al menos 256 bits (32 bytes) para HS256.
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.expiracionMs = expiracionMs;
    }

    /** Crea un token firmado para el email indicado. */
    public String generarToken(String email) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(email)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Comprueba la firma y la caducidad del token.
     * Devuelve el email (subject) si es válido, o null si no lo es.
     */
    public String validarYObtenerEmail(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            // Token inválido, manipulado o caducado.
            return null;
        }
    }
}
