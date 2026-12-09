package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eleazar.triplan.dto.PermisoDto;
import com.eleazar.triplan.entities.PermisoEntity;
import com.eleazar.triplan.exception.ForbiddenException;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.PermisoRepository;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PermisoService {

    public static final String ORGANIZADOR = "ORGANIZADOR";
    public static final String EDITOR = "EDITOR";
    public static final String VOTANTE = "VOTANTE";
    public static final String NINGUNO = "NINGUNO";

    private final PermisoRepository permisoRepository;
    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;

    public PermisoService(PermisoRepository permisoRepository, ViajeRepository viajeRepository,
            UsuarioRepository usuarioRepository) {
        this.permisoRepository = permisoRepository;
        this.viajeRepository = viajeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Rol del usuario indicado en el viaje. */
    @Transactional(readOnly = true)
    public String getRol(String nombreViaje, String creadorEmail, String usuarioEmail) {
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        if (usuarioEmail != null && usuarioEmail.equals(creadorEmail)) {
            return ORGANIZADOR;
        }
        UsuarioEntity usuario = usuarioEmail == null ? null
                : usuarioRepository.findByEmail(usuarioEmail).orElse(null);
        if (usuario == null || !esParticipante(viaje, usuario)) {
            return NINGUNO;
        }
        return permisoRepository.findByViajeIdAndUsuarioId(viaje.getId(), usuario.getId())
                .map(PermisoEntity::getRol).orElse(VOTANTE);
    }

    /** Lista de participantes con su rol (para la gestión del organizador). */
    @Transactional(readOnly = true)
    public List<PermisoDto> listar(String nombreViaje, String creadorEmail) {
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        List<PermisoDto> resultado = new ArrayList<>();
        if (viaje.getParticipantes() != null) {
            for (UsuarioEntity p : viaje.getParticipantes()) {
                String rol = permisoRepository.findByViajeIdAndUsuarioId(viaje.getId(), p.getId())
                        .map(PermisoEntity::getRol).orElse(VOTANTE);
                resultado.add(new PermisoDto(p.getEmail(), p.getNombre(), rol));
            }
        }
        return resultado;
    }

    /** El organizador fija el rol (EDITOR o VOTANTE) de un participante. */
    @Transactional
    public void setRol(String nombreViaje, String creadorEmail, String usuarioEmail, String rol) {
        log.info("Asignando rol {} a {} en el viaje '{}'", rol, usuarioEmail, nombreViaje);
        if (!EDITOR.equals(rol) && !VOTANTE.equals(rol)) {
            throw new IllegalArgumentException("Rol no válido. Usa EDITOR o VOTANTE.");
        }
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        UsuarioEntity usuario = usuarioRepository.findByEmail(usuarioEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        if (!esParticipante(viaje, usuario)) {
            throw new IllegalArgumentException("El usuario no es participante de este viaje.");
        }
        PermisoEntity permiso = permisoRepository.findByViajeIdAndUsuarioId(viaje.getId(), usuario.getId())
                .orElseGet(() -> new PermisoEntity(null, viaje, usuario, VOTANTE));
        permiso.setRol(rol);
        permisoRepository.save(permiso);
    }

    /** Exige que el usuario sea ORGANIZADOR o EDITOR del viaje; si no, 403. */
    public void exigirEditor(String nombreViaje, String creadorEmail, String actorEmail) {
        String rol = getRol(nombreViaje, creadorEmail, actorEmail);
        if (!ORGANIZADOR.equals(rol) && !EDITOR.equals(rol)) {
            throw new ForbiddenException("No tienes permiso para modificar este viaje.");
        }
    }

    /** Exige que el usuario sea el ORGANIZADOR del viaje; si no, 403. */
    public void exigirOrganizador(String nombreViaje, String creadorEmail, String actorEmail) {
        if (!ORGANIZADOR.equals(getRol(nombreViaje, creadorEmail, actorEmail))) {
            throw new ForbiddenException("Solo el organizador puede hacer esto.");
        }
    }

    /** Exige que el usuario sea un viajero (organizador, editor o votante); si no, 403. */
    public void exigirViajero(String nombreViaje, String creadorEmail, String actorEmail) {
        if (NINGUNO.equals(getRol(nombreViaje, creadorEmail, actorEmail))) {
            throw new ForbiddenException("Solo los viajeros del viaje pueden hacer esto.");
        }
    }

    private boolean esParticipante(ViajeEntity viaje, UsuarioEntity usuario) {
        return viaje.getParticipantes() != null
                && viaje.getParticipantes().stream().anyMatch(p -> p.getId().equals(usuario.getId()));
    }

    private ViajeEntity buscarViaje(String nombreViaje, String creadorEmail) {
        UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        return viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
    }
}
