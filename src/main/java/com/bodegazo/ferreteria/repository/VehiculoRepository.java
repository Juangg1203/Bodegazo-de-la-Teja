package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    List<Vehiculo> findByActivoTrueOrderByCapacidadKgAsc();
    List<Vehiculo> findAllByOrderByCapacidadKgAsc();
}
