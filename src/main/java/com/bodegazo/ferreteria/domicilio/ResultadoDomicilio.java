package com.bodegazo.ferreteria.domicilio;

import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.entity.Vehiculo;
import com.bodegazo.ferreteria.entity.ZonaDomicilio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Resultado del cálculo del domicilio de un pedido. */
public class ResultadoDomicilio {

    private String estado;                 // Pedido.DOMI_NO_APLICA / DOMI_CALCULADO / DOMI_PENDIENTE
    private BigDecimal costo = BigDecimal.ZERO;
    private ZonaDomicilio zona;
    private Vehiculo vehiculo;
    private BigDecimal pesoKg;
    private BigDecimal volumenM3;
    private BigDecimal largoMaxM;
    private BigDecimal unidades;
    private BigDecimal distanciaKm;
    /** Por qué requiere cotización manual (texto para la bodega y el cliente). */
    private final List<String> motivos = new ArrayList<>();
    /** Cómo se calculó (texto corto para la bodega). */
    private String detalle;
    /** El cálculo se mejora si el cliente marca su ubicación en el mapa. */
    private boolean faltaUbicacion;

    public boolean isCalculado() { return Pedido.DOMI_CALCULADO.equals(estado); }
    public boolean isPendiente() { return Pedido.DOMI_PENDIENTE.equals(estado); }
    public boolean isNoAplica() { return Pedido.DOMI_NO_APLICA.equals(estado); }

    public String getMotivosTexto() { return String.join("; ", motivos); }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public ZonaDomicilio getZona() { return zona; }
    public void setZona(ZonaDomicilio zona) { this.zona = zona; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public BigDecimal getVolumenM3() { return volumenM3; }
    public void setVolumenM3(BigDecimal volumenM3) { this.volumenM3 = volumenM3; }
    public BigDecimal getLargoMaxM() { return largoMaxM; }
    public void setLargoMaxM(BigDecimal largoMaxM) { this.largoMaxM = largoMaxM; }
    public BigDecimal getUnidades() { return unidades; }
    public void setUnidades(BigDecimal unidades) { this.unidades = unidades; }
    public BigDecimal getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(BigDecimal distanciaKm) { this.distanciaKm = distanciaKm; }
    public List<String> getMotivos() { return motivos; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public boolean isFaltaUbicacion() { return faltaUbicacion; }
    public void setFaltaUbicacion(boolean faltaUbicacion) { this.faltaUbicacion = faltaUbicacion; }
}
