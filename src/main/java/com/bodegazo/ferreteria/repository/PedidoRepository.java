package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.entity.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {

    Optional<Pedido> findByCotizacionId(Long cotizacionId);

    List<Pedido> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);

    List<Pedido> findByEstadoInOrderByFechaCreacionAsc(Collection<String> estados);

    long countByEstadoIn(Collection<String> estados);

    long countByEstadoDomicilio(String estadoDomicilio);

    /** Bloquea el pedido mientras se cambia (pagos y cambios de estado no se pisan). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> bloquear(@Param("id") Long id);
}
