package com.bodegazo.ferreteria.dto;

import java.math.BigDecimal;

/**
 * Un renglón leído de una foto (cuaderno de ventas o factura). Todo es
 * opcional: lo que no se pudo leer queda vacío y la persona lo completa
 * en la pantalla de revisión antes de guardar.
 */
public class RenglonLeidoDTO {
    private String descripcion;        // el texto tal como venía escrito
    private Long productoId;           // producto del catálogo sugerido (puede ser null)
    private BigDecimal cantidad;
    private BigDecimal precioUnitario; // precio de venta (cuaderno) o costo (factura)
    private boolean dudoso;            // la lectura no fue clara: revisar con cuidado
    private String metodoPago;         // EFECTIVO, NEQUI, DAVIPLATA... (cuaderno)
    private String nota;               // aclaración para mostrar en la revisión

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public boolean isDudoso() { return dudoso; }
    public void setDudoso(boolean dudoso) { this.dudoso = dudoso; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
}
