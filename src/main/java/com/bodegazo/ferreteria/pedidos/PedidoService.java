package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.config.WompiProperties;
import com.bodegazo.ferreteria.domicilio.DomicilioService;
import com.bodegazo.ferreteria.domicilio.ResultadoDomicilio;
import com.bodegazo.ferreteria.dto.ItemCarritoDTO;
import com.bodegazo.ferreteria.entity.*;
import com.bodegazo.ferreteria.exception.RecursoNoEncontradoException;
import com.bodegazo.ferreteria.repository.*;
import com.bodegazo.ferreteria.service.CotizacionService;
import com.bodegazo.ferreteria.service.PagoWompiService;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Corazón de la tienda en línea: crea pedidos desde el carrito, maneja el
 * domicilio (automático o cotizado), los pagos (Wompi o en la bodega) y el
 * seguimiento de estados con su historial y avisos.
 */
@Service
public class PedidoService {

    public static final ZoneId ZONA = ZoneId.of("America/Bogota");

    /** Estados en los que el pedido ya va hacia despacho (exigen pago verificado o contra entrega). */
    private static final Set<String> ESTADOS_DE_DESPACHO = Set.of(Pedido.CONFIRMADO, Pedido.EN_PREPARACION,
            Pedido.PREPARADO, Pedido.ASIGNADO_RUTA, Pedido.EN_CAMINO, Pedido.ENTREGADO);

