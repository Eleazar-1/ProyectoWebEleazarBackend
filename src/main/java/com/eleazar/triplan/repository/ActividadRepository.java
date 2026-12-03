package com.eleazar.triplan.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.ActividadEntity;

@Repository
public interface ActividadRepository extends JpaRepository<ActividadEntity, Long> {

    List<ActividadEntity> findByViajeIdOrderByFechaAscHoraAsc(Long viajeId);
}
