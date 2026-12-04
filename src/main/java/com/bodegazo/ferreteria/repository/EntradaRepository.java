package com.bodegazo.ferreteria.repository;

import com.bodegazo.ferreteria.dto.FacturaResumenDTO;
import com.bodegazo.ferreteria.entity.Entrada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {
    Page<Entrada> findByProductoIdOrderByFechaDesc(Long productoId, Pageable pageable);

    /** Facturas de ingreso: las entradas agrupadas por número de factura. */
    @Query("SELECT new com.bodegazo.ferreteria.dto.FacturaResumenDTO(e.numeroFactura, MAX(p.nombreEmpresa), MIN(e.fecha), COUNT(e), SUM(e.cantidad * e.costoUnitario)) "
         + "FROM Entrada e LEFT JOIN e.proveedor p "
         + "WHERE e.numeroFactura IS NOT NULL AND e.numeroFactura <> '' "
         + "GROUP BY e.numeroFactura ORDER BY MIN(e.fecha) DESC")
    List<FacturaResumenDTO> listarFacturas();

    @Query("SELECT e FROM Entrada e JOIN FETCH e.producto LEFT JOIN FETCH e.proveedor WHERE e.numeroFactura = :numero ORDER BY e.id")
    List<Entrada> findDetalleFactura(String numero);

    boolean existsByNumeroFacturaIgnoreCase(String numeroFactura);
}
