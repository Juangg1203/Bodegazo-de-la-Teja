package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.Map;

/** Un pedido dentro de una ruta, con su orden de visita y su estado. */
@Entity
@Table(name = "entregas")
public class Entrega {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_CAMINO = "EN_CAMINO";
    public static final String ENTREGADA = "ENTREGADA";
    public static final String NO_ENTREGADA = "NO_ENTREGADA";

    public static final Map<String, String> NOMBRE_ESTADO = Map.of(
            PENDIENTE, "Por salir", EN_CAMINO, "En camino", ENTREGADA, "Entregada", NO_ENTREGADA, "No se pudo entregar");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ruta_id", nullable = false)
    private Ruta ruta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false)
    private Integer orden = 1;

    @Column(nullable = false, length = 20)
    private String estado = PENDIENTE;

    @Column(name = "fecha_entrega")
    private OffsetDateTime fechaEntrega;

    @Column(length = 500)
    private String nota;

    public Entrega() {
    }

    public String getEstadoTexto() { return NOMBRE_ESTADO.getOrDefault(estado, estado); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Ruta getRuta() { return ruta; }
    public void setRuta(Ruta ruta) { this.ruta = ruta; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public OffsetDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(OffsetDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
}
