package com.eleazar.triplan.utils.converter;

import java.math.BigDecimal;

import com.eleazar.triplan.dto.Votacion;
import com.eleazar.triplan.entities.ActividadEntity;
import com.eleazar.triplan.entities.VotacionEntity;

public abstract class VotacionConverter {

    /** Convierte la entidad a DTO con los campos base (los votos los rellena el servicio). */
    public static Votacion toDto(VotacionEntity entity) {
        if (entity == null) {
            return null;
        }
        double coste = entity.getCoste() != null ? entity.getCoste().doubleValue() : 0.0;
        Votacion dto = new Votacion();
        dto.setId(entity.getId());
        dto.setTitulo(entity.getTitulo());
        dto.setDescripcion(entity.getDescripcion());
        dto.setFecha(entity.getFecha());
        dto.setHora(entity.getHora());
        dto.setUbicacion(entity.getUbicacion());
        dto.setCategoria(entity.getCategoria());
        dto.setCoste(coste);
        dto.setCreadoPor(entity.getCreadoPor());
        return dto;
    }

    public static VotacionEntity toEntity(Votacion dto) {
        if (dto == null) {
            return null;
        }
        VotacionEntity entity = new VotacionEntity();
        entity.setTitulo(dto.getTitulo());
        entity.setDescripcion(dto.getDescripcion());
        entity.setFecha(dto.getFecha());
        entity.setHora(dto.getHora());
        entity.setUbicacion(dto.getUbicacion());
        entity.setCategoria(dto.getCategoria());
        entity.setCoste(BigDecimal.valueOf(dto.getCoste()));
        entity.setCreadoPor(dto.getCreadoPor());
        return entity;
    }

    /** Crea una actividad a partir de una votación ganadora (misma info). */
    public static ActividadEntity toActividad(VotacionEntity votacion) {
        ActividadEntity actividad = new ActividadEntity();
        actividad.setTitulo(votacion.getTitulo());
        actividad.setDescripcion(votacion.getDescripcion());
        actividad.setFecha(votacion.getFecha());
        actividad.setHora(votacion.getHora());
        actividad.setUbicacion(votacion.getUbicacion());
        actividad.setCategoria(votacion.getCategoria());
        actividad.setCoste(votacion.getCoste());
        actividad.setCreadoPor(votacion.getCreadoPor());
        return actividad;
    }
}
