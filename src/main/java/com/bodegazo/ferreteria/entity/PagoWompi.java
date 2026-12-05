package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

/**
 * Un intento de pago en línea de una cotización a través de Wompi.
 * Se crea cuando el cliente pulsa "Pagar con Wompi" y se actualiza
 * cuando Wompi avisa el resultado (evento) o el cliente regresa.
 */
@Entity
@Table(name = "pagos_wompi")
public class PagoWompi {

    public static final String PENDIENTE = "PENDING";
    public static final String APROBADO = "APPROVED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cotizacion_id", nullable = false)
    private Long cotizacionId;

    /** Pedido de la tienda en línea al que pertenece este pago (vacío en pagos de cotizaciones sueltas). */
    @Column(name = "pedido_id")
    private Long pedidoId;

    @Column(nullable = false, unique = true, length = 60)
    private String referencia;

    @Column(name = "monto_centavos", nullable = false)
    private Long montoCentavos;

    /** Parte del monto que corresponde a la comisión de Wompi (la paga el cliente). */
    @Column(name = "comision_centavos", nullable = false)
    private Long comisionCentavos = 0L;

    /** PENDING, APPROVED, DECLINED, VOIDED, ERROR (estados de Wompi). */
    @Column(nullable = false, length = 20)
    private String estado = PENDIENTE;

    @Column(name = "transaccion_id", length = 60)
    private String transaccionId;

    @Column(name = "metodo", length = 30)
    private String metodo;

    @Column(name = "venta_id")
    private Long ventaId;

    /** Nota interna cuando algo no cuadra (monto distinto, cotización ya cerrada...). */
    @Column(length = 255)
    private String observacion;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion = OffsetDateTime.now();

    @Column(name = "fecha_actualizacion", nullable = false)
    private OffsetDateTime fechaActualizacion = OffsetDateTime.now();

    public PagoWompi() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCotizacionId() { return cotizacionId; }
    public void setCotizacionId(Long cotizacionId) { this.cotizacionId = cotizacionId; }

    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public Long getMontoCentavos() { return montoCentavos; }
    public void setMontoCentavos(Long montoCentavos) { this.montoCentavos = montoCentavos; }

    public Long getComisionCentavos() { return comisionCentavos; }
    public void setComisionCentavos(Long comisionCentavos) { this.comisionCentavos = comisionCentavos; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getTransaccionId() { return transaccionId; }
    public void setTransaccionId(String transaccionId) { this.transaccionId = transaccionId; }

    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }

    public Long getVentaId() { return ventaId; }
    public void setVentaId(Long ventaId) { this.ventaId = ventaId; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(OffsetDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public OffsetDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(OffsetDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
