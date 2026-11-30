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
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.Gasto;
import com.eleazar.triplan.service.GastoService;
import com.eleazar.triplan.service.PermisoService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/viaje/{nombre}/{creadorEmail}/gastos")
@Slf4j
public class GastoController {

    private final GastoService gastoService;
    private final PermisoService permisoService;

    public GastoController(GastoService gastoService, PermisoService permisoService) {
        this.gastoService = gastoService;
        this.permisoService = permisoService;
    }

    @GetMapping
    public ResponseEntity<List<Gasto>> listar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail) {
        return ResponseEntity.ok(gastoService.listar(nombre, creadorEmail));
    }

    @PostMapping
    public ResponseEntity<Object> crear(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @Valid @RequestBody Gasto gasto) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        gastoService.crear(nombre, creadorEmail, gasto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> eliminar(@PathVariable("nombre") String nombre,
            @PathVariable("creadorEmail") String creadorEmail, @PathVariable("id") Long id,
            @RequestHeader(value = "X-Usuario", required = false) String actor) {
        permisoService.exigirEditor(nombre, creadorEmail, actor);
        gastoService.eliminar(nombre, creadorEmail, id);
        return ResponseEntity.ok().build();
    }
}
