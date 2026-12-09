package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eleazar.triplan.dto.Votacion;
import com.eleazar.triplan.entities.ActividadEntity;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.entities.VotacionEntity;
import com.eleazar.triplan.entities.VotoEntity;
import com.eleazar.triplan.repository.ActividadRepository;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.repository.VotacionRepository;
import com.eleazar.triplan.repository.VotoRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.VotacionConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VotacionService {

    private final VotacionRepository votacionRepository;
    private final VotoRepository votoRepository;
    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final ActividadRepository actividadRepository;

    public VotacionService(VotacionRepository votacionRepository, VotoRepository votoRepository,
            ViajeRepository viajeRepository, UsuarioRepository usuarioRepository,
            ActividadRepository actividadRepository) {
        this.votacionRepository = votacionRepository;
        this.votoRepository = votoRepository;
        this.viajeRepository = viajeRepository;
        this.usuarioRepository = usuarioRepository;
        this.actividadRepository = actividadRepository;
    }

    @Transactional(readOnly = true)
    public List<Votacion> listar(String nombreViaje, String creadorEmail, String votanteEmail) {
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        Long votanteId = usuarioRepository.findByEmail(votanteEmail == null ? "" : votanteEmail)
                .map(UsuarioEntity::getId).orElse(null);

        List<Votacion> resultado = new ArrayList<>();
        for (VotacionEntity entity : votacionRepository.findByViajeIdOrderByFechaAsc(viaje.getId())) {
            Votacion dto = VotacionConverter.toDto(entity);
            dto.setVotosAFavor(votoRepository.countByVotacionIdAndFavor(entity.getId(), true));
            dto.setVotosEnContra(votoRepository.countByVotacionIdAndFavor(entity.getId(), false));
            if (votanteId != null) {
                dto.setMiVoto(votoRepository.findByVotacionIdAndUsuarioId(entity.getId(), votanteId)
                        .map(VotoEntity::isFavor).orElse(null));
            }
            resultado.add(dto);
        }
        return resultado;
    }

    public void crear(String nombreViaje, String creadorEmail, Votacion dto) {
        log.info("Nueva votación en el viaje '{}'", nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        VotacionEntity entity = VotacionConverter.toEntity(dto);
        entity.setViaje(viaje);
        votacionRepository.save(entity);
    }

    /** Un viajero (organizador o participante) vota a favor o en contra. */
    @Transactional
    public void votar(String nombreViaje, String creadorEmail, Long votacionId, String votanteEmail, boolean aFavor) {
        log.info("Voto {} en la votación {} (viaje '{}') de {}",
                aFavor ? "a favor" : "en contra", votacionId, nombreViaje, votanteEmail);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        VotacionEntity votacion = buscarVotacionDeViaje(votacionId, viaje);

        UsuarioEntity votante = usuarioRepository.findByEmail(votanteEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        if (!esViajero(viaje, votante)) {
            throw new IllegalArgumentException("Solo los viajeros del viaje pueden votar.");
        }

        Optional<VotoEntity> existente = votoRepository.findByVotacionIdAndUsuarioId(votacionId, votante.getId());
        if (existente.isPresent()) {
            existente.get().setFavor(aFavor);
            votoRepository.save(existente.get());
        } else {
            votoRepository.save(new VotoEntity(null, votacion, votante, aFavor));
        }
    }

    /** El organizador convierte una votación ganadora en una actividad del itinerario. */
    @Transactional
    public void convertirEnActividad(String nombreViaje, String creadorEmail, Long votacionId) {
        log.info("Convirtiendo la votación {} en actividad (viaje '{}')", votacionId, nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        VotacionEntity votacion = buscarVotacionDeViaje(votacionId, viaje);

        ActividadEntity actividad = VotacionConverter.toActividad(votacion);
        actividad.setViaje(viaje);
        actividadRepository.save(actividad);

        votacionRepository.delete(votacion);
    }

    public void eliminar(String nombreViaje, String creadorEmail, Long votacionId) {
        log.info("Eliminando la votación {} del viaje '{}'", votacionId, nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        votacionRepository.delete(buscarVotacionDeViaje(votacionId, viaje));
    }

    private boolean esViajero(ViajeEntity viaje, UsuarioEntity usuario) {
        if (viaje.getCreador() != null && viaje.getCreador().getId().equals(usuario.getId())) {
            return true;
        }
        return viaje.getParticipantes() != null
                && viaje.getParticipantes().stream().anyMatch(p -> p.getId().equals(usuario.getId()));
    }

    private VotacionEntity buscarVotacionDeViaje(Long votacionId, ViajeEntity viaje) {
        VotacionEntity votacion = votacionRepository.findById(votacionId)
                .orElseThrow(() -> new NoSuchElementException("Votación no encontrada"));
        if (!votacion.getViaje().getId().equals(viaje.getId())) {
            throw new IllegalArgumentException("La votación no pertenece a este viaje.");
        }
        return votacion;
    }

    private ViajeEntity buscarViaje(String nombreViaje, String creadorEmail) {
        UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        return viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
    }
}
