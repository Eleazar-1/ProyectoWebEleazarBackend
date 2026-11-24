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

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje")
@Slf4j
public class ViajesController {

    @Autowired
    ViajesService viajesService;

    @Valid
    @GetMapping("/{email}")
    public ResponseEntity<List<Viaje>> getViajeByCreador(@PathVariable("email") String email) {

        List<Viaje> viajes = viajesService.getViajesByCreador(email);

        return ResponseEntity.status(HttpStatus.OK).body(viajes);

    }

    @Valid
    @GetMapping("/consulta")
    public ResponseEntity<Viaje> getViajeByNombre(@RequestParam("nombre") String nombreViaje,
            @RequestParam("user") String userEmail) {
        log.info("Consulta un viaje. Nombre: " + nombreViaje + "; user: " + userEmail);
        Viaje viaje = viajesService.getByUserAndName(userEmail, nombreViaje);
        return ResponseEntity.status(HttpStatus.OK).body(viaje);

    }

    @Valid
    @GetMapping
    public ResponseEntity<List<Viaje>> getAllViajes() {
        List<Viaje> viajes = viajesService.getAllViajes();
        return ResponseEntity.status(HttpStatus.OK).body(viajes);
    }

    @Valid
    @PostMapping
    public ResponseEntity<Object> crearViaje(@RequestBody Viaje viaje) {
        log.info("crear viaje: " + viaje);

        viajesService.crearViaje(viaje);
        return ResponseEntity.ok().build();

    }

    @Valid
    @PutMapping("/{idViaje}")
    public ResponseEntity<Object> actualizar(@PathVariable("idViaje") String idViaje, @RequestBody Viaje viaje) {
        Viaje updated = viajesService.updateViaje(idViaje, viaje);
        return ResponseEntity.ok().body(updated);
    }

    @Valid
    @DeleteMapping("/{idViaje}")
    public ResponseEntity<Object> eliminar(@PathVariable("idViaje") String idViaje) {
        viajesService.deleteViaje(idViaje);
        return ResponseEntity.ok().build();
    }

    @GetMapping ("/{idViaje}/{idUsuario}/participantes")
    public ResponseEntity<List<UsuarioDto>> getListaParticipantes(@PathVariable("idViaje") String nombreViaje,@PathVariable("idUsuario") String email) {

        List<UsuarioDto> participantes = viajesService.getListaParticipantes(nombreViaje, email);
        return ResponseEntity.ok().body(participantes);

    }

    @PostMapping("/{idViaje}/{idUsuario}/participantes")
    public ResponseEntity<Object> addUserToTrip(@PathVariable("idViaje") String viajeId,
            @PathVariable("idUsuario") String email, @RequestBody List<String> participantes) {
        viajesService.addUsuarioToViaje(viajeId, email, participantes);
        return ResponseEntity.ok().build();
    }

    // @DeleteMapping("/{idViaje}/{idUsuario}/participantes/{usermail}")
    @DeleteMapping("/{idViaje}/{idUsuario}/participantes/{usermail}")
    public ResponseEntity<Object> removeUserFromTrip(
            @PathVariable("idViaje") String viajeId,
            @PathVariable("idUsuario") String email, 
            @PathVariable("usermail") String userMailToRemove) {
        
        viajesService.removeUsuarioFromViaje(viajeId, email, userMailToRemove);
        return ResponseEntity.ok().build();
    }
}
