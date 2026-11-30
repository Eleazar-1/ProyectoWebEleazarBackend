package com.eleazar.triplan.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.PermisoDto;
import com.eleazar.triplan.dto.RolDto;
import com.eleazar.triplan.service.PermisoService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje/{nombre}/{creadorEmail}")
@Slf4j
public class PermisoController {

    private final PermisoService permisoService;

    public PermisoController(PermisoService permisoService) {
        this.permisoService = permisoService;
    }

    /** Rol del usuario que consulta: ?usuario=email */
    @GetMapping("/mi-rol")
    public ResponseEntity<RolDto> miRol(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @RequestParam("usuario") String usuario) {
        return ResponseEntity.ok(new RolDto(permisoService.getRol(nombre, creadorEmail, usuario)));
    }

    /** Lista de participantes con su rol. */
    @GetMapping("/permisos")
    public ResponseEntity<List<PermisoDto>> listar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail) {
        return ResponseEntity.ok(permisoService.listar(nombre, creadorEmail));
    }

    /** El organizador fija el rol de un participante: ?rol=EDITOR|VOTANTE */
    @PutMapping("/permisos/{usuarioEmail}")
    public ResponseEntity<Object> setRol(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("usuarioEmail") String usuarioEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @RequestParam("rol") String rol) {
        permisoService.exigirOrganizador(nombre, creadorEmail, actor);
        permisoService.setRol(nombre, creadorEmail, usuarioEmail, rol);
        return ResponseEntity.ok().build();
    }
}
