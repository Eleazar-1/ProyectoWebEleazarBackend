package com.eleazar.triplan.service;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.UsuarioConverter;
import com.eleazar.triplan.utils.converter.ViajeConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class UsuariosService {
    @Autowired
    UsuarioRepository usuariosRepository;

    public UsuarioDto getByEmail(String email){
        return UsuarioConverter.toDto(
            usuariosRepository.findByEmail(email).orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001)));
    }

    public List<UsuarioDto> getAllUsuarios(){
        List<UsuarioEntity> entities =  usuariosRepository.findAll();

        return UsuarioConverter.toDtoList(entities);
    }

    public List<Viaje> getViajesByEmail(String email) {
        log.info("Obteniendo los viajes para el usuario con email: " + email);
        
        // 1. Buscamos al usuario (lanza la misma excepción si no existe)
        UsuarioEntity usuarioEntity = usuariosRepository.findByEmail(email)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        
        // 2. Extraemos los viajes de la entidad y los convertimos a DTO
        // (Asegúrate de que ViajeConverter exista o adapta la conversión según tu estructura)
        
        return ViajeConverter.toDtoList(
            usuarioEntity.getViajes().stream().toList());
    }

    public void crearUsuario(UsuarioDto usuario){
        log.info( "Alta de usuario");
        usuariosRepository.save(UsuarioConverter.toEntity(usuario));
    }

    public void updateUsuario(String email, UsuarioDto usuario){
        UsuarioEntity entity = UsuarioConverter.toEntity(usuario);
        Long id = usuariosRepository.findByEmail(email)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001))
            .getId();
        entity.setId(id);
        usuariosRepository.save(entity);
    }

    public void deleteUsuario(String email){
        Optional<UsuarioEntity> user = usuariosRepository.findByEmail(email);

        if(user.isPresent()) {
            usuariosRepository.delete(user.get());
        } else {
            throw new NoSuchElementException(ErrorMessage.USER0001);
        }
    }
}
