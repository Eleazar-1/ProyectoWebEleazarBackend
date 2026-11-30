package com.eleazar.triplan.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.Votacion;
import com.eleazar.triplan.service.PermisoService;
import com.eleazar.triplan.service.VotacionService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje/{nombre}/{creadorEmail}/votaciones")
@Slf4j
public class VotacionController {

    private final VotacionService votacionService;
    private final PermisoService permisoService;

    public VotacionController(VotacionService votacionService, PermisoService permisoService) {
        this.votacionService = votacionService;
        this.permisoService = permisoService;
    }

    /** Lista las votaciones; con ?votante=email incluye el voto de ese usuario. */
    @GetMapping
    public ResponseEntity<List<Votacion>> listar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail,
            @RequestParam(value = "votante", required = false) String votante) {
        return ResponseEntity.ok(votacionService.listar(nombre, creadorEmail, votante));
    }

    @PostMapping
    public ResponseEntity<Object> crear(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @Valid @RequestBody Votacion votacion) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        votacionService.crear(nombre, creadorEmail, votacion);
        return ResponseEntity.ok().build();
    }

    /** Un viajero vota: ?votante=email&aFavor=true|false */
    @PostMapping("/{id}/votar")
    public ResponseEntity<Object> votar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor,
            @RequestParam("votante") String votante, @RequestParam("aFavor") boolean aFavor) {
        permisoService.exigirViajero(nombre, creadorEmail, actor);
        votacionService.votar(nombre, creadorEmail, id, votante, aFavor);
        return ResponseEntity.ok().build();
    }

    /** El organizador/editor convierte la votación ganadora en actividad. */
    @PostMapping("/{id}/convertir")
    public ResponseEntity<Object> convertir(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        votacionService.convertirEnActividad(nombre, creadorEmail, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> eliminar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        votacionService.eliminar(nombre, creadorEmail, id);
        return ResponseEntity.ok().build();
    }
}
