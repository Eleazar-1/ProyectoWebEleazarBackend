package com.eleazar.triplan.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eleazar.triplan.dto.Gasto;
import com.eleazar.triplan.entities.GastoEntity;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.entities.ViajeEntity;
import com.eleazar.triplan.repository.GastoRepository;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.repository.ViajeRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.GastoConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class GastoService {

    private final GastoRepository gastoRepository;
    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;

    public GastoService(GastoRepository gastoRepository, ViajeRepository viajeRepository,
            UsuarioRepository usuarioRepository) {
        this.gastoRepository = gastoRepository;
        this.viajeRepository = viajeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Gasto> listar(String nombreViaje, String creadorEmail) {
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        return GastoConverter.toDtoList(gastoRepository.findByViajeIdOrderByFechaDesc(viaje.getId()));
    }

    public void crear(String nombreViaje, String creadorEmail, Gasto dto) {
        log.info("Nuevo gasto en el viaje '{}' (creador {})", nombreViaje, creadorEmail);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        GastoEntity entity = GastoConverter.toEntity(dto);
        entity.setViaje(viaje);
        gastoRepository.save(entity);
    }

    public void eliminar(String nombreViaje, String creadorEmail, Long gastoId) {
        log.info("Eliminando gasto {} del viaje '{}'", gastoId, nombreViaje);
        ViajeEntity viaje = buscarViaje(nombreViaje, creadorEmail);
        GastoEntity gasto = gastoRepository.findById(gastoId)
                .orElseThrow(() -> new NoSuchElementException("Gasto no encontrado"));
        if (!gasto.getViaje().getId().equals(viaje.getId())) {
            throw new IllegalArgumentException("El gasto no pertenece a este viaje.");
        }
        gastoRepository.delete(gasto);
    }

    /** Localiza el viaje acotando por creador, para no mezclar gastos de otros usuarios. */
    private ViajeEntity buscarViaje(String nombreViaje, String creadorEmail) {
        UsuarioEntity creador = usuarioRepository.findByEmail(creadorEmail)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        return viajeRepository.findByCreadorIdAndNombre(creador.getId(), nombreViaje)
                .orElseThrow(() -> new NoSuchElementException("Viaje no encontrado"));
    }
}
