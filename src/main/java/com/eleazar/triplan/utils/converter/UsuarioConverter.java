package com.eleazar.triplan.utils.converter;

import java.util.ArrayList;
import java.util.List;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.entities.UsuarioEntity;

public abstract class UsuarioConverter {

    public static UsuarioEntity toEntity(UsuarioDto dto) {
        UsuarioEntity entity = new UsuarioEntity();
        entity.setNombre(dto.getNombre());
        entity.setContrasena(dto.getPassword());
        entity.setEmail(dto.getEmail());
        entity.setFechaRegistro(dto.getFechaRegistro());
        entity.setAvatar(dto.getAvatar());
        return entity;
    }

    public static UsuarioDto toDto(UsuarioEntity entity) {
        UsuarioDto dto = new UsuarioDto();
        dto.setNombre(entity.getNombre());
        // La contraseña (hash) no se copia al DTO: nunca sale de la capa de persistencia
        dto.setEmail(entity.getEmail());
        dto.setFechaRegistro(entity.getFechaRegistro());
        dto.setAvatar(entity.getAvatar());
        return dto;
    }

    public static List<UsuarioDto> toDtoList(List<UsuarioEntity> entities) {
        List<UsuarioDto> dtos = new ArrayList<>();
        for (UsuarioEntity entity : entities) {
            dtos.add(toDto(entity));
        }
        return dtos;
    }
}
