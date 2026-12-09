package com.eleazar.triplan.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eleazar.triplan.dto.Actividad;
import com.eleazar.triplan.entities.ActividadEntity;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.ActividadRepository;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.ActividadConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ActividadService {

    private final ActividadRepository actividadRepository;
    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;

    public ActividadService(ActividadRepository actividadRepository, ViajeRepository viajeRepository,
            UsuarioRepository usuarioRepository) {
        this.actividadRepository = actividadRepository;
        this.viajeRepository = viajeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Actividad> listar(String nombreViaje, String creadorEmail) {
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        return ActividadConverter.toDtoList(actividadRepository.findByViajeIdOrderByFechaAscHoraAsc(viaje.getId()));
    }

    public void crear(String nombreViaje, String creadorEmail, Actividad dto) {
        log.info("Nueva actividad en el viaje '{}' (creador {})", nombreViaje, creadorEmail);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        ActividadEntity entity = ActividadConverter.toEntity(dto);
        entity.setViaje(viaje);
        actividadRepository.save(entity);
    }

    /** Actualiza una actividad existente (conserva viaje y quién la creó). */
    @Transactional
    public void actualizar(String nombreViaje, String creadorEmail, Long actividadId, Actividad dto) {
        log.info("Actualizando actividad {} del viaje '{}'", actividadId, nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        ActividadEntity actividad = actividadRepository.findById(actividadId)
                .orElseThrow(() -> new NoSuchElementException("Actividad no encontrada"));
        if (!actividad.getViaje().getId().equals(viaje.getId())) {
            throw new IllegalArgumentException("La actividad no pertenece a este viaje.");
        }
        actividad.setTitulo(dto.getTitulo());
        actividad.setDescripcion(dto.getDescripcion());
        actividad.setFecha(dto.getFecha());
        actividad.setHora(dto.getHora());
        actividad.setUbicacion(dto.getUbicacion());
        actividad.setCategoria(dto.getCategoria());
        actividad.setCoste(BigDecimal.valueOf(dto.getCoste()));
        // Reemplazamos los participantes (colección gestionada: clear + addAll).
        actividad.getParticipantes().clear();
        if (dto.getParticipantes() != null) {
            actividad.getParticipantes().addAll(dto.getParticipantes());
        }
        // creadoPor NO se toca: sigue siendo quien la creó.
        actividadRepository.save(actividad);
    }

    public void eliminar(String nombreViaje, String creadorEmail, Long actividadId) {
        log.info("Eliminando actividad {} del viaje '{}'", actividadId, nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        ActividadEntity actividad = actividadRepository.findById(actividadId)
                .orElseThrow(() -> new NoSuchElementException("Actividad no encontrada"));
        if (!actividad.getViaje().getId().equals(viaje.getId())) {
            throw new IllegalArgumentException("La actividad no pertenece a este viaje.");
        }
        actividadRepository.delete(actividad);
    }

    private ViajeEntity buscarViaje(String nombreViaje, String creadorEmail) {
        UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        return viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
    }
}
