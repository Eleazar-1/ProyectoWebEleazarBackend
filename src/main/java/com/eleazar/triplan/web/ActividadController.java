package com.eleazar.triplan.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.Actividad;
import com.eleazar.triplan.service.ActividadService;
import com.eleazar.triplan.service.PermisoService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje/{nombre}/{creadorEmail}/actividades")
@Slf4j
public class ActividadController {

    private final ActividadService actividadService;
    private final PermisoService permisoService;

    public ActividadController(ActividadService actividadService, PermisoService permisoService) {
        this.actividadService = actividadService;
        this.permisoService = permisoService;
    }

    @GetMapping
    public ResponseEntity<List<Actividad>> listar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail) {
        return ResponseEntity.ok(actividadService.listar(nombre, creadorEmail));
    }

    @PostMapping
    public ResponseEntity<Object> crear(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @Valid @RequestBody Actividad actividad) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        actividadService.crear(nombre, creadorEmail, actividad);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> actualizar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @Valid @RequestBody Actividad actividad) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        actividadService.actualizar(nombre, creadorEmail, id, actividad);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> eliminar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        actividadService.eliminar(nombre, creadorEmail, id);
        return ResponseEntity.ok().build();
    }
}
