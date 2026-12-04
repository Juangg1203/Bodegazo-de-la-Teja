package com.bodegazo.ferreteria.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/** Una factura de ingreso ya registrada (agrupa las entradas con el mismo número). */
public class FacturaResumenDTO {
    private final String numeroFactura;
    private final String proveedor;
    private final OffsetDateTime fecha;
    private final long lineas;
    private final BigDecimal total;

    public FacturaResumenDTO(String numeroFactura, String proveedor, OffsetDateTime fecha, long lineas, BigDecimal total) {
        this.numeroFactura = numeroFactura;
        this.proveedor = proveedor;
        this.fecha = fecha;
        this.lineas = lineas;
        this.total = total;
    }

    public String getNumeroFactura() { return numeroFactura; }
    public String getProveedor() { return proveedor; }
    public OffsetDateTime getFecha() { return fecha; }
    public String getFechaFormateada() { return fecha != null ? fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : ""; }
    public long getLineas() { return lineas; }
    public BigDecimal getTotal() { return total; }
}
