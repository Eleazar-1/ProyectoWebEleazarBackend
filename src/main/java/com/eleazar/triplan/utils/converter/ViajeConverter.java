package com.eleazar.triplan.utils.converter;

import java.util.ArrayList;
import java.util.List;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.entities.ViajeEntity;

public abstract class ViajeConverter {

    public static ViajeEntity toEntity(Viaje dto) {
        if (dto == null) {
            return null;
        }

        ViajeEntity entity = new ViajeEntity();
        // Nota: Si el DTO tuviera un ID, se asignaría aquí (ej. entity.setId(dto.getId());)
        entity.setNombre(dto.getNombre());
        entity.setDestino(dto.getDestino());
        entity.setFechaInicio(dto.getFechaInicio());
        entity.setFechaFin(dto.getFechaFin());
        
        // Conversión de double (DTO) a BigDecimal (Entity)
        if (dto.getPresupuesto() != 0) {
            entity.setPresupuesto(java.math.BigDecimal.valueOf(dto.getPresupuesto()));
        }

        // Conversión del UsuarioDto a UsuarioEntity usando el UsuarioConverter
        if (dto.getCreador() != null) {
            entity.setCreador(UsuarioConverter.toEntity(dto.getCreador()));
        }

        return entity;
    }

    public static Viaje toDto(ViajeEntity entity) {
        if (entity == null) {
            return null;
        }

        // Conversión de BigDecimal (Entity) a double (DTO)
        Double presupuestoDouble = entity.getPresupuesto() != null ? entity.getPresupuesto().doubleValue() : 0.0;

        // Conversión del UsuarioEntity a UsuarioDto usando el UsuarioConverter
        UsuarioDto creadorDto = entity.getCreador() != null 
                ? UsuarioConverter.toDto(entity.getCreador()) 
                : null;

        return new Viaje(
            entity.getNombre(),
            entity.getDestino(),
            entity.getFechaInicio(),
            entity.getFechaFin(),
            presupuestoDouble,
            creadorDto
        );
    }

    public static List<Viaje> toDtoList(List<ViajeEntity> entities) {
        List<Viaje> dtos = new ArrayList<>();
        if (entities != null) {
            for (ViajeEntity entity : entities) {
                dtos.add(toDto(entity));
            }
        }
        return dtos;
    }

    public static List<ViajeEntity> toEntityList(List<Viaje> dtos) {
        List<ViajeEntity> entities = new ArrayList<>();
        if (dtos != null) {
            for (Viaje dto : dtos) {
                entities.add(toEntity(dto));
            }
        }
        return entities;
    }
}