package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.PagoWompi;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PagoWompiRepository extends JpaRepository<PagoWompi, Long> {

    Optional<PagoWompi> findByReferencia(String referencia);

    boolean existsByPedidoIdAndEstado(Long pedidoId, String estado);

    java.util.List<PagoWompi> findByPedidoIdOrderByFechaCreacionDesc(Long pedidoId);

    /**
     * Bloquea la fila mientras se procesa el resultado, para que el aviso
     * de Wompi y el regreso del cliente no generen dos ventas a la vez.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PagoWompi p where p.referencia = :referencia")
    Optional<PagoWompi> bloquearPorReferencia(@Param("referencia") String referencia);
}
