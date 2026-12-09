package com.eleazar.triplan.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eleazar.triplan.dto.InvitacionDto;
import com.eleazar.triplan.entities.InvitacionEntity;
import com.eleazar.triplan.entities.PermisoEntity;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.InvitacionRepository;
import com.eleazar.triplan.repository.PermisoRepository;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.ViajeConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class InvitacionService {

    private final InvitacionRepository invitacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ViajeRepository viajeRepository;
    private final PermisoRepository permisoRepository;

    public InvitacionService(InvitacionRepository invitacionRepository, UsuarioRepository usuarioRepository,
            ViajeRepository viajeRepository, PermisoRepository permisoRepository) {
        this.invitacionRepository = invitacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.viajeRepository = viajeRepository;
        this.permisoRepository = permisoRepository;
    }

    /**
     * El organizador invita a una lista de correos a su viaje.
     * Se ignoran: él mismo, quien ya participa y quien ya tiene invitación pendiente.
     */
    @Transactional
    public void invitar(String nombreViaje, String creadorEmail, List<String> emails) {
        log.info("Invitando {} correo(s) al viaje '{}'", emails == null ? 0 : emails.size(), nombreViaje);
        UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        ViajeEntity viaje = viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        for (String email : emails) {
            if (email.equals(creadorEmail)) {
                continue;
            }
            UsuarioEntity invitado = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

            boolean yaParticipa = viaje.getParticipantes().stream()
                    .anyMatch(u -> u.getId().equals(invitado.getId()));
            if (yaParticipa) {
                continue;
            }
            if (invitacionRepository.findByViajeIdAndUsuarioId(viaje.getId(), invitado.getId()).isPresent()) {
                continue;
            }

            invitacionRepository.save(new InvitacionEntity(null, viaje, invitado, LocalDateTime.now()));
        }
    }

    /** Invitaciones pendientes de un usuario. */
    @Transactional(readOnly = true)
    public List<InvitacionDto> getInvitacionesDeUsuario(String email) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        return invitacionRepository.findByUsuarioId(usuario.getId()).stream()
                .map(inv -> new InvitacionDto(inv.getId(), ViajeConverter.toDto(inv.getViaje())))
                .toList();
    }

    /** El usuario acepta: pasa a ser participante del viaje y se borra la invitación. */
    @Transactional
    public void aceptar(String email, Long invitacionId) {
        log.info("Usuario {} acepta la invitación {}", email, invitacionId);
        InvitacionEntity invitacion = buscarInvitacionDeUsuario(email, invitacionId);

        ViajeEntity viaje = invitacion.getViaje();
        UsuarioEntity usuario = invitacion.getUsuario();
        viaje.getParticipantes().add(usuario);
        viajeRepository.save(viaje);

        // Permiso por defecto al unirse: VOTANTE.
        if (permisoRepository.findByViajeIdAndUsuarioId(viaje.getId(), usuario.getId()).isEmpty()) {
            permisoRepository.save(new PermisoEntity(null, viaje, usuario, "VOTANTE"));
        }

        invitacionRepository.delete(invitacion);
    }

    /** El usuario deniega: se borra la invitación. */
    @Transactional
    public void rechazar(String email, Long invitacionId) {
        log.info("Usuario {} rechaza la invitación {}", email, invitacionId);
        invitacionRepository.delete(buscarInvitacionDeUsuario(email, invitacionId));
    }

    /** Busca la invitación y comprueba que pertenece al usuario que actúa. */
    private InvitacionEntity buscarInvitacionDeUsuario(String email, Long invitacionId) {
        InvitacionEntity invitacion = invitacionRepository.findById(invitacionId)
                .orElseThrow(() -> new NoSuchElementException("Invitación no encontrada"));

        if (!invitacion.getUsuario().getEmail().equals(email)) {
            throw new IllegalArgumentException("Esta invitación no pertenece al usuario indicado.");
        }
        return invitacion;
    }
}
