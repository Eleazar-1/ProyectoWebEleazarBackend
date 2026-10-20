package com.eleazar.triplan.web;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.Usuario;
import com.eleazar.triplan.dto.Viaje;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje")
@Slf4j 
public class ViajesController {

    @GetMapping ("/{nombre}")
    public ResponseEntity<Viaje> getViajeByNombre(@PathVariable("nombre") String nombreViaje){
        Viaje viaje = new Viaje(nombreViaje, "Estambul", LocalDateTime.now(), LocalDateTime.now(), 1000, 
            new Usuario("Eleazar", "eleazar@mail.com", "pswd", "avatar", null));

        return ResponseEntity.status(HttpStatus.OK).body(viaje);
    }

    @GetMapping
    public ResponseEntity<List<Viaje>> getAllViajes(){
        Viaje viaje = new Viaje("nombreViaje", "Estambul", LocalDateTime.now(), LocalDateTime.now(), 1000, 
            new Usuario("Eleazar", "eleazar@mail.com", "pswd", "avatar", null));

        return ResponseEntity.status(HttpStatus.OK).body(List.of(viaje));
    }

    @PostMapping
    public ResponseEntity<Viaje> crearViaje(@RequestBody Viaje viaje){
        log.info(viaje.toString());
        return ResponseEntity.ok().build();
    }
    
}
