package com.eleazar.triplan.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.PermisoEntity;

@Repository
public interface PermisoRepository extends JpaRepository<PermisoEntity, Long> {

    Optional<PermisoEntity> findByViajeIdAndUsuarioId(Long viajeId, Long usuarioId);
}
