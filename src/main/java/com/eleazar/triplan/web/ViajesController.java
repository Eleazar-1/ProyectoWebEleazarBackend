package com.eleazar.triplan.web;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.service.ViajesService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje")
@Slf4j
public class ViajesController {

    @Autowired
    ViajesService viajesService;

    /* @GetMapping("/{nombre}")
    public ResponseEntity<Viaje> getViajeByNombre(@PathVariable("nombre") String nombreViaje) {

        Viaje viaje = viajesService.getByNombre(nombreViaje);
        if (viaje != null) {
            return ResponseEntity.status(HttpStatus.OK).body(viaje);
        } else {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
    }*/
    @GetMapping("")
    public ResponseEntity<Viaje> getViajeByNombre(@RequestParam("nombre") String nombreViaje, @RequestParam("user") String userEmail) {

        Viaje viaje = viajesService.getByNombre(nombreViaje);
        if (viaje != null) {
            return ResponseEntity.status(HttpStatus.OK).body(viaje);
        } else {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
    }
    @GetMapping
    public ResponseEntity<List<Viaje>> getAllViajes() {
        List<Viaje> viajes = viajesService.getAllViajes();
        return ResponseEntity.status(HttpStatus.OK).body(viajes);
    }

    @PostMapping
    public ResponseEntity<Object> crearViaje(@RequestBody Viaje viaje) {
        log.info("crear viaje: " + viaje);
        try {
            viajesService.crearViaje(viaje);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PutMapping("/{idViaje}")
    public ResponseEntity<Object> actualizar(@PathVariable("idViaje") String idViaje, @RequestBody Viaje viaje) {
        Viaje updated = viajesService.updateViaje(idViaje, viaje);
        if(updated !=null){
            return ResponseEntity.ok().body(updated);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe el viaje que se quiere actualizar.");
        }
    }

    @DeleteMapping("/{idViaje}")
    public ResponseEntity<Object> eliminar(@PathVariable("idViaje") String idViaje){
        try {
            viajesService.deleteViaje(idViaje);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
