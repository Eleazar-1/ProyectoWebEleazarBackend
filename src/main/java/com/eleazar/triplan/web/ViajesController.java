package com.eleazar.triplan.web;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
import com.eleazar.triplan.service.ViajesService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje")
@Slf4j
public class ViajesController {

    @Autowired
    ViajesService viajesService;

    @GetMapping("/{nombre}")
    public ResponseEntity<Viaje> getViajeByNombre(@PathVariable("nombre") String nombreViaje) {

        Viaje viaje = viajesService.getByNombre(nombreViaje);
        if (viaje != null) {
            return ResponseEntity.status(HttpStatus.OK).body(viaje);
        } else {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Viaje>> getAllViajes() {
        Viaje viaje = new Viaje("nombreViaje", "Estambul", LocalDateTime.now(), LocalDateTime.now(), 1000,
                new Usuario("Eleazar", "eleazar@mail.com", "pswd", "avatar", null));

        return ResponseEntity.status(HttpStatus.OK).body(List.of(viaje));
    }

    @PostMapping
    public ResponseEntity<Object> crearViaje(@RequestBody Viaje viaje) {
        log.info("cerar viaje: " + viaje);
        try {
            viajesService.crearViaje(viaje);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        
    }

}
