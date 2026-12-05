package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.CotizacionDomicilio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CotizacionDomicilioRepository extends JpaRepository<CotizacionDomicilio, Long> {
    Optional<CotizacionDomicilio> findFirstByPedidoIdOrderByFechaSolicitudDesc(Long pedidoId);
    List<CotizacionDomicilio> findByPedidoIdOrderByFechaSolicitudAsc(Long pedidoId);
}
