package com.eleazar.triplan.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.AuthResponseDto;
import com.eleazar.triplan.dto.LoginRequestDto;
import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.security.JwtService;
import com.eleazar.triplan.service.UsuariosService;
import com.eleazar.triplan.service.VerificacionService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/usuario")
@Slf4j
public class UsuarioController {
    private final UsuariosService usuariosService;
    private final VerificacionService verificacionService;
    private final JwtService jwtService;

    public UsuarioController(UsuariosService usuariosService, VerificacionService verificacionService,
            JwtService jwtService) {
        this.usuariosService = usuariosService;
        this.verificacionService = verificacionService;
        this.jwtService = jwtService;
    }

    /** Envía un código de verificación al correo indicado (paso previo al registro). */
    @PostMapping("/codigo")
    public ResponseEntity<Object> enviarCodigo(@RequestParam("email") String email) {
        verificacionService.enviarCodigo(email);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{email}")
    public ResponseEntity<UsuarioDto> getUsuarioByEmail(@PathVariable("email") String email) {
        UsuarioDto usuario = usuariosService.getByEmail(email);
        return ResponseEntity.status(HttpStatus.OK).body(usuario);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDto>> getAllUsers() {
        List<UsuarioDto> usuarios = usuariosService.getAllUsuarios();
        return ResponseEntity.status(HttpStatus.OK).body(usuarios);
    }

    @PostMapping()
    public ResponseEntity<Object> crearUsuario(@Valid @RequestBody UsuarioDto usuario) {
        log.info("Crear usuario: "+usuario);
        // Verificación de email: el código debe coincidir y no haber caducado.
        verificacionService.verificar(usuario.getEmail(), usuario.getCodigo());
        // Si el email ya existe, el save lanza DataIntegrityViolationException,
        // que gestiona el GlobalExceptionHandler (-> 409 Conflict).
        usuariosService.crearUsuario(usuario);
        verificacionService.consumir(usuario.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto login) {
        // Si las credenciales no son válidas el servicio lanza UnauthorizedException -> 401
        usuariosService.login(login);
        // Credenciales correctas: emitimos un token JWT y devolvemos los datos de sesión.
        String token = jwtService.generarToken(login.getEmail());
        UsuarioDto usuario = usuariosService.getByEmail(login.getEmail());
        return ResponseEntity.ok(
                new AuthResponseDto(token, usuario.getEmail(), usuario.getNombre(), usuario.getAvatar()));
    }

    @PutMapping("/{email}")
    public ResponseEntity<Object> actualizar(@PathVariable("email") String email, @RequestBody UsuarioDto usuario) {
        usuariosService.updateUsuario(email, usuario);
        
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Object> eliminar(@PathVariable("email") String email){
        try {
            usuariosService.deleteUsuario(email);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{email}/viajes")
    public ResponseEntity<List<Viaje>> getViajesByUsuarioEmail(@PathVariable("email") String email) {
        log.info("Obteniendo viajes para el usuario con email: " + email);
        List<Viaje> viajes = usuariosService.getViajesByEmail(email);
        return ResponseEntity.status(HttpStatus.OK).body(viajes);
    }
} 
    

