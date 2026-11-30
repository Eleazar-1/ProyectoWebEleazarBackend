package com.eleazar.triplan.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.UsuarioDto;
import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.service.PermisoService;
import com.eleazar.triplan.service.ViajesService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje")
@Slf4j
public class ViajesController {

    private final ViajesService viajesService;
    private final PermisoService permisoService;

    public ViajesController(ViajesService viajesService, PermisoService permisoService) {
        this.viajesService = viajesService;
        this.permisoService = permisoService;
    }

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
    public ResponseEntity<Object> actualizar(@PathVariable("idViaje") String idViaje, @RequestBody Viaje viaje,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        String creadorEmail = viaje.getCreador() != null ? viaje.getCreador().getEmail() : null;
        permisoService.exigirEditor(idViaje, creadorEmail, actor);
        Viaje updated = viajesService.updateViaje(idViaje, viaje);
        return ResponseEntity.ok().body(updated);
    }

    @Valid
    @DeleteMapping("/{idViaje}")
    public ResponseEntity<Object> eliminar(@PathVariable("idViaje") String idViaje,
            @RequestParam(value = "creador", required = false) String creadorEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirOrganizador(idViaje, creadorEmail, actor);
        viajesService.deleteViaje(idViaje, creadorEmail);
        return ResponseEntity.ok().build();
    }

    @GetMapping ("/{idViaje}/{idUsuario}/participantes")
    public ResponseEntity<List<UsuarioDto>> getListaParticipantes(@PathVariable("idViaje") String nombreViaje,@PathVariable("idUsuario") String email) {

        List<UsuarioDto> participantes = viajesService.getListaParticipantes(nombreViaje, email);
        return ResponseEntity.ok().body(participantes);

    }

    @PostMapping("/{idViaje}/{idUsuario}/participantes")
    public ResponseEntity<Object> addUserToTrip(@PathVariable("idViaje") String viajeId,
            @PathVariable("idUsuario") String email, @RequestBody List<String> participantes,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(viajeId, email, actor);
        viajesService.addUsuarioToViaje(viajeId, email, participantes);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{idViaje}/{idUsuario}/participantes/{usermail}")
    public ResponseEntity<Object> removeUserFromTrip(
            @PathVariable("idViaje") String viajeId,
            @PathVariable("idUsuario") String email,
            @PathVariable("usermail") String userMailToRemove,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(viajeId, email, actor);
        viajesService.removeUsuarioFromViaje(viajeId, email, userMailToRemove);
        return ResponseEntity.ok().build();
    }
}
