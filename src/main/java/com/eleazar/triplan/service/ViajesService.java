package com.eleazar.triplan.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;

    public ViajesService(ViajeRepository viajeRepository, UsuarioRepository usuarioRepository) {
        this.viajeRepository = viajeRepository;
        this.usuarioRepository = usuarioRepository;
    }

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

    // Actualizar un viaje existente (acotado por creador; conserva creador y participantes)
    @Transactional
    public Viaje updateViaje(String nombreViaje, Viaje viaje) {
        log.info("Actualizando viaje '{}'", nombreViaje);
        UsuarioDto creadorDto = viaje != null ? viaje.getCreador() : null;
        ViajeEntity existingEntity = buscarViaje(nombreViaje,
                creadorDto != null ? creadorDto.getEmail() : null);

        // Modificamos la entidad gestionada: así no se tocan creador ni participantes.
        existingEntity.setNombre(viaje.getNombre());
        existingEntity.setDestino(viaje.getDestino());
        existingEntity.setFechaInicio(viaje.getFechaInicio());
        existingEntity.setFechaFin(viaje.getFechaFin());
        existingEntity.setPresupuesto(BigDecimal.valueOf(viaje.getPresupuesto()));

        return ViajeConverter.toDto(viajeRepository.save(existingEntity));
    }

    // Eliminar un viaje existente (acotado por creador)
    public void deleteViaje(String nombreViaje, String creadorEmail) {
        log.info("Eliminando viaje '{}' (creador {})", nombreViaje, creadorEmail);
        viajeRepository.delete(buscarViaje(nombreViaje, creadorEmail));
    }

    /** Busca un viaje por nombre, acotando por creador si se indica su email. */
    private ViajeEntity buscarViaje(String nombreViaje, String creadorEmail) {
        if (creadorEmail != null && !creadorEmail.isBlank()) {
            UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                    .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
            return viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                    .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
        }
        return viajeRepository.findByNombre(nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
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

    // Añadir un usuario participante a un viaje existente (buscado por su ID o nombre)
    public void addUsuarioToViaje(String viajeId, String creadorEmail, List<String> participantes) {
        log.info("Añadiendo usuario con email: {} al viaje con ID: {}", creadorEmail, viajeId);

        // 2. Buscar el usuario que se quiere añadir
        UsuarioEntity creadorViaje = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        // 1. Buscar el viaje
        ViajeEntity viajeEntity = viajeRepository.findByCreadorIdAndNombre(creadorViaje.getId(), viajeId)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        // 4. Inicializar la lista si es nula y añadir el usuario
        if (viajeEntity.getParticipantes() == null) {
            viajeEntity.setParticipantes(new HashSet<>());
        }
        for( String participante : participantes){
            if(participante.equals(creadorViaje.getEmail())){
                continue;
            }
            UsuarioEntity usuarioParticipante = usuarioRepository.findByEmail(participante)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
            viajeEntity.getParticipantes().add(usuarioParticipante);
        }

        // 5. Guardar los cambios en el repositorio
        viajeRepository.save(viajeEntity);
    }

    // Eliminar un usuario participante de un viaje existente
    public void removeUsuarioFromViaje(String viajeId, String creadorEmail, String userMailToRemove) {
        log.info("Eliminando usuario con email: {} del viaje con ID/nombre: {}", userMailToRemove, viajeId);

        // 2. Buscar el viaje asociado al creador
        ViajeEntity viajeEntity = viajeRepository.findByCreadorIdAndNombre(this.getUsuarioId(creadorEmail), viajeId)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));

        // 3. Buscar el usuario participante que se desea eliminar
        UsuarioEntity usuarioParticipante = usuarioRepository.findByEmail(userMailToRemove)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        // 4. Si la lista de participantes existe, se remueve el usuario y se guardan los cambios
        if (viajeEntity.getParticipantes() != null) {
            if(!viajeEntity.getParticipantes().stream().anyMatch(u -> u.equals(usuarioParticipante))) {
                throw new NoSuchElementException(ErrorMessage.USER0002);
            }
            viajeEntity.getParticipantes().remove(usuarioParticipante);
            viajeRepository.save(viajeEntity);
        }
    }
}