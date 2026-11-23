package com.eleazar.triplan.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;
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
        // 1- validar usuario
        UsuarioEntity usuario = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        // 2- recoger el id de usuario
        Long usuarioId = usuario.getId();

        // 3- llamar al repository findByCreadorIdAndNombre
        ViajeEntity viaje = viajeRepository.findByCreadorIdAndNombre(usuarioId, name)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        // 4- retornar ese viaje
        return ViajeConverter.toDto(viaje);
    }

    public List<Viaje> getViajesByUser(String userEmail) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        List<ViajeEntity> entities = viajeRepository.findByCreadorId(usuario.getId());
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

    // Añadir un usuario participante a un viaje existente (buscado por su ID o nombre)
    public void addUsuarioToViaje(Long viajeId, String userEmail) {
        log.info("Añadiendo usuario con email: {} al viaje con ID: {}", userEmail, viajeId);

        // 1. Buscar el viaje
        ViajeEntity viajeEntity = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        // 2. Buscar el usuario que se quiere añadir
        UsuarioEntity usuarioEntity = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        // 3. Verificar si el usuario ya forma parte del viaje (opcional pero recomendado)
        if (ViajeEntity.getParticipantes() != null && viajeEntity.getParticipantes().contains(usuarioEntity)) {
            throw new IllegalArgumentException("El usuario ya participa en este viaje.");
        }

        // 4. Inicializar la lista si es nula y añadir el usuario
        if (ViajeEntity.getParticipantes() == null) {
            viajeEntity.setParticipantes(new java.util.ArrayList<>());
        }
        
        ViajeEntity.getParticipantes().add(usuarioEntity);

        // 5. Guardar los cambios en el repositorio
        viajeRepository.save(viajeEntity);
    }
}