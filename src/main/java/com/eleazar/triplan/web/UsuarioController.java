package com.eleazar.triplan.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.Usuario;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.service.UsuariosService;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/usuario")
@Slf4j
public class UsuarioController {
    UsuariosService usuariosService;

    @GetMapping("/{nombre}")
    public ResponseEntity<Usuario> getUsuarioByNombre(@PathVariable("nombre") String nombreUsuario) {
        
        Usuario usuario = usuariosService.getByNombre(nombreUsuario);
        if (usuario != null) {
            return ResponseEntity.status(HttpStatus.OK).body(usuario);
        }else{
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> getAllUsers() {
        List<Usuario> usuarios = usuariosService.getAllUsuarios();
        return ResponseEntity.status(HttpStatus.OK).body(usuarios);
    }

    @PostMapping()
    public ResponseEntity<Object> crearUsuario(@RequestBody Usuario usuario) {
        log.info("Crear usuario: "+usuario);
        try {
            usuariosService.crearUsuario(usuario);
            return ResponseEntity.ok().build();
            // ¿Se puede saber la excepcion exacta?
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PutMapping("/{idUsuario}")
    public ResponseEntity<Object> actualizar(@PathVariable("idUsuario") String idUsuario, @RequestBody Usuario usuario) {
        Usuario updated = usuariosService.updateUsuario(idUsuario, usuario);
        if (updated != null) {
            return ResponseEntity.ok().body(updated);
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe el usuario a actualizar.");
        }
    }

    @DeleteMapping("/{idUsuario}")
    public ResponseEntity<Object> eliminar(@PathVariable("idUsuario") String idUsuario){
        try {
            usuariosService.deleteUsuario(idUsuario);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
} 
    

