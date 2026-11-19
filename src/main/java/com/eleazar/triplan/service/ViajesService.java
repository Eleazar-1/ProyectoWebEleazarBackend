package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.UsuarioConverter;
import com.eleazar.triplan.utils.converter.ViajeConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ViajesService {

    @Autowired
    ViajeRepository viajeRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    public Viaje getByUserAndName(String userEmail, String name) {
        Long usuarioId = getUsuarioId(userEmail);

        // 3- llamar al repository findByCreadorIdAndNombre
        ViajeEntity viaje = viajeRepository.findByCreadorIdAndNombre(usuarioId, name)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        // 4- retornar ese viaje
        return ViajeConverter.toDto(viaje);
    }

    public List<Viaje> getViajesByCreador(String userEmail) {
        Long usuarioId = this.getUsuarioId(userEmail);

        List<ViajeEntity> entities = viajeRepository.findByCreadorId(usuarioId);
        return ViajeConverter.toDtoList(entities);
    }

    public void crearViaje(Viaje viaje) {
        log.info("Alta de viaje");

        if (viaje.getCreador() != null && viaje.getCreador().getEmail() != null) {
            UsuarioEntity creador = usuarioRepository.findByEmail(viaje.getCreador().getEmail())
                    .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

            // Comprobar si ya existe un viaje con el mismo nombre para este usuario
            viajeRepository.findByCreadorIdAndNombre(creador.getId(), viaje.getNombre())
                    .ifPresent(v -> {
                        throw new IllegalArgumentException("Ya existe un viaje con el mismo nombre para este usuario.");
                    });

            ViajeEntity entity = ViajeConverter.toEntity(viaje);
            entity.setCreador(creador);
            viajeRepository.save(entity);
        } else {
            throw new IllegalArgumentException("El viaje debe tener un creador válido.");
        }
    }

    // Método crear Viaje por Creador
    public void crearViajePorCreador(String userEmail, Viaje viaje) {
        log.info("Alta de viaje por creador: {}", userEmail);
        UsuarioEntity creador = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        ViajeEntity entity = ViajeConverter.toEntity(viaje);
        entity.setCreador(creador);
        viajeRepository.save(entity);
    }

    // Obtener todos los viajes
    public List<Viaje> getAllViajes() {
        List<ViajeEntity> entities = viajeRepository.findAll();
        return ViajeConverter.toDtoList(entities);
    }

    // Actualizar un viaje existente
    public Viaje updateViaje(String nombreViaje, Viaje viaje) {
        ViajeEntity existingEntity = viajeRepository.findByNombre(nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        ViajeEntity entity = ViajeConverter.toEntity(viaje);
        entity.setId(existingEntity.getId());

        if (viaje.getCreador() != null && viaje.getCreador().getEmail() != null) {
            UsuarioEntity creador = usuarioRepository.findByEmail(viaje.getCreador().getEmail())
                    .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
            entity.setCreador(creador);
        } else {
            entity.setCreador(existingEntity.getCreador());
        }

        return ViajeConverter.toDto(viajeRepository.save(entity));
    }

    // Eliminar un viaje existente
    public void deleteViaje(String nombreViaje) {
        Optional<ViajeEntity> viaje = viajeRepository.findByNombre(nombreViaje);

        if (viaje.isPresent()) {
            viajeRepository.delete(viaje.get());
        } else {
            throw new NoSuchElementException("Viaje no encontrado");
        }
    }

    public List<UsuarioDto> getListaParticipantes(String nombreViaje, String email) {
        Long usuarioId = getUsuarioId(email);
        ViajeEntity viaje = viajeRepository.findByCreadorIdAndNombre(usuarioId, nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
        List<UsuarioDto> participantes = UsuarioConverter.toDtoList( new ArrayList<>(viaje.getParticipantes()));

        return participantes;
    }

    private Long getUsuarioId(String email) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        Long usuarioId = usuario.getId();
        return usuarioId;
    }
}