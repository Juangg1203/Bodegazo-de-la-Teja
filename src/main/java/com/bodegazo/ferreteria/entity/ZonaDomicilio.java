package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Zona de cobertura de domicilios. Se reconoce por ciudad y, si se escriben,
 * por barrios (separados por coma). Si no tiene barrios, aplica a toda la
 * ciudad hasta la distancia máxima indicada.
 */
@Entity
@Table(name = "zonas_domicilio")
public class ZonaDomicilio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String ciudad;

    /** Barrios separados por coma; vacío = toda la ciudad. */
    @Column(columnDefinition = "TEXT")
    private String barrios;

    /** Distancia máxima (km por carretera, aproximada) que cubre esta zona; vacío = sin límite. */
    @Column(name = "km_hasta", precision = 8, scale = 2)
    private BigDecimal kmHasta;

    @Column(name = "tarifa_base", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifaBase = BigDecimal.ZERO;

    /** Valor por km adicional a la tarifa del vehículo (0 si la zona es tarifa plana). */
    @Column(name = "costo_por_km", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoPorKm = BigDecimal.ZERO;

    @Column(name = "costo_minimo", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoMinimo = BigDecimal.ZERO;

    /** Tarifa especial: domicilio gratis si los productos suman al menos este valor (vacío = nunca). */
    @Column(name = "gratis_desde", precision = 12, scale = 2)
    private BigDecimal gratisDesde;

    /** Tarifa especial: recargo fijo de la zona (vías difíciles, peajes...). */
    @Column(name = "recargo", nullable = false, precision = 12, scale = 2)
    private BigDecimal recargo = BigDecimal.ZERO;

    /** Sector que siempre requiere cotización manual. */
    @Column(name = "requiere_cotizacion", nullable = false)
    private Boolean requiereCotizacion = false;

    @Column(nullable = false)
    private Boolean activa = true;

    public ZonaDomicilio() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getBarrios() { return barrios; }
    public void setBarrios(String barrios) { this.barrios = barrios; }
    public BigDecimal getKmHasta() { return kmHasta; }
    public void setKmHasta(BigDecimal kmHasta) { this.kmHasta = kmHasta; }
    public BigDecimal getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(BigDecimal tarifaBase) { this.tarifaBase = tarifaBase; }
    public BigDecimal getCostoPorKm() { return costoPorKm; }
    public void setCostoPorKm(BigDecimal costoPorKm) { this.costoPorKm = costoPorKm; }
    public BigDecimal getCostoMinimo() { return costoMinimo; }
    public void setCostoMinimo(BigDecimal costoMinimo) { this.costoMinimo = costoMinimo; }
    public BigDecimal getGratisDesde() { return gratisDesde; }
    public void setGratisDesde(BigDecimal gratisDesde) { this.gratisDesde = gratisDesde; }
    public BigDecimal getRecargo() { return recargo; }
    public void setRecargo(BigDecimal recargo) { this.recargo = recargo; }
    public Boolean getRequiereCotizacion() { return requiereCotizacion; }
    public void setRequiereCotizacion(Boolean requiereCotizacion) { this.requiereCotizacion = requiereCotizacion; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }
}
