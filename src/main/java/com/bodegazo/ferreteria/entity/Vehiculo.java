package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Vehículo de reparto con su capacidad y su tarifa. */
@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** MOTO, CARRO, CAMIONETA, CAMION u otro. */
    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(length = 15)
    private String placa;

    @Column(name = "capacidad_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal capacidadKg;

    @Column(name = "capacidad_m3", nullable = false, precision = 10, scale = 3)
    private BigDecimal capacidadM3;

    /** Largo máximo de material que puede llevar (las tejas miden hasta 5,9 m). */
    @Column(name = "largo_max_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal largoMaxM;

    @Column(name = "tarifa_base", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifaBase = BigDecimal.ZERO;

    @Column(name = "costo_por_km", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoPorKm = BigDecimal.ZERO;

    /** Disponible para domicilios (se apaga si está en taller, prestado...). */
    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(nullable = false)
    private Boolean activo = true;

    public Vehiculo() {
    }

    public String getEtiqueta() {
        return nombre + (placa != null && !placa.isBlank() ? " (" + placa + ")" : "");
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public BigDecimal getCapacidadKg() { return capacidadKg; }
    public void setCapacidadKg(BigDecimal capacidadKg) { this.capacidadKg = capacidadKg; }
    public BigDecimal getCapacidadM3() { return capacidadM3; }
    public void setCapacidadM3(BigDecimal capacidadM3) { this.capacidadM3 = capacidadM3; }
    public BigDecimal getLargoMaxM() { return largoMaxM; }
    public void setLargoMaxM(BigDecimal largoMaxM) { this.largoMaxM = largoMaxM; }
    public BigDecimal getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(BigDecimal tarifaBase) { this.tarifaBase = tarifaBase; }
    public BigDecimal getCostoPorKm() { return costoPorKm; }
    public void setCostoPorKm(BigDecimal costoPorKm) { this.costoPorKm = costoPorKm; }
    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
