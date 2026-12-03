package com.eleazar.triplan.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eleazar.triplan.entities.GastoEntity;

@Repository
public interface GastoRepository extends JpaRepository<GastoEntity, Long> {

    List<GastoEntity> findByViajeIdOrderByFechaDesc(Long viajeId);
}
