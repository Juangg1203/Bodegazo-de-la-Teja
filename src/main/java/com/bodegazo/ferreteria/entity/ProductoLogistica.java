package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Peso y volumen de un producto (por unidad de venta), para calcular el
 * domicilio. Se guarda aparte para no tocar la tabla de productos.
 */
@Entity
@Table(name = "producto_logistica")
public class ProductoLogistica {

    @Id
    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "peso_kg", precision = 10, scale = 3)
    private BigDecimal pesoKg;

    @Column(name = "volumen_m3", precision = 10, scale = 4)
    private BigDecimal volumenM3;

    public ProductoLogistica() {
    }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public BigDecimal getVolumenM3() { return volumenM3; }
    public void setVolumenM3(BigDecimal volumenM3) { this.volumenM3 = volumenM3; }
}
