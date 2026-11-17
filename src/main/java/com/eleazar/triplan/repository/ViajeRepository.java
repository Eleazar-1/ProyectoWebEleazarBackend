package com.eleazar.triplan.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.ViajeEntity;

@Repository
public interface ViajeRepository extends JpaRepository<ViajeEntity, Long> {

    // Método útil para encontrar todos los viajes creados por un usuario específico
    List<ViajeEntity> findByCreadorId(Long creadorId);

    Optional<ViajeEntity> findByCreadorIdAndNombre(Long creadorId, String nombre);

    Optional<ViajeEntity> findByNombre(String nombre);
}