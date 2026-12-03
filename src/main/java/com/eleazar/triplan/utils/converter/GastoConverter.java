package com.eleazar.triplan.utils.converter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.eleazar.triplan.dto.Gasto;
import com.eleazar.triplan.entities.GastoEntity;

public abstract class GastoConverter {

    public static Gasto toDto(GastoEntity entity) {
        if (entity == null) {
            return null;
        }
        double cantidad = entity.getCantidad() != null ? entity.getCantidad().doubleValue() : 0.0;
        return new Gasto(
                entity.getId(),
                entity.getConcepto(),
                cantidad,
                entity.getFecha(),
                entity.getCategoria(),
                entity.getPagadoPor(),
                entity.getParticipantes() != null ? new ArrayList<>(entity.getParticipantes()) : new ArrayList<>());
    }

    public static GastoEntity toEntity(Gasto dto) {
        if (dto == null) {
            return null;
        }
        GastoEntity entity = new GastoEntity();
        entity.setConcepto(dto.getConcepto());
        entity.setCantidad(BigDecimal.valueOf(dto.getCantidad()));
        entity.setFecha(dto.getFecha());
        entity.setCategoria(dto.getCategoria());
        entity.setPagadoPor(dto.getPagadoPor());
        entity.setParticipantes(dto.getParticipantes() != null ? new ArrayList<>(dto.getParticipantes()) : new ArrayList<>());
        return entity;
    }

    public static List<Gasto> toDtoList(List<GastoEntity> entities) {
        List<Gasto> dtos = new ArrayList<>();
        if (entities != null) {
            for (GastoEntity entity : entities) {
                dtos.add(toDto(entity));
            }
        }
        return dtos;
    }
}
