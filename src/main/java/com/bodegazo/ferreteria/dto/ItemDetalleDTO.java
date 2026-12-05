package com.bodegazo.ferreteria.dto;

import java.math.BigDecimal;

/** Renglón de detalle ya persistido (de una Cotizacion o una Venta). */
public class ItemDetalleDTO {
    private String nombreProducto;
    private String codigoProducto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public ItemDetalleDTO() {
    }

    public ItemDetalleDTO(String nombreProducto, String codigoProducto, BigDecimal cantidad,
                           BigDecimal precioUnitario, BigDecimal subtotal) {
        this.nombreProducto = nombreProducto;
        this.codigoProducto = codigoProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getCodigoProducto() { return codigoProducto; }
    public void setCodigoProducto(String codigoProducto) { this.codigoProducto = codigoProducto; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    /** Precio unitario si se paga en línea (comisión de Wompi incluida). */
    private BigDecimal precioEnLinea;

    public BigDecimal getPrecioEnLinea() { return precioEnLinea; }
    public void setPrecioEnLinea(BigDecimal precioEnLinea) { this.precioEnLinea = precioEnLinea; }

    public BigDecimal getSubtotalEnLinea() {
        return precioEnLinea == null ? null : precioEnLinea.multiply(cantidad);
    }
}
