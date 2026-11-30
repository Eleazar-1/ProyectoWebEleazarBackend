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
import org.springframework.web.bind.annotation.RestController;

import com.eleazar.triplan.dto.InvitacionDto;
import com.eleazar.triplan.service.InvitacionService;
import com.eleazar.triplan.service.PermisoService;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class InvitacionController {

    private final InvitacionService invitacionService;
    private final PermisoService permisoService;

    public InvitacionController(InvitacionService invitacionService, PermisoService permisoService) {
        this.invitacionService = invitacionService;
        this.permisoService = permisoService;
    }

    /** El organizador/editor invita (por lista de emails) a su viaje. */
    @PostMapping("/viaje/{nombreViaje}/{creadorEmail}/invitar")
    public ResponseEntity<Object> invitar(@PathVariable("nombreViaje") String nombreViaje,
            @PathVariable("creadorEmail") String creadorEmail,
            @RequestHeader(value = "X-Usuario", required = false) String actor, @RequestBody List<String> emails) {
        permisoService.exigirEditor(nombreViaje, creadorEmail, actor);
        invitacionService.invitar(nombreViaje, creadorEmail, emails);
        return ResponseEntity.ok().build();
    }

    /** Invitaciones pendientes del usuario. */
    @GetMapping("/usuario/{email}/invitaciones")
    public ResponseEntity<List<InvitacionDto>> getInvitaciones(@PathVariable("email") String email) {
        return ResponseEntity.ok(invitacionService.getInvitacionesDeUsuario(email));
    }

    /** El usuario acepta una invitación. */
    @PutMapping("/usuario/{email}/invitaciones/{id}/aceptar")
    public ResponseEntity<Object> aceptar(@PathVariable("email") String email, @PathVariable("id") Long id) {
        invitacionService.aceptar(email, id);
        return ResponseEntity.ok().build();
    }

    /** El usuario deniega una invitación. */
    @DeleteMapping("/usuario/{email}/invitaciones/{id}")
    public ResponseEntity<Object> rechazar(@PathVariable("email") String email, @PathVariable("id") Long id) {
        invitacionService.rechazar(email, id);
        return ResponseEntity.ok().build();
    }
}
