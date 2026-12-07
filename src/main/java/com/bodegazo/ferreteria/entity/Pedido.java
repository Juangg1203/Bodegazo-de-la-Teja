package com.bodegazo.ferreteria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Compra en línea de un cliente. Los productos, cantidades y precios viven en
 * la cotización asociada (detalle_cotizaciones), así no se duplican; cuando se
 * paga, esa cotización se convierte en venta y descuenta el inventario, igual
 * que en el resto del sistema.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    // ---- Estados del pedido (seguimiento) ----
    public static final String RECIBIDO = "RECIBIDO";
    public static final String PAGO_PENDIENTE = "PAGO_PENDIENTE";
    public static final String PAGO_VERIFICADO = "PAGO_VERIFICADO";
    public static final String CONFIRMADO = "CONFIRMADO";
    public static final String EN_PREPARACION = "EN_PREPARACION";
    public static final String PREPARADO = "PREPARADO";
    public static final String ASIGNADO_RUTA = "ASIGNADO_RUTA";
    public static final String EN_CAMINO = "EN_CAMINO";
    public static final String ENTREGADO = "ENTREGADO";
    public static final String CANCELADO = "CANCELADO";

    public static final List<String> ESTADOS = List.of(RECIBIDO, PAGO_PENDIENTE, PAGO_VERIFICADO, CONFIRMADO,
            EN_PREPARACION, PREPARADO, ASIGNADO_RUTA, EN_CAMINO, ENTREGADO, CANCELADO);

    public static final Map<String, String> NOMBRE_ESTADO = Map.of(
            RECIBIDO, "Pedido recibido",
            PAGO_PENDIENTE, "Pago pendiente",
            PAGO_VERIFICADO, "Pago verificado",
            CONFIRMADO, "Pedido confirmado",
            EN_PREPARACION, "En preparación",
            PREPARADO, "Preparado para despacho",
            ASIGNADO_RUTA, "Asignado a una ruta",
            EN_CAMINO, "En camino",
            ENTREGADO, "Entregado",
            CANCELADO, "Cancelado");

    // ---- Estado del pago ----
    public static final String PAGO_PENDIENTE_ESTADO = "PENDIENTE";
    public static final String PAGO_PAGADO = "PAGADO";
    /** El administrador autorizó cobrar al entregar. */
    public static final String PAGO_CONTRA_ENTREGA = "CONTRA_ENTREGA";
    /** Se canceló un pedido que ya estaba pagado: la bodega debe devolver el dinero. */
    public static final String PAGO_DEVOLUCION = "DEVOLUCION_PENDIENTE";

    public static final List<String> ESTADOS_PAGO = List.of(PAGO_PENDIENTE_ESTADO, PAGO_PAGADO, PAGO_CONTRA_ENTREGA, PAGO_DEVOLUCION);

    public static final Map<String, String> NOMBRE_ESTADO_PAGO = Map.of(
            PAGO_PENDIENTE_ESTADO, "Pendiente",
            PAGO_PAGADO, "Pagado",
            PAGO_CONTRA_ENTREGA, "Contra entrega",
            PAGO_DEVOLUCION, "Devolución pendiente");

    // ---- Método de pago elegido ----
    public static final String METODO_WOMPI = "WOMPI";
    public static final String METODO_BODEGA = "BODEGA";

    // ---- Entrega ----
    public static final String ENTREGA_DOMICILIO = "DOMICILIO";
    public static final String ENTREGA_RECOGER = "RECOGER";

    // ---- Estado del domicilio ----
    public static final String DOMI_NO_APLICA = "NO_APLICA";
    public static final String DOMI_CALCULADO = "CALCULADO";
    public static final String DOMI_PENDIENTE = "PENDIENTE_COTIZACION";
    public static final String DOMI_COTIZADO = "COTIZADO";
    public static final String DOMI_ACEPTADO = "ACEPTADO";

    public static final Map<String, String> NOMBRE_ESTADO_DOMICILIO = Map.of(
            DOMI_NO_APLICA, "Recoge en bodega",
            DOMI_CALCULADO, "Calculado automáticamente",
            DOMI_PENDIENTE, "Pendiente de cotización",
            DOMI_COTIZADO, "Cotizado, falta que el cliente acepte",
            DOMI_ACEPTADO, "Confirmado");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cotizacion_id", nullable = false, unique = true)
    private Cotizacion cotizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "direccion_id")
    private DireccionEntrega direccion;

    @Column(name = "venta_id")
    private Long ventaId;

    @Column(nullable = false, length = 30)
    private String estado = RECIBIDO;

    @Column(name = "estado_pago", nullable = false, length = 30)
    private String estadoPago = PAGO_PENDIENTE_ESTADO;

    @Column(name = "metodo_pago", length = 20)
    private String metodoPago;

    /** Cómo pagó realmente (EFECTIVO, TRANSFERENCIA, WOMPI...). */
    @Column(name = "medio_pago_registrado", length = 30)
    private String medioPagoRegistrado;

    @Column(name = "tipo_entrega", nullable = false, length = 20)
    private String tipoEntrega = ENTREGA_DOMICILIO;

    @Column(name = "estado_domicilio", nullable = false, length = 30)
    private String estadoDomicilio = DOMI_NO_APLICA;

    @Column(name = "costo_domicilio", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoDomicilio = BigDecimal.ZERO;

    /** Explicación del cálculo (zona, vehículo, distancia, peso) o motivo de la cotización manual. */
    @Column(name = "detalle_domicilio", length = 500)
    private String detalleDomicilio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zona_id")
    private ZonaDomicilio zona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehiculo_sugerido_id")
    private Vehiculo vehiculoSugerido;

    @Column(name = "peso_total_kg", precision = 12, scale = 2)
    private BigDecimal pesoTotalKg;

    @Column(name = "volumen_total_m3", precision = 12, scale = 3)
    private BigDecimal volumenTotalM3;

    @Column(name = "distancia_km", precision = 8, scale = 2)
    private BigDecimal distanciaKm;

    @Column(name = "subtotal_productos", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalProductos;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "nota_bodega", length = 500)
    private String notaBodega;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion = OffsetDateTime.now();

    @Column(name = "fecha_actualizacion", nullable = false)
    private OffsetDateTime fechaActualizacion = OffsetDateTime.now();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha ASC, id ASC")
    private List<PedidoHistorial> historial = new ArrayList<>();

    public Pedido() {
    }

    public String getNumero() {
        return id == null ? "" : String.format("PED-%05d", id);
    }

    public String getEstadoTexto() { return NOMBRE_ESTADO.getOrDefault(estado, estado); }
    public String getEstadoPagoTexto() { return NOMBRE_ESTADO_PAGO.getOrDefault(estadoPago, estadoPago); }
    public String getEstadoDomicilioTexto() { return NOMBRE_ESTADO_DOMICILIO.getOrDefault(estadoDomicilio, estadoDomicilio); }

    public String getMetodoPagoTexto() {
        if (METODO_WOMPI.equals(metodoPago)) return "Por Internet (Wompi)";
        if (METODO_BODEGA.equals(metodoPago)) return "Por WhatsApp (Nequi, consignación o en la bodega)";
        return "Sin elegir";
    }

    public boolean isRecogeEnBodega() { return ENTREGA_RECOGER.equals(tipoEntrega); }
    public boolean isCancelado() { return CANCELADO.equals(estado); }
    public boolean isPagado() { return PAGO_PAGADO.equals(estadoPago); }

    /** El domicilio ya tiene un valor definitivo (o no aplica). */
    public boolean isDomicilioResuelto() {
        return DOMI_NO_APLICA.equals(estadoDomicilio) || DOMI_CALCULADO.equals(estadoDomicilio)
                || DOMI_ACEPTADO.equals(estadoDomicilio);
    }

    /** Se puede pagar: domicilio resuelto, pago pendiente y pedido activo. */
    public boolean isPagable() {
        return !isCancelado() && isDomicilioResuelto() && PAGO_PENDIENTE_ESTADO.equals(estadoPago)
                && (RECIBIDO.equals(estado) || PAGO_PENDIENTE.equals(estado));
    }

    /** Pago verificado o contra entrega autorizada: ya se puede preparar y despachar. */
    public boolean isPuedeDespacharse() {
        return PAGO_PAGADO.equals(estadoPago) || PAGO_CONTRA_ENTREGA.equals(estadoPago);
    }

    public String getFechaTexto() {
        return fechaCreacion == null ? "" : fechaCreacion
                .atZoneSameInstant(java.time.ZoneId.of("America/Bogota"))
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy h:mm a", new java.util.Locale("es", "CO")));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cotizacion getCotizacion() { return cotizacion; }
    public void setCotizacion(Cotizacion cotizacion) { this.cotizacion = cotizacion; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public DireccionEntrega getDireccion() { return direccion; }
    public void setDireccion(DireccionEntrega direccion) { this.direccion = direccion; }
    public Long getVentaId() { return ventaId; }
    public void setVentaId(Long ventaId) { this.ventaId = ventaId; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getEstadoPago() { return estadoPago; }
    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getMedioPagoRegistrado() { return medioPagoRegistrado; }
    public void setMedioPagoRegistrado(String medioPagoRegistrado) { this.medioPagoRegistrado = medioPagoRegistrado; }
    public String getTipoEntrega() { return tipoEntrega; }
    public void setTipoEntrega(String tipoEntrega) { this.tipoEntrega = tipoEntrega; }
    public String getEstadoDomicilio() { return estadoDomicilio; }
    public void setEstadoDomicilio(String estadoDomicilio) { this.estadoDomicilio = estadoDomicilio; }
    public BigDecimal getCostoDomicilio() { return costoDomicilio; }
    public void setCostoDomicilio(BigDecimal costoDomicilio) { this.costoDomicilio = costoDomicilio; }
    public String getDetalleDomicilio() { return detalleDomicilio; }
    public void setDetalleDomicilio(String detalleDomicilio) { this.detalleDomicilio = detalleDomicilio; }
    public ZonaDomicilio getZona() { return zona; }
    public void setZona(ZonaDomicilio zona) { this.zona = zona; }
    public Vehiculo getVehiculoSugerido() { return vehiculoSugerido; }
    public void setVehiculoSugerido(Vehiculo vehiculoSugerido) { this.vehiculoSugerido = vehiculoSugerido; }
    public BigDecimal getPesoTotalKg() { return pesoTotalKg; }
    public void setPesoTotalKg(BigDecimal pesoTotalKg) { this.pesoTotalKg = pesoTotalKg; }
    public BigDecimal getVolumenTotalM3() { return volumenTotalM3; }
    public void setVolumenTotalM3(BigDecimal volumenTotalM3) { this.volumenTotalM3 = volumenTotalM3; }
    public BigDecimal getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(BigDecimal distanciaKm) { this.distanciaKm = distanciaKm; }
    public BigDecimal getSubtotalProductos() { return subtotalProductos; }
    public void setSubtotalProductos(BigDecimal subtotalProductos) { this.subtotalProductos = subtotalProductos; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getNotaBodega() { return notaBodega; }
    public void setNotaBodega(String notaBodega) { this.notaBodega = notaBodega; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(OffsetDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public OffsetDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(OffsetDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
    public List<PedidoHistorial> getHistorial() { return historial; }
    public void setHistorial(List<PedidoHistorial> historial) { this.historial = historial; }
}
