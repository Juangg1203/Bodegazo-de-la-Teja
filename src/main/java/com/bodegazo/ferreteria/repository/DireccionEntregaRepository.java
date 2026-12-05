package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.DireccionEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DireccionEntregaRepository extends JpaRepository<DireccionEntrega, Long> {
    Optional<DireccionEntrega> findFirstByClienteIdOrderByFechaCreacionDesc(Long clienteId);
}
