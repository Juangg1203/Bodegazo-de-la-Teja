package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Solicitud de cotización manual del transporte de un pedido. */
@Entity
@Table(name = "cotizaciones_domicilio")
public class CotizacionDomicilio {

    public static final String SOLICITADA = "SOLICITADA";
    public static final String COTIZADA = "COTIZADA";
    public static final String ACEPTADA = "ACEPTADA";
    public static final String RECHAZADA = "RECHAZADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 20)
    private String estado = SOLICITADA;

    @Column(name = "nota_bodega", length = 500)
    private String notaBodega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehiculo_id")
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "fecha_solicitud", nullable = false)
    private OffsetDateTime fechaSolicitud = OffsetDateTime.now();

    @Column(name = "fecha_respuesta")
    private OffsetDateTime fechaRespuesta;

    @Column(name = "fecha_decision")
    private OffsetDateTime fechaDecision;

    public CotizacionDomicilio() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getNotaBodega() { return notaBodega; }
    public void setNotaBodega(String notaBodega) { this.notaBodega = notaBodega; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public OffsetDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(OffsetDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public OffsetDateTime getFechaRespuesta() { return fechaRespuesta; }
    public void setFechaRespuesta(OffsetDateTime fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }
    public OffsetDateTime getFechaDecision() { return fechaDecision; }
    public void setFechaDecision(OffsetDateTime fechaDecision) { this.fechaDecision = fechaDecision; }
}