    /** Cambios que el administrador puede hacer a mano desde el pedido (las rutas hacen el resto). */
    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            Pedido.PAGO_VERIFICADO, Set.of(Pedido.CONFIRMADO, Pedido.EN_PREPARACION),
            Pedido.CONFIRMADO, Set.of(Pedido.EN_PREPARACION),
            Pedido.EN_PREPARACION, Set.of(Pedido.PREPARADO),
            Pedido.PREPARADO, Set.of(Pedido.ENTREGADO, Pedido.EN_PREPARACION),
            Pedido.EN_CAMINO, Set.of(Pedido.ENTREGADO));

    private final PedidoRepository pedidoRepository;
    private final PedidoHistorialRepository historialRepository;
    private final DireccionEntregaRepository direccionRepository;
    private final CotizacionDomicilioRepository cotizacionDomicilioRepository;
    private final CotizacionRepository cotizacionRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final VentaRepository ventaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final EntregaRepository entregaRepository;
    private final CotizacionService cotizacionService;
    private final PagoWompiService pagoWompiService;
    private final DomicilioService domicilioService;
    private final NotificacionService notificaciones;
    private final WompiProperties wompi;

    public PedidoService(PedidoRepository pedidoRepository, PedidoHistorialRepository historialRepository,
                         DireccionEntregaRepository direccionRepository,
                         CotizacionDomicilioRepository cotizacionDomicilioRepository,
                         CotizacionRepository cotizacionRepository, InventarioRepository inventarioRepository,
                         MovimientoInventarioRepository movimientoRepository, VentaRepository ventaRepository,
                         VehiculoRepository vehiculoRepository, UsuarioRepository usuarioRepository,
                         ClienteRepository clienteRepository, ProductoRepository productoRepository,
                         AuditoriaRepository auditoriaRepository, EntregaRepository entregaRepository,
                         CotizacionService cotizacionService, PagoWompiService pagoWompiService,
                         DomicilioService domicilioService, NotificacionService notificaciones,
                         WompiProperties wompi) {
        this.pedidoRepository = pedidoRepository;
        this.historialRepository = historialRepository;
        this.direccionRepository = direccionRepository;
        this.cotizacionDomicilioRepository = cotizacionDomicilioRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.ventaRepository = ventaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.entregaRepository = entregaRepository;
        this.cotizacionService = cotizacionService;
        this.pagoWompiService = pagoWompiService;
        this.domicilioService = domicilioService;
        this.notificaciones = notificaciones;
        this.wompi = wompi;
    }

    // =====================================================================
    // Compra
    // =====================================================================

    /** Calcula el domicilio de lo que hay en el carrito con los datos escritos. */
    @Transactional(readOnly = true)
    public ResultadoDomicilio cotizarDomicilio(List<ItemCarritoDTO> carrito, DatosEntregaForm datos) {
        return domicilioService.calcular(solicitud(carrito, datos));
    }

    /**
     * Lista de productos sin inventario suficiente (vacía si todo está disponible).
     * Los productos sin registro de inventario no se controlan, igual que en el resto del sistema.
     */
    @Transactional(readOnly = true)
    public List<String> faltantes(List<ItemCarritoDTO> carrito) {
        List<String> faltan = new ArrayList<>();
        for (ItemCarritoDTO item : carrito) {
            inventarioRepository.findByProductoId(item.getProductoId()).ifPresent(inv -> {
                if (inv.getStockActual().compareTo(item.getCantidad()) < 0) {
                    faltan.add(item.getNombre() + " (pediste " + num(item.getCantidad()) + ", hay "
                            + num(inv.getStockActual().max(BigDecimal.ZERO)) + ")");
                }
            });
        }
        return faltan;
    }

    /**
     * Crea el pedido. El domicilio se vuelve a calcular aquí (nunca se confía en
     * lo que mande el navegador). metodoPago puede ser null si el domicilio queda
     * pendiente de cotización: el cliente elige cómo pagar cuando lo acepte.
     */
    @Transactional
    public Pedido crear(Long usuarioId, Long clienteId, List<ItemCarritoDTO> carrito, DatosEntregaForm datos,
                        String metodoPago) {
        if (carrito.isEmpty()) {
            throw new IllegalStateException("Tu carrito está vacío.");
        }
        List<String> faltan = faltantes(carrito);
        if (!faltan.isEmpty()) {
            throw new IllegalStateException("No hay inventario suficiente de: " + String.join("; ", faltan)
                    + ". Ajusta las cantidades o escríbenos por WhatsApp.");
        }
        ResultadoDomicilio domi = domicilioService.calcular(solicitud(carrito, datos));

        Long cotizacionId = cotizacionService.crear(clienteId, usuarioId, carrito);
        Cotizacion cotizacion = cotizacionRepository.getReferenceById(cotizacionId);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        DireccionEntrega dir = new DireccionEntrega();
        dir.setCliente(cliente);
        dir.setNombreContacto(datos.getNombreCompleto().trim());
        dir.setCelular(datos.getCelular().trim());
        dir.setCorreo(datos.getCorreo().trim());
        dir.setDepartamento(limpio(datos.getDepartamento()));
        dir.setCiudad(limpio(datos.getCiudad()));
        dir.setBarrio(limpio(datos.getBarrio()));
        dir.setDireccion(limpio(datos.getDireccion()));
        dir.setComplemento(limpio(datos.getComplemento()));
        dir.setIndicaciones(limpio(datos.getIndicaciones()));
        if (datos.isDomicilio()) {
            dir.setLatitud(datos.getLatitud());
            dir.setLongitud(datos.getLongitud());
        }
        direccionRepository.save(dir);

        BigDecimal subtotal = carrito.stream()
                .map(i -> productoRepository.findById(i.getProductoId()).map(Producto::getPrecioVenta)
                        .orElse(BigDecimal.ZERO).multiply(i.getCantidad()))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

        Pedido p = new Pedido();
        p.setCotizacion(cotizacion);
        p.setCliente(cliente);
        p.setDireccion(dir);
        p.setTipoEntrega(datos.isDomicilio() ? Pedido.ENTREGA_DOMICILIO : Pedido.ENTREGA_RECOGER);
        p.setEstadoDomicilio(domi.getEstado());
        p.setCostoDomicilio(domi.getCosto());
        p.setDetalleDomicilio(recortar(domi.getDetalle(), 500));
        p.setZona(domi.getZona());
        p.setVehiculoSugerido(domi.getVehiculo());
        p.setPesoTotalKg(domi.getPesoKg());
        p.setVolumenTotalM3(domi.getVolumenM3());
        p.setDistanciaKm(domi.getDistanciaKm());
        p.setSubtotalProductos(subtotal);
        p.setTotal(subtotal.add(domi.getCosto()));
        if (!domi.isPendiente() && (Pedido.METODO_WOMPI.equals(metodoPago) || Pedido.METODO_BODEGA.equals(metodoPago))) {
            p.setMetodoPago(metodoPago);
        }
        pedidoRepository.save(p);
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        historial(p, null, Pedido.RECIBIDO, usuario, "Pedido creado desde la tienda en línea.");

        notificaciones.alCliente(p, "PEDIDO_RECIBIDO", "Recibimos tu pedido " + p.getNumero(),
                "Tu pedido por " + pesos(p.getTotal()) + " quedó registrado. Puedes seguirlo en Mis pedidos.");
        notificaciones.alPersonal(p, "NUEVO_PEDIDO", "Nuevo pedido " + p.getNumero(),
                cliente.getNombre() + " " + cliente.getApellido() + " · " + pesos(p.getTotal())
                        + (p.isRecogeEnBodega() ? " · recoge en bodega" : " · domicilio a " + dir.getDireccionCompleta()));

        if (domi.isPendiente()) {
            CotizacionDomicilio cd = new CotizacionDomicilio();
            cd.setPedido(p);
            cd.setMotivo(recortar(domi.getMotivosTexto(), 500));
            cotizacionDomicilioRepository.save(cd);
            notificaciones.alCliente(p, "DOMICILIO_PENDIENTE", "Domicilio pendiente de cotización",
                    "Tu pedido requiere una cotización especial de transporte. La bodega revisará la dirección y los "
                            + "materiales para confirmar el costo del domicilio.");
            notificaciones.alPersonal(p, "COTIZAR_DOMICILIO", "Cotizar domicilio de " + p.getNumero(),
                    "Motivo: " + domi.getMotivosTexto());
        } else if (p.getMetodoPago() != null) {
            cambiar(p, Pedido.PAGO_PENDIENTE, usuario, Pedido.METODO_BODEGA.equals(p.getMetodoPago())
                    ? "El cliente compra por WhatsApp: envía la remisión y paga por Nequi, consignación o en la bodega." : "El cliente compra por Internet y paga en línea con Wompi.");
        }
        return p;
    }

    private DomicilioService.Solicitud solicitud(List<ItemCarritoDTO> carrito, DatosEntregaForm d) {
        Map<Long, BigDecimal> cantidades = new LinkedHashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarritoDTO i : carrito) {
            cantidades.merge(i.getProductoId(), i.getCantidad(), BigDecimal::add);
            subtotal = subtotal.add(i.getSubtotal());
        }
        return new DomicilioService.Solicitud(d.isDomicilio() ? Pedido.ENTREGA_DOMICILIO : Pedido.ENTREGA_RECOGER,
                d.getCiudad(), d.getBarrio(), d.getLatitud(), d.getLongitud(), cantidades, subtotal);
    }

    // =====================================================================
    // Consulta
    // =====================================================================

    /** Pedido con todo cargado para mostrarlo (productos, dirección, historial). */
    @Transactional(readOnly = true)
    public Pedido detalle(Long id) {
        Pedido p = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + id));
        inicializar(p);
        return p;
    }

    @Transactional(readOnly = true)
    public boolean esDelUsuario(Long pedidoId, Long usuarioId) {
        return pedidoRepository.findById(pedidoId)
                .map(p -> p.getCliente().getUsuario() != null && p.getCliente().getUsuario().getId().equals(usuarioId))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<Pedido> delCliente(Long clienteId) {
        List<Pedido> lista = pedidoRepository.findByClienteIdOrderByFechaCreacionDesc(clienteId);
        lista.forEach(this::inicializar);
        return lista;
    }

    /** Filtros de "Gestión de pedidos". */
    @Transactional(readOnly = true)
    public List<Pedido> buscar(LocalDate desde, LocalDate hasta, String cliente, String estadoPago, String estado) {
        Specification<Pedido> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (desde != null) ps.add(cb.greaterThanOrEqualTo(root.get("fechaCreacion"), desde.atStartOfDay(ZONA).toOffsetDateTime()));
            if (hasta != null) ps.add(cb.lessThan(root.get("fechaCreacion"), hasta.plusDays(1).atStartOfDay(ZONA).toOffsetDateTime()));
            if (estadoPago != null && !estadoPago.isBlank()) ps.add(cb.equal(root.get("estadoPago"), estadoPago));
            if (estado != null && !estado.isBlank()) ps.add(cb.equal(root.get("estado"), estado));
            if (cliente != null && !cliente.isBlank()) {
                var c = root.join("cliente", JoinType.INNER);
                var d = root.join("direccion", JoinType.LEFT);
                String like = "%" + cliente.trim().toLowerCase(Locale.ROOT) + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(cb.concat(cb.concat(c.get("nombre"), " "), c.get("apellido"))), like),
                        cb.like(cb.lower(cb.coalesce(c.get("telefono"), "")), like),
                        cb.like(cb.lower(cb.coalesce(d.get("nombreContacto"), "")), like),
                        cb.like(cb.lower(cb.coalesce(d.get("celular"), "")), like)));
            }
            query.orderBy(cb.desc(root.get("fechaCreacion")));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        List<Pedido> lista = pedidoRepository.findAll(spec);
        lista.forEach(this::inicializar);
        return lista;
    }

    @Transactional(readOnly = true)
    public List<Pedido> pendientesDeDespacho() {
        List<Pedido> lista = pedidoRepository.findByEstadoInOrderByFechaCreacionAsc(List.of(Pedido.PREPARADO)).stream()
                .filter(p -> !p.isRecogeEnBodega()).toList();
        lista.forEach(this::inicializar);
        return lista;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> contadores() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("porCotizar", pedidoRepository.countByEstadoDomicilio(Pedido.DOMI_PENDIENTE));
        m.put("porPagar", pedidoRepository.countByEstadoIn(List.of(Pedido.PAGO_PENDIENTE)));
        m.put("porPreparar", pedidoRepository.countByEstadoIn(List.of(Pedido.PAGO_VERIFICADO, Pedido.CONFIRMADO, Pedido.EN_PREPARACION)));
        m.put("porDespachar", pedidoRepository.countByEstadoIn(List.of(Pedido.PREPARADO)));
        m.put("enCamino", pedidoRepository.countByEstadoIn(List.of(Pedido.ASIGNADO_RUTA, Pedido.EN_CAMINO)));
        return m;
    }

    @Transactional(readOnly = true)
    public List<CotizacionDomicilio> cotizacionesDomicilio(Long pedidoId) {
        List<CotizacionDomicilio> l = cotizacionDomicilioRepository.findByPedidoIdOrderByFechaSolicitudAsc(pedidoId);
        l.forEach(c -> { if (c.getVehiculo() != null) Hibernate.initialize(c.getVehiculo()); });
        return l;
    }

    @Transactional(readOnly = true)
    public Optional<Entrega> entregaActual(Long pedidoId) {
        Optional<Entrega> e = entregaRepository.findFirstByPedidoIdOrderByIdDesc(pedidoId);
        e.ifPresent(x -> {
            Hibernate.initialize(x.getRuta());
            Hibernate.initialize(x.getRuta().getConductor());
            Hibernate.initialize(x.getRuta().getVehiculo());
        });
        return e;
    }

    void inicializar(Pedido p) {
        Hibernate.initialize(p.getCliente());
        if (p.getCliente().getUsuario() != null) Hibernate.initialize(p.getCliente().getUsuario());
        if (p.getDireccion() != null) Hibernate.initialize(p.getDireccion());
        if (p.getZona() != null) Hibernate.initialize(p.getZona());
        if (p.getVehiculoSugerido() != null) Hibernate.initialize(p.getVehiculoSugerido());
        Hibernate.initialize(p.getCotizacion());
        for (DetalleCotizacion d : p.getCotizacion().getDetalles()) {
            Hibernate.initialize(d.getProducto());
        }
        for (PedidoHistorial h : p.getHistorial()) {
            if (h.getUsuario() != null) Hibernate.initialize(h.getUsuario());
        }
    }

    // =====================================================================
    // Totales para pagar en línea (comisión de Wompi dentro de cada precio)
    // =====================================================================

    /** Renglones con precio en línea: productos y, si aplica, el domicilio. */
    public record RenglonEnLinea(String nombre, BigDecimal cantidad, BigDecimal precio, BigDecimal subtotal) {
        public String getNombre() { return nombre; }
        public BigDecimal getCantidad() { return cantidad; }
        public BigDecimal getPrecio() { return precio; }
        public BigDecimal getSubtotal() { return subtotal; }
    }

    /** Lo mismo que se le cobra en Wompi, renglón por renglón. */
    public List<RenglonEnLinea> renglonesEnLinea(List<String> nombres, List<BigDecimal> precios,
                                                 List<BigDecimal> cantidades, BigDecimal costoDomicilio) {
        List<String> n = new ArrayList<>(nombres);
        List<BigDecimal> p = new ArrayList<>(precios);
        List<BigDecimal> c = new ArrayList<>(cantidades);
        if (costoDomicilio != null && costoDomicilio.signum() > 0) {
            n.add("Domicilio");
            p.add(costoDomicilio);
            c.add(BigDecimal.ONE);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < p.size(); i++) total = total.add(p.get(i).multiply(c.get(i)));
        BigDecimal factor = wompi.factorEnLinea(total);
        List<RenglonEnLinea> r = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            BigDecimal precio = WompiProperties.precioEnLinea(p.get(i), factor);
            r.add(new RenglonEnLinea(n.get(i), c.get(i), precio, precio.multiply(c.get(i))));
        }
        return r;
    }

    public List<RenglonEnLinea> renglonesEnLinea(Pedido pedido) {
        List<String> n = new ArrayList<>();
        List<BigDecimal> p = new ArrayList<>();
        List<BigDecimal> c = new ArrayList<>();
        for (DetalleCotizacion d : pedido.getCotizacion().getDetalles()) {
            n.add(d.getProducto().getNombre());
            p.add(d.getPrecioUnitario());
            c.add(d.getCantidad());
        }
        return renglonesEnLinea(n, p, c, pedido.getCostoDomicilio());
    }

    public static BigDecimal sumar(List<RenglonEnLinea> renglones) {
        return renglones.stream().map(RenglonEnLinea::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // =====================================================================
    // Pagos
    // =====================================================================

    /** El cliente va a pagar en línea: registra el intento en Wompi por el total exacto (productos + domicilio). */
    @Transactional
    public PagoWompi iniciarPagoWompi(Long pedidoId, Long usuarioId) {
        Pedido p = bloquear(pedidoId);
        inicializar(p);
        if (!p.isPagable()) {
            throw new IllegalStateException(p.isDomicilioResuelto()
                    ? "Este pedido ya no está pendiente de pago."
                    : "Primero la bodega debe confirmar el valor del domicilio y tú aceptarlo.");
        }
        List<String> faltan = new ArrayList<>();
        for (DetalleCotizacion d : p.getCotizacion().getDetalles()) {
            inventarioRepository.findByProductoId(d.getProducto().getId()).ifPresent(inv -> {
                if (inv.getStockActual().compareTo(d.getCantidad()) < 0) faltan.add(d.getProducto().getNombre());
            });
        }
        if (!faltan.isEmpty()) {
            throw new IllegalStateException("En este momento no hay inventario suficiente de: "
                    + String.join(", ", faltan) + ". Escríbenos por WhatsApp para ayudarte.");
        }
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        p.setMetodoPago(Pedido.METODO_WOMPI);
        if (!Pedido.PAGO_PENDIENTE.equals(p.getEstado())) {
            cambiar(p, Pedido.PAGO_PENDIENTE, usuario, "El cliente eligió pagar en línea con Wompi.");
        }
        BigDecimal enLinea = sumar(renglonesEnLinea(p));
        return pagoWompiService.iniciarPagoPedido(p.getCotizacion().getId(), p.getId(), enLinea, p.getTotal());
    }

    /** El cliente elige pagar directamente en la bodega. */
    @Transactional
    public void elegirPagoEnBodega(Long pedidoId, Long usuarioId) {
        Pedido p = bloquear(pedidoId);
        if (!p.isPagable()) {
            throw new IllegalStateException("Este pedido no está pendiente de pago.");
        }
        p.setMetodoPago(Pedido.METODO_BODEGA);
        cambiar(p, Pedido.PAGO_PENDIENTE, usuarioRepository.getReferenceById(usuarioId), "El cliente compra por WhatsApp (Nequi, consignación o en la bodega).");
        notificaciones.alPersonal(p, "PAGO_EN_BODEGA", p.getNumero() + " compra por WhatsApp",
                "Llegará la remisión por WhatsApp. Registra el pago cuando confirmes el comprobante o el cliente pague: " + pesos(p.getTotal()));
    }

    /**
     * Wompi confirmó el pago (llamado dentro de la misma transacción que bloquea el pago).
     * Devuelve la venta creada, o null si no se pudo aplicar (la nota explica por qué).
     */
    @Transactional
    public Long pagoEnLineaAprobado(Long pedidoId, PagoWompi pago) {
        Pedido p = bloquear(pedidoId);
        if (p.isPagado()) {
            pago.setObservacion("El pedido ya estaba pagado (pago duplicado). Devolver este pago al cliente.");
            notificaciones.alPersonal(p, "PAGO_DUPLICADO", "Pago duplicado en " + p.getNumero(),
                    "Wompi aprobó un segundo pago (" + pago.getReferencia() + "). Hay que devolverlo.");
            return null;
        }
        if (p.isCancelado()) {
            pago.setObservacion("Pago aprobado de un pedido cancelado. Devolver el dinero al cliente.");
            p.setEstadoPago(Pedido.PAGO_DEVOLUCION);
            historial(p, p.getEstado(), p.getEstado(), null, "Wompi aprobó un pago después de cancelar: devolver el dinero.");
            notificaciones.alPersonal(p, "DEVOLVER_PAGO", "Devolver pago de " + p.getNumero(),
                    "El pedido está cancelado y Wompi aprobó el pago " + pago.getReferencia() + ".");
            return null;
        }
        Long ventaId = cotizacionService.aceptarPorPagoEnLinea(p.getCotizacion().getId(), Venta.PAGO_WOMPI);
        if (ventaId == null) {
            pago.setObservacion("Pago aprobado, pero la cotización del pedido ya no estaba pendiente. Revisar a mano.");
            notificaciones.alPersonal(p, "REVISAR_PAGO", "Revisar pago de " + p.getNumero(),
                    "Wompi aprobó el pago, pero el pedido no se pudo marcar solo. Revísalo.");
            return null;
        }
        p.setVentaId(ventaId);
        p.setEstadoPago(Pedido.PAGO_PAGADO);
        p.setMedioPagoRegistrado("WOMPI" + (pago.getMetodo() == null || pago.getMetodo().isBlank() ? "" : " · " + pago.getMetodo()));
        p.setMetodoPago(Pedido.METODO_WOMPI);
        cambiar(p, Pedido.PAGO_VERIFICADO, null, "Wompi confirmó el pago (transacción " + pago.getTransaccionId() + ").");
        notificaciones.alCliente(p, "PAGO_CONFIRMADO", "Pago confirmado",
                "Recibimos tu pago de " + pesos(pago.getMontoCentavos() / 100) + " para el pedido " + p.getNumero() + ".");
        notificaciones.alPersonal(p, "PAGO_CONFIRMADO", "Pago confirmado en " + p.getNumero(),
                "Wompi confirmó " + pesos(pago.getMontoCentavos() / 100) + ". El pedido está listo para preparar.");
        return ventaId;
    }

    /** Wompi aprobó un valor distinto al esperado: no se marca pagado, la bodega lo revisa a mano. */
    @Transactional
    public void avisarPagoConDiferencia(Long pedidoId, PagoWompi pago) {
        Pedido p = bloquear(pedidoId);
        historial(p, p.getEstado(), p.getEstado(), null, "Wompi aprobó un valor distinto al esperado (" + pago.getReferencia()
                + "). Revisar en el panel de Wompi antes de registrar el pago.");
        notificaciones.alPersonal(p, "REVISAR_PAGO", "Revisar pago de " + p.getNumero(),
                "Wompi aprobó un valor distinto al del pedido. Revisa en Wompi y registra el pago a mano si corresponde.");
    }

    /** Wompi informó un pago rechazado, anulado o con error. El pedido sigue esperando pago. */
    @Transactional
    public void pagoEnLineaNoAprobado(Long pedidoId, String estadoWompi) {
        Pedido p = bloquear(pedidoId);
        if (p.isPagado() || p.isCancelado()) return;
        String texto = switch (estadoWompi) {
            case "DECLINED" -> "rechazado";
            case "VOIDED" -> "anulado";
            default -> "con error";
        };
        historial(p, p.getEstado(), p.getEstado(), null, "Wompi informó un pago " + texto + ".");
        notificaciones.alCliente(p, "PAGO_NO_APROBADO", "Tu pago no se completó",
                "El pago del pedido " + p.getNumero() + " quedó " + texto
                        + ". Puedes intentarlo otra vez desde Mis pedidos o pagar en la bodega.");
    }

    /** El administrador registra un pago hecho en persona (efectivo, transferencia, datáfono...). */
    @Transactional
    public void registrarPagoPresencial(Long pedidoId, Long adminId, String medio) {
        Pedido p = bloquear(pedidoId);
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        String medioOk = (medio == null || medio.isBlank()) ? Venta.PAGO_EFECTIVO : medio;
        if (Pedido.PAGO_CONTRA_ENTREGA.equals(p.getEstadoPago())) {
            // La venta ya se generó al autorizar contra entrega; solo falta marcar el cobro.
            p.setEstadoPago(Pedido.PAGO_PAGADO);
            p.setMedioPagoRegistrado(medioOk);
            historial(p, p.getEstado(), p.getEstado(), admin, "Pago contra entrega recibido (" + medioOk + ").");
        } else {
            if (!p.isPagable()) {
                throw new IllegalStateException(p.isDomicilioResuelto()
                        ? "Este pedido no está pendiente de pago."
                        : "El domicilio aún no está confirmado: primero cotízalo y que el cliente lo acepte.");
            }
            Long ventaId = cotizacionService.aceptar(p.getCotizacion().getId(), adminId, medioOk);
            p.setVentaId(ventaId);
            p.setEstadoPago(Pedido.PAGO_PAGADO);
            p.setMedioPagoRegistrado(medioOk);
            if (p.getMetodoPago() == null) p.setMetodoPago(Pedido.METODO_BODEGA);
            cambiar(p, Pedido.PAGO_VERIFICADO, admin, "Pago registrado en la bodega (" + medioOk + ").");
        }
        notificaciones.alCliente(p, "PAGO_CONFIRMADO", "Pago confirmado",
                "Registramos tu pago del pedido " + p.getNumero() + ". ¡Gracias!");
        auditar(admin, "REGISTRAR_PAGO", p, "Pago presencial " + medioOk + " por " + pesos(p.getTotal()));
    }

    /** Autorización expresa del administrador para despachar y cobrar al entregar. */
    @Transactional
    public void autorizarContraEntrega(Long pedidoId, Long adminId, String nota) {
        Pedido p = bloquear(pedidoId);
        if (!p.isPagable()) {
            throw new IllegalStateException("Solo se puede autorizar contra entrega en pedidos con domicilio confirmado y pago pendiente.");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        // La venta se registra ya, para apartar (descontar) el inventario del pedido.
        Long ventaId = cotizacionService.aceptar(p.getCotizacion().getId(), adminId, Venta.PAGO_CONTRAENTREGA);
        p.setVentaId(ventaId);
        p.setEstadoPago(Pedido.PAGO_CONTRA_ENTREGA);
        cambiar(p, Pedido.CONFIRMADO, admin, "Autorizado pago contra entrega." + (nota == null || nota.isBlank() ? "" : " " + nota.trim()));
        notificaciones.alCliente(p, "PEDIDO_CONFIRMADO", "Pedido confirmado",
                "Tu pedido " + p.getNumero() + " fue confirmado. Pagarás " + pesos(p.getTotal()) + " al recibirlo.");
        auditar(admin, "AUTORIZAR_CONTRA_ENTREGA", p, nota);
    }

    // =====================================================================
    // Domicilio cotizado a mano
    // =====================================================================

    @Transactional
    public void cotizarDomicilioManual(Long pedidoId, Long adminId, BigDecimal valor, Long vehiculoId, String nota) {
        Pedido p = bloquear(pedidoId);
        if (!(Pedido.DOMI_PENDIENTE.equals(p.getEstadoDomicilio()) || Pedido.DOMI_COTIZADO.equals(p.getEstadoDomicilio()))
                || p.isCancelado()) {
            throw new IllegalStateException("Este pedido no tiene un domicilio pendiente de cotización.");
        }
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Escribe el valor del domicilio (0 o más).");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        CotizacionDomicilio cd = cotizacionDomicilioRepository.findFirstByPedidoIdOrderByFechaSolicitudDesc(pedidoId)
                .orElseGet(() -> {
                    CotizacionDomicilio n = new CotizacionDomicilio();
                    n.setPedido(p);
                    n.setMotivo("Cotización hecha por la bodega.");
                    return n;
                });
        Vehiculo v = vehiculoId == null ? null : vehiculoRepository.findById(vehiculoId).orElse(null);
        cd.setValor(valor.setScale(2, RoundingMode.HALF_UP));
        cd.setEstado(CotizacionDomicilio.COTIZADA);
        cd.setNotaBodega(recortar(nota, 500));
        cd.setVehiculo(v);
        cd.setUsuario(admin);
        cd.setFechaRespuesta(OffsetDateTime.now());
        cotizacionDomicilioRepository.save(cd);

        p.setCostoDomicilio(cd.getValor());
        p.setTotal(p.getSubtotalProductos().add(cd.getValor()));
        p.setEstadoDomicilio(Pedido.DOMI_COTIZADO);
        if (v != null) p.setVehiculoSugerido(v);
        p.setDetalleDomicilio(recortar("Cotizado por la bodega" + (nota == null || nota.isBlank() ? "." : ": " + nota.trim()), 500));
        historial(p, p.getEstado(), p.getEstado(), admin, "Domicilio cotizado en " + pesos(cd.getValor()) + ".");
        notificaciones.alCliente(p, "DOMICILIO_COTIZADO", "Ya tenemos el valor de tu domicilio",
                "El domicilio del pedido " + p.getNumero() + " cuesta " + pesos(cd.getValor())
                        + ". Entra a Mis pedidos para aceptarlo y pagar.");
        auditar(admin, "COTIZAR_DOMICILIO", p, "Valor " + pesos(cd.getValor()));
    }

    @Transactional
    public void aceptarDomicilio(Long pedidoId, Long usuarioId) {
        Pedido p = bloquear(pedidoId);
        if (!Pedido.DOMI_COTIZADO.equals(p.getEstadoDomicilio()) || p.isCancelado()) {
            throw new IllegalStateException("No hay un valor de domicilio por aceptar.");
        }
        p.setEstadoDomicilio(Pedido.DOMI_ACEPTADO);
        cotizacionDomicilioRepository.findFirstByPedidoIdOrderByFechaSolicitudDesc(pedidoId).ifPresent(cd -> {
            cd.setEstado(CotizacionDomicilio.ACEPTADA);
            cd.setFechaDecision(OffsetDateTime.now());
        });
        historial(p, p.getEstado(), p.getEstado(), usuarioRepository.getReferenceById(usuarioId),
                "El cliente aceptó el domicilio de " + pesos(p.getCostoDomicilio()) + ".");
        notificaciones.alPersonal(p, "DOMICILIO_ACEPTADO", p.getNumero() + ": domicilio aceptado",
                "El cliente aceptó el domicilio. Total: " + pesos(p.getTotal()) + ".");
    }

    /** El cliente prefiere recoger en la bodega (por ejemplo, si no le sirve el valor del domicilio). */
    @Transactional
    public void cambiarARecoger(Long pedidoId, Long usuarioId) {
        Pedido p = bloquear(pedidoId);
        if (p.isCancelado() || !p.getEstadoPago().equals(Pedido.PAGO_PENDIENTE_ESTADO) || p.isRecogeEnBodega()
                || !(Pedido.RECIBIDO.equals(p.getEstado()) || Pedido.PAGO_PENDIENTE.equals(p.getEstado()))) {
            throw new IllegalStateException("Este pedido ya no se puede cambiar a recoger en bodega.");
        }
        cotizacionDomicilioRepository.findFirstByPedidoIdOrderByFechaSolicitudDesc(pedidoId).ifPresent(cd -> {
            if (!CotizacionDomicilio.ACEPTADA.equals(cd.getEstado())) {
                cd.setEstado(CotizacionDomicilio.RECHAZADA);
                cd.setFechaDecision(OffsetDateTime.now());
            }
        });
        p.setTipoEntrega(Pedido.ENTREGA_RECOGER);
        p.setEstadoDomicilio(Pedido.DOMI_NO_APLICA);
        p.setCostoDomicilio(BigDecimal.ZERO);
        p.setTotal(p.getSubtotalProductos());
        p.setDetalleDomicilio("El cliente cambió a recoger en la bodega.");
        historial(p, p.getEstado(), p.getEstado(), usuarioRepository.getReferenceById(usuarioId),
                "El cliente recogerá el pedido en la bodega (sin domicilio).");
        notificaciones.alPersonal(p, "CAMBIO_A_RECOGER", p.getNumero() + " recogerá en bodega",
                "El cliente ya no quiere domicilio. Total: " + pesos(p.getTotal()) + ".");
    }

    // =====================================================================
    // Estados
    // =====================================================================

    @Transactional
    public void cambiarEstadoManual(Long pedidoId, String nuevo, Long adminId, String nota) {
        Pedido p = bloquear(pedidoId);
        Set<String> permitidos = TRANSICIONES.getOrDefault(p.getEstado(), Set.of());
        if (!permitidos.contains(nuevo)) {
            throw new IllegalStateException("No se puede pasar de \"" + p.getEstadoTexto() + "\" a \""
                    + Pedido.NOMBRE_ESTADO.getOrDefault(nuevo, nuevo) + "\".");
        }
        if (Pedido.ENTREGADO.equals(nuevo) && Pedido.PREPARADO.equals(p.getEstado()) && !p.isRecogeEnBodega()) {
            throw new IllegalStateException("Este pedido va a domicilio: asígnalo a una ruta en \"Rutas de entrega\".");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        cambiar(p, nuevo, admin, nota);
        auditar(admin, "CAMBIAR_ESTADO_PEDIDO", p, p.getEstadoTexto());
    }

    /** Estados que el administrador puede elegir desde el pedido. */
    public List<String> siguientesEstados(Pedido p) {
        List<String> r = new ArrayList<>();
        for (String e : Pedido.ESTADOS) {
            if (TRANSICIONES.getOrDefault(p.getEstado(), Set.of()).contains(e)) {
                if (Pedido.ENTREGADO.equals(e) && Pedido.PREPARADO.equals(p.getEstado()) && !p.isRecogeEnBodega()) continue;
                r.add(e);
            }
        }
        return r;
    }

    @Transactional
    public void cancelar(Long pedidoId, Long usuarioId, boolean esPersonal, String motivo) {
        Pedido p = bloquear(pedidoId);
        if (p.isCancelado() || Pedido.ENTREGADO.equals(p.getEstado())) {
            throw new IllegalStateException("Este pedido ya no se puede cancelar.");
        }
        if (!esPersonal && !(Pedido.RECIBIDO.equals(p.getEstado()) || Pedido.PAGO_PENDIENTE.equals(p.getEstado()))) {
            throw new IllegalStateException("Tu pedido ya está en proceso. Escríbenos por WhatsApp para cancelarlo.");
        }
        if (!esPersonal && !Pedido.PAGO_PENDIENTE_ESTADO.equals(p.getEstadoPago())) {
            throw new IllegalStateException("Tu pedido ya está pagado. Escríbenos por WhatsApp para cancelarlo.");
        }
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        String nota = (motivo == null || motivo.isBlank()) ? "" : " Motivo: " + motivo.trim();

        if (p.getVentaId() != null) {
            anularVentaYDevolverInventario(p.getVentaId(), p, usuario);
        } else {
            Cotizacion c = cotizacionRepository.findById(p.getCotizacion().getId()).orElseThrow();
            if (Cotizacion.PENDIENTE.equals(c.getEstado())) {
                c.setEstado(Cotizacion.RECHAZADA);
            }
        }
        if (Pedido.PAGO_PAGADO.equals(p.getEstadoPago())) {
            p.setEstadoPago(Pedido.PAGO_DEVOLUCION);
            notificaciones.alPersonal(p, "DEVOLVER_PAGO", "Devolver pago de " + p.getNumero(),
                    "Se canceló un pedido pagado (" + pesos(p.getTotal()) + "). Hay que devolver el dinero.");
        }
        // Si estaba en una ruta que no ha terminado, sale de ella.
        entregaRepository.findByPedidoIdOrderByIdDesc(pedidoId).stream()
                .filter(e -> Entrega.PENDIENTE.equals(e.getEstado()) || Entrega.EN_CAMINO.equals(e.getEstado()))
                .forEach(e -> {
                    e.setEstado(Entrega.NO_ENTREGADA);
                    e.setNota("Pedido cancelado.");
                });
        cambiar(p, Pedido.CANCELADO, usuario, (esPersonal ? "Cancelado por la bodega." : "Cancelado por el cliente.") + nota);
        if (esPersonal) {
            notificaciones.alCliente(p, "PEDIDO_CANCELADO", "Pedido cancelado",
                    "Tu pedido " + p.getNumero() + " fue cancelado por la bodega." + nota);
            auditar(usuario, "CANCELAR_PEDIDO", p, motivo);
        } else {
            notificaciones.alPersonal(p, "PEDIDO_CANCELADO", p.getNumero() + " cancelado por el cliente", nota.trim());
        }
    }

    private void anularVentaYDevolverInventario(Long ventaId, Pedido p, Usuario usuario) {
        Venta venta = ventaRepository.findById(ventaId).orElse(null);
        if (venta == null || Venta.ANULADA.equals(venta.getEstado())) return;
        for (DetalleVenta dv : venta.getDetalles()) {
            inventarioRepository.findByProductoId(dv.getProducto().getId()).ifPresent(inv -> {
                BigDecimal antes = inv.getStockActual();
                inv.setStockActual(antes.add(dv.getCantidad()));
                inventarioRepository.save(inv);
                MovimientoInventario m = new MovimientoInventario();
                m.setProducto(dv.getProducto());
                m.setTipoMovimiento(MovimientoInventario.DEVOLUCION);
                m.setCantidad(dv.getCantidad());
                m.setStockAnterior(antes);
                m.setStockNuevo(inv.getStockActual());
                m.setReferenciaTipo("PEDIDO");
                m.setReferenciaId(p.getId());
                m.setUsuario(usuario);
                movimientoRepository.save(m);
            });
        }
        venta.setEstado(Venta.ANULADA);
        ventaRepository.save(venta);
    }

    // =====================================================================
    // Ayudas internas (también las usa RutaService)
    // =====================================================================

    Pedido bloquear(Long id) {
        return pedidoRepository.bloquear(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + id));
    }

    /** Cambia el estado, deja historial y avisa al cliente/bodega según corresponda. */
    void cambiar(Pedido p, String nuevo, Usuario usuario, String nota) {
        String anterior = p.getEstado();
        if (ESTADOS_DE_DESPACHO.contains(nuevo) && !p.isPuedeDespacharse()) {
            throw new IllegalStateException("El pago de este pedido no está verificado. Registra el pago o autoriza contra entrega.");
        }
        p.setEstado(nuevo);
        p.setFechaActualizacion(OffsetDateTime.now());
        historial(p, anterior, nuevo, usuario, nota);
        switch (nuevo) {
            case Pedido.CONFIRMADO -> {
                if (!Pedido.PAGO_CONTRA_ENTREGA.equals(p.getEstadoPago())) {
                    notificaciones.alCliente(p, "PEDIDO_CONFIRMADO", "Pedido confirmado",
                            "Confirmamos tu pedido " + p.getNumero() + ". Pronto empezamos a prepararlo.");
                }
            }
            case Pedido.EN_PREPARACION -> notificaciones.alCliente(p, "EN_PREPARACION", "Estamos preparando tu pedido",
                    "Tu pedido " + p.getNumero() + " está en preparación.");
            case Pedido.PREPARADO -> {
                if (p.isRecogeEnBodega()) {
                    notificaciones.alCliente(p, "LISTO_PARA_RECOGER", "Tu pedido está listo",
                            "Ya puedes recoger tu pedido " + p.getNumero() + " en la bodega.");
                } else {
                    notificaciones.alPersonal(p, "PENDIENTE_DESPACHO", p.getNumero() + " pendiente de despacho",
                            "Está listo para asignarlo a una ruta de entrega.");
                }
            }
            case Pedido.EN_CAMINO -> notificaciones.alCliente(p, "DESPACHADO", "Tu pedido va en camino",
                    "El pedido " + p.getNumero() + " salió de la bodega." + (Pedido.PAGO_CONTRA_ENTREGA.equals(p.getEstadoPago())
                            ? " Ten listo el pago de " + pesos(p.getTotal()) + "." : ""));
            case Pedido.ENTREGADO -> notificaciones.alCliente(p, "ENTREGADO", "Pedido entregado",
                    "Tu pedido " + p.getNumero() + " fue entregado. ¡Gracias por comprar en Bodegazo de la Teja!");
            default -> { }
        }
    }

    void historial(Pedido p, String anterior, String nuevo, Usuario usuario, String nota) {
        PedidoHistorial h = new PedidoHistorial();
        h.setPedido(p);
        h.setEstadoAnterior(anterior);
        h.setEstadoNuevo(nuevo);
        h.setUsuario(usuario);
        h.setNota(recortar(nota, 500));
        p.getHistorial().add(h);
        historialRepository.save(h);
    }

    void auditar(Usuario usuario, String accion, Pedido p, String detalle) {
        Auditoria a = new Auditoria();
        a.setUsuario(usuario);
        a.setAccion(accion);
        a.setEntidad("PEDIDO");
        a.setEntidadId(p.getId());
        a.setDetalle(p.getNumero() + (detalle == null || detalle.isBlank() ? "" : ": " + detalle));
        a.setFecha(OffsetDateTime.now());
        auditoriaRepository.save(a);
    }

    static String pesos(BigDecimal v) {
        java.text.NumberFormat f = java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return "$" + f.format(v == null ? BigDecimal.ZERO : v.setScale(0, RoundingMode.HALF_UP));
    }

    static String pesos(long v) {
        return pesos(BigDecimal.valueOf(v));
    }

    private static String num(BigDecimal n) {
        return n.stripTrailingZeros().toPlainString();
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String recortar(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
