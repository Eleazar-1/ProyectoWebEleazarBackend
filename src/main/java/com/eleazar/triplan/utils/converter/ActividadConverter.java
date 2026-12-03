package com.eleazar.triplan.utils.converter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.eleazar.triplan.dto.Actividad;
import com.eleazar.triplan.entities.ActividadEntity;

public abstract class ActividadConverter {

    public static Actividad toDto(ActividadEntity entity) {
        if (entity == null) {
            return null;
        }
        double coste = entity.getCoste() != null ? entity.getCoste().doubleValue() : 0.0;
        return new Actividad(
                entity.getId(),
                entity.getTitulo(),
                entity.getDescripcion(),
                entity.getFecha(),
                entity.getHora(),
                entity.getUbicacion(),
                entity.getCategoria(),
                coste,
                entity.getCreadoPor(),
                entity.getParticipantes() != null ? new ArrayList<>(entity.getParticipantes()) : new ArrayList<>());
    }

    public static ActividadEntity toEntity(Actividad dto) {
        if (dto == null) {
            return null;
        }
        ActividadEntity entity = new ActividadEntity();
        entity.setTitulo(dto.getTitulo());
        entity.setDescripcion(dto.getDescripcion());
        entity.setFecha(dto.getFecha());
        entity.setHora(dto.getHora());
        entity.setUbicacion(dto.getUbicacion());
        entity.setCategoria(dto.getCategoria());
        entity.setCoste(BigDecimal.valueOf(dto.getCoste()));
        entity.setCreadoPor(dto.getCreadoPor());
        entity.setParticipantes(dto.getParticipantes() != null ? new ArrayList<>(dto.getParticipantes()) : new ArrayList<>());
        return entity;
    }

    public static List<Actividad> toDtoList(List<ActividadEntity> entities) {
        List<Actividad> dtos = new ArrayList<>();
        if (entities != null) {
            for (ActividadEntity entity : entities) {
                dtos.add(toDto(entity));
            }
        }
        return dtos;
    }
}
