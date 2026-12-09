package com.eleazar.triplan.service;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            log.warn("Inicio de sesión fallido para {}", login.getEmail());
            throw new UnauthorizedException(ErrorMessage.AUTH0001);
        }
        log.info("Inicio de sesión correcto: {}", login.getEmail());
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
        log.info("Alta de usuario: {}", usuario.getEmail());
        UsuarioEntity entity = UsuarioConverter.toEntity(usuario);
        entity.setContrasena(passwordEncoder.encode(usuario.getPassword()));
        entity.setFechaRegistro(LocalDateTime.now());
        usuariosRepository.save(entity);
        
    }

    @Transactional
    public void updateUsuario(String email, UsuarioDto usuario){
        log.info("Actualizando usuario {}", email);
        UsuarioEntity existente = usuariosRepository.findByEmail(email)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessage.USER0001));

        // Modificamos la entidad gestionada: email y fechaRegistro se conservan.
        existente.setNombre(usuario.getNombre());
        existente.setAvatar(usuario.getAvatar());

        // La contraseña solo cambia si se envía una nueva.
        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
            existente.setContrasena(passwordEncoder.encode(usuario.getPassword()));
        }
        usuariosRepository.save(existente);
    }

    public void deleteUsuario(String email){
        log.info("Eliminando usuario {}", email);
        Optional<UsuarioEntity> user = usuariosRepository.findByEmail(email);

        if(user.isPresent()) {
            usuariosRepository.delete(user.get());
        } else {
            throw new NoSuchElementException(ErrorMessage.USER0001);
        }
    }
}
