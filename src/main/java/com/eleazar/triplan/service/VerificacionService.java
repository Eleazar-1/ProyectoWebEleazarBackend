package com.eleazar.triplan.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.entities.VerificacionEntity;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.VerificacionRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VerificacionService {

    private static final int MINUTOS_VALIDEZ = 15;
    private final SecureRandom random = new SecureRandom();

    private final VerificacionRepository verificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final JavaMailSender mailSender;

    @Value("${triplan.mail.from}")
    private String remitente;

    // Si no hay usuario SMTP configurado, estamos en modo desarrollo:
    // no se intenta enviar el correo (solo se deja el código en los logs).
    @Value("${spring.mail.username:}")
    private String mailUsername;

    public VerificacionService(VerificacionRepository verificacionRepository, UsuarioRepository usuarioRepository,
            JavaMailSender mailSender) {
        this.verificacionRepository = verificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.mailSender = mailSender;
    }

    /** Genera un código, lo guarda y lo envía por email. */
    public void enviarCodigo(String email) {
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Ya existe una cuenta con este correo.");
        }

        String codigo = String.format("%06d", random.nextInt(1_000_000));

        VerificacionEntity verificacion = verificacionRepository.findByEmail(email)
                .orElseGet(() -> new VerificacionEntity(null, email, codigo, null));
        verificacion.setCodigo(codigo);
        verificacion.setExpira(LocalDateTime.now().plusMinutes(MINUTOS_VALIDEZ));
        verificacionRepository.save(verificacion);

        // Útil en desarrollo: deja ver el código en los logs.
        log.info("Código de verificación para {}: {}", email, codigo);

        // Sin SMTP configurado (modo desarrollo): no se envía el correo,
        // basta con el código que queda en los logs de arriba.
        if (mailUsername == null || mailUsername.isBlank()) {
            log.warn("SMTP no configurado (spring.mail.username vacío): no se envía el email, "
                    + "usa el código de los logs para verificar la cuenta.");
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("Tu código de verificación de Triplan");
        mensaje.setText("¡Bienvenido a Triplan!\n\nTu código de verificación es: " + codigo
                + "\n\nCaduca en " + MINUTOS_VALIDEZ + " minutos. Si no has solicitado este código, ignora este correo.");
        mailSender.send(mensaje);
    }

    /** Comprueba que el código es correcto y no ha caducado. */
    public void verificar(String email, String codigo) {
        VerificacionEntity verificacion = verificacionRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Solicita primero un código de verificación."));

        if (verificacion.getExpira().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El código ha caducado. Solicita uno nuevo.");
        }
        if (codigo == null || !codigo.equals(verificacion.getCodigo())) {
            throw new IllegalArgumentException("Código de verificación incorrecto.");
        }
    }

    /** Borra el código tras un registro correcto. */
    public void consumir(String email) {
        verificacionRepository.findByEmail(email).ifPresent(verificacionRepository::delete);
    }
}
