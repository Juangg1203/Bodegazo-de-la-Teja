package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConductorRepository extends JpaRepository<Conductor, Long> {
    List<Conductor> findByActivoTrueOrderByNombreAsc();
    List<Conductor> findAllByOrderByNombreAsc();
}
