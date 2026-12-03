package com.eleazar.triplan.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.VerificacionEntity;

@Repository
public interface VerificacionRepository extends JpaRepository<VerificacionEntity, Long> {

    Optional<VerificacionEntity> findByEmail(String email);
}
