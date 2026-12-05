package com.bodegazo.ferreteria.serviceImpl;

import com.bodegazo.ferreteria.config.WompiProperties;
import com.bodegazo.ferreteria.entity.Cotizacion;
import com.bodegazo.ferreteria.entity.DetalleCotizacion;
import com.bodegazo.ferreteria.entity.PagoWompi;
import com.bodegazo.ferreteria.entity.Venta;
import com.bodegazo.ferreteria.exception.RecursoNoEncontradoException;
import com.bodegazo.ferreteria.repository.CotizacionRepository;
import com.bodegazo.ferreteria.repository.InventarioRepository;
import com.bodegazo.ferreteria.repository.PagoWompiRepository;
import com.bodegazo.ferreteria.service.CotizacionService;
import com.bodegazo.ferreteria.service.PagoWompiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.bodegazo.ferreteria.pedidos.PedidoService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class PagoWompiServiceImpl implements PagoWompiService {

    private static final Logger log = LoggerFactory.getLogger(PagoWompiServiceImpl.class);
    private static final Pattern ID_TRANSACCION = Pattern.compile("[A-Za-z0-9_-]{1,60}");
    private static final String MONEDA = "COP";

    private final PagoWompiRepository pagoRepository;
    private final CotizacionRepository cotizacionRepository;
    private final InventarioRepository inventarioRepository;
    private final CotizacionService cotizacionService;
    private final WompiProperties wompi;
    private final TransactionTemplate transactionTemplate;
    /** Se pide perezosamente porque PedidoService también usa este servicio. */
    private final ObjectProvider<PedidoService> pedidoService;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public PagoWompiServiceImpl(PagoWompiRepository pagoRepository, CotizacionRepository cotizacionRepository,
                                CotizacionService cotizacionService, WompiProperties wompi,
                                TransactionTemplate transactionTemplate, InventarioRepository inventarioRepository,
                                ObjectProvider<PedidoService> pedidoService) {
        this.pedidoService = pedidoService;
        this.inventarioRepository = inventarioRepository;
        this.pagoRepository = pagoRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.cotizacionService = cotizacionService;
        this.wompi = wompi;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    @Transactional
    public PagoWompi iniciarPago(Long cotizacionId) {
        Cotizacion cotizacion = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cotización no encontrada con id: " + cotizacionId));
        if (!Cotizacion.PENDIENTE.equals(cotizacion.getEstado())) {
            throw new IllegalStateException("Esta cotización ya no está pendiente de pago.");
        }
        // No cobrar lo que no hay en bodega.
        for (DetalleCotizacion d : cotizacion.getDetalles()) {
            inventarioRepository.findByProductoId(d.getProducto().getId()).ifPresent(inv -> {
                if (inv.getStockActual().compareTo(d.getCantidad()) < 0) {
                    throw new IllegalStateException("Por ahora solo tenemos "
                            + inv.getStockActual().stripTrailingZeros().toPlainString() + " de "
                            + d.getProducto().getNombre() + ". Escríbenos para ayudarte con tu pedido.");
                }
            });
        }
        PagoWompi pago = new PagoWompi();
        pago.setCotizacionId(cotizacionId);
        pago.setReferencia("BDT-" + cotizacionId + "-" + System.currentTimeMillis());
        // La comisión de Wompi va repartida dentro del precio de cada producto
        // (el mismo cálculo que ve el cliente en el carrito y en la cotización).
        BigDecimal totalEnLinea = wompi.totalEnLinea(cotizacion.getDetalles(),
                DetalleCotizacion::getPrecioUnitario, DetalleCotizacion::getCantidad);
        pago.setMontoCentavos(aCentavos(totalEnLinea));
        pago.setComisionCentavos(aCentavos(totalEnLinea.subtract(cotizacion.getTotal())));
        return pagoRepository.save(pago);
    }

    @Override
    @Transactional
    public PagoWompi iniciarPagoPedido(Long cotizacionId, Long pedidoId, BigDecimal totalEnLinea, BigDecimal totalBase) {
        if (pagoRepository.existsByPedidoIdAndEstado(pedidoId, PagoWompi.APROBADO)) {
            throw new IllegalStateException("Este pedido ya tiene un pago aprobado.");
        }
        PagoWompi pago = new PagoWompi();
        pago.setCotizacionId(cotizacionId);
        pago.setPedidoId(pedidoId);
        pago.setReferencia("BDT-P" + pedidoId + "-" + System.currentTimeMillis());
        pago.setMontoCentavos(aCentavos(totalEnLinea));
        pago.setComisionCentavos(aCentavos(totalEnLinea.subtract(totalBase).max(BigDecimal.ZERO)));
        return pagoRepository.save(pago);
    }

    @Override
    public String firmaIntegridad(PagoWompi pago) {
        // Documentación Wompi: SHA256("<Referencia><Monto><Moneda><SecretoIntegridad>")
        return sha256(pago.getReferencia() + pago.getMontoCentavos() + MONEDA + wompi.getIntegritySecret());
    }

    @Override
    public boolean procesarEvento(String cuerpoJson, String checksumCabecera) {
        JsonNode raiz;
        try {
            raiz = mapper.readTree(cuerpoJson);
        } catch (Exception e) {
            log.warn("Wompi: evento con JSON inválido");
            return false;
        }

        // Documentación Wompi: SHA256(valores de signature.properties + timestamp + secreto de eventos)
        JsonNode firma = raiz.path("signature");
        StringBuilder concatenado = new StringBuilder();
        for (JsonNode propiedad : firma.path("properties")) {
            JsonNode valor = raiz.path("data");
            for (String parte : propiedad.asText().split("\\.")) {
                valor = valor.path(parte);
            }
            concatenado.append(valor.asText());
        }
        concatenado.append(raiz.path("timestamp").asText());
        concatenado.append(wompi.getEventsSecret());

        String recibido = (checksumCabecera != null && !checksumCabecera.isBlank())
                ? checksumCabecera : firma.path("checksum").asText();
        String calculado = sha256(concatenado.toString());
        if (!MessageDigest.isEqual(calculado.getBytes(StandardCharsets.US_ASCII),
                recibido.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII))) {
            log.warn("Wompi: evento rechazado, el checksum no coincide");
            return false;
        }

        if (!"transaction.updated".equals(raiz.path("event").asText())) {
            return true; // otros eventos no nos interesan
        }
        JsonNode tx = raiz.path("data").path("transaction");
        aplicarResultado(tx);
        return true;
    }

    @Override
    public Optional<PagoWompi> consultarTransaccion(String transaccionId) {
        if (transaccionId == null || !ID_TRANSACCION.matcher(transaccionId).matches()) {
            return Optional.empty();
        }
        try {
            HttpRequest peticion = HttpRequest.newBuilder(URI.create(wompi.getApiUrl() + "/transactions/" + transaccionId))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET().build();
            HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) {
                log.warn("Wompi: consulta de transacción {} respondió {}", transaccionId, respuesta.statusCode());
                return Optional.empty();
            }
            JsonNode tx = mapper.readTree(respuesta.body()).path("data");
            return aplicarResultado(tx);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Wompi: no se pudo consultar la transacción {}: {}", transaccionId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Aplica el estado de una transacción de Wompi a nuestro registro de
     * pago. Si quedó APROBADA y el valor coincide, convierte la cotización
     * en venta (y descuenta inventario) una sola vez.
     */
    private Optional<PagoWompi> aplicarResultado(JsonNode tx) {
        String referencia = tx.path("reference").asText("");
        String estado = tx.path("status").asText("");
        String transaccionId = tx.path("id").asText("");
        long monto = tx.path("amount_in_cents").asLong(-1);
        String moneda = tx.path("currency").asText("");
        String metodo = tx.path("payment_method_type").asText("");

        return transactionTemplate.execute(status -> {
            PagoWompi pago = pagoRepository.bloquearPorReferencia(referencia).orElse(null);
            if (pago == null) {
                log.warn("Wompi: transacción {} con referencia desconocida {}", transaccionId, referencia);
                return Optional.<PagoWompi>empty();
            }
            if (PagoWompi.APROBADO.equals(pago.getEstado())) {
                return Optional.of(pago); // ya procesado antes (Wompi reintenta y el cliente regresa)
            }
            String estadoAnterior = pago.getEstado();

            pago.setEstado(estado.isBlank() ? pago.getEstado() : estado);
            pago.setTransaccionId(transaccionId);
            pago.setMetodo(metodo);
            pago.setFechaActualizacion(OffsetDateTime.now());

            if (PagoWompi.APROBADO.equals(estado)) {
                if (monto != pago.getMontoCentavos() || !MONEDA.equals(moneda)) {
                    pago.setObservacion("Valor pagado (" + monto + " " + moneda + ") distinto al esperado ("
                            + pago.getMontoCentavos() + " COP). Revisar a mano.");
                    log.error("Wompi: pago {} aprobado con valor distinto al esperado", referencia);
                    if (pago.getPedidoId() != null) {
                        pedidoService.getObject().avisarPagoConDiferencia(pago.getPedidoId(), pago);
                    }
                } else if (pago.getPedidoId() != null) {
                    // Pedido de la tienda en línea: el pedido maneja venta, estados y avisos.
                    Long ventaId = pedidoService.getObject().pagoEnLineaAprobado(pago.getPedidoId(), pago);
                    if (ventaId != null) {
                        pago.setVentaId(ventaId);
                        log.info("Wompi: pedido {} pagado, venta {} creada", pago.getPedidoId(), ventaId);
                    }
                } else {
                    Long ventaId = cotizacionService.aceptarPorPagoEnLinea(pago.getCotizacionId(), Venta.PAGO_WOMPI);
                    if (ventaId != null) {
                        pago.setVentaId(ventaId);
                        log.info("Wompi: cotización {} pagada, venta {} creada", pago.getCotizacionId(), ventaId);
                    } else {
                        pago.setObservacion("Pago aprobado, pero la cotización ya no estaba pendiente. Revisar a mano.");
                        log.error("Wompi: pago {} aprobado para una cotización que ya no estaba pendiente", referencia);
                    }
                }
            } else if (pago.getPedidoId() != null && !estado.equals(estadoAnterior)
                    && ("DECLINED".equals(estado) || "VOIDED".equals(estado) || "ERROR".equals(estado))) {
                pedidoService.getObject().pagoEnLineaNoAprobado(pago.getPedidoId(), estado);
            }
            return Optional.of(pagoRepository.save(pago));
        });
    }

    static long aCentavos(BigDecimal pesos) {
        return pesos.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    static String sha256(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
