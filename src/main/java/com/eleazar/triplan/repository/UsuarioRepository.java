package com.eleazar.triplan.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleazar.triplan.entities.UsuarioEntity;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
 
    Optional<UsuarioEntity> findByEmail(String email);
}
