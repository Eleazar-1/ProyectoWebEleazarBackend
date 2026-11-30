package com.eleazar.triplan.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.InvitacionEntity;

@Repository
public interface InvitacionRepository extends JpaRepository<InvitacionEntity, Long> {

    List<InvitacionEntity> findByUsuarioId(Long usuarioId);

    Optional<InvitacionEntity> findByViajeIdAndUsuarioId(Long viajeId, Long usuarioId);
}
