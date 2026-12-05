package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
    List<Entrega> findByPedidoIdOrderByIdDesc(Long pedidoId);
    Optional<Entrega> findFirstByPedidoIdOrderByIdDesc(Long pedidoId);
}
