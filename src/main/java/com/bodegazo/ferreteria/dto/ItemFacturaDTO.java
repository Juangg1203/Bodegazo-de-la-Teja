package com.bodegazo.ferreteria.dto;

import java.math.BigDecimal;

/** Una línea de la factura de compra: qué producto llegó, cuánto y a qué costo. */
public class ItemFacturaDTO {
    private Long productoId;
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }
}
