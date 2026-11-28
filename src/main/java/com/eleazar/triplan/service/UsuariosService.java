package com.eleazar.triplan.service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.LoginRequestDto;
import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.entities.UsuarioEntity;
import com.eleazar.triplan.exception.UnauthorizedException;
import com.eleazar.triplan.repository.UsuarioRepository;
import com.eleazar.triplan.utils.ErrorMessage;
import com.eleazar.triplan.utils.converter.UsuarioConverter;
import com.eleazar.triplan.utils.converter.ViajeConverter;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class UsuariosService {
    private final UsuarioRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;
    private final String hashFicticio;

    public UsuariosService(UsuarioRepository usuariosRepository, PasswordEncoder passwordEncoder) {
        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = passwordEncoder;
        this.hashFicticio = passwordEncoder.encode("hash-ficticio-para-usuarios-inexistentes");
    }

    public UsuarioDto getByEmail(String email){
        return UsuarioConverter.toDto(
            usuariosRepository.findByEmail(email).orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001)));
    }

    /**
     * Comprueba las credenciales. Si el usuario no existe o la contraseña no
     * coincide se lanza la misma excepción con el mismo mensaje, para no
     * revelar qué emails están registrados.
     */
    public void login(LoginRequestDto login) {
        Optional<UsuarioEntity> usuario = usuariosRepository.findByEmail(login.getEmail());

        // Si el usuario no existe se compara igualmente contra un hash ficticio para
        // que la respuesta tarde lo mismo y no se pueda deducir si el email existe
        String hashGuardado = usuario.map(UsuarioEntity::getContrasena).orElse(hashFicticio);
        boolean passwordOk = passwordEncoder.matches(login.getPassword(), hashGuardado);

        if (usuario.isEmpty() || !passwordOk) {
            log.info("Intento de login fallido");
            throw new UnauthorizedException(ErrorMessage.AUTH0001);
        }
        log.info("Login correcto");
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
        UsuarioEntity entity = UsuarioConverter.toEntity(usuario);
        entity.setContrasena(passwordEncoder.encode(usuario.getPassword()));
        entity.setFechaRegistro(LocalDateTime.now());
        usuariosRepository.save(entity);
    }

    public void updateUsuario(String email, UsuarioDto usuario){
        UsuarioEntity existente = usuariosRepository.findByEmail(email)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));
        UsuarioEntity entity = UsuarioConverter.toEntity(usuario);
        entity.setId(existente.getId());

        // Si no se envía contraseña se conserva la actual (el cliente ya no la recibe en los GET)
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            entity.setContrasena(existente.getContrasena());
        } else {
            entity.setContrasena(passwordEncoder.encode(usuario.getPassword()));
        }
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
