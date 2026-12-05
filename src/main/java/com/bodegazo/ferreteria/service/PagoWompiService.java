package com.bodegazo.ferreteria.service;

import com.bodegazo.ferreteria.entity.PagoWompi;

import java.util.Optional;

/**
 * Pagos en línea de cotizaciones con Wompi (Web Checkout + eventos).
 */
public interface PagoWompiService {

    /** Crea un intento de pago nuevo (referencia única) para la cotización. */
    PagoWompi iniciarPago(Long cotizacionId);

    /**
     * Crea un intento de pago para un pedido de la tienda en línea, por el
     * total en línea (productos + domicilio, con la comisión ya repartida).
     */
    PagoWompi iniciarPagoPedido(Long cotizacionId, Long pedidoId, java.math.BigDecimal totalEnLinea,
                                java.math.BigDecimal totalBase);

    /** Firma de integridad que exige el Web Checkout para ese pago. */
    String firmaIntegridad(PagoWompi pago);

    /**
     * Procesa un evento enviado por Wompi. Devuelve false si la firma
     * (checksum) no es válida; en ese caso no se toca nada.
     */
    boolean procesarEvento(String cuerpoJson, String checksumCabecera);

    /**
     * Cuando el cliente regresa de Wompi: consulta la transacción
     * directamente a Wompi y aplica el resultado (por si el evento aún
     * no ha llegado, p. ej. porque el servidor estaba dormido).
     */
    Optional<PagoWompi> consultarTransaccion(String transaccionId);
}
