package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.ZonaDomicilio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZonaDomicilioRepository extends JpaRepository<ZonaDomicilio, Long> {
    List<ZonaDomicilio> findByActivaTrueOrderByNombreAsc();
    List<ZonaDomicilio> findAllByOrderByCiudadAscNombreAsc();
}
