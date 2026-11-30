package com.eleazar.triplan.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.VotoEntity;

@Repository
public interface VotoRepository extends JpaRepository<VotoEntity, Long> {

    int countByVotacionIdAndFavor(Long votacionId, boolean favor);

    Optional<VotoEntity> findByVotacionIdAndUsuarioId(Long votacionId, Long usuarioId);
}
