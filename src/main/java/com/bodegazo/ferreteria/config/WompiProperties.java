package com.bodegazo.ferreteria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Llaves de Wompi, leídas de variables de entorno (en Render: Environment).
 *
 *   WOMPI_PUBLIC_KEY       = pub_test_...       (o pub_prod_... en producción)
 *   WOMPI_INTEGRITY_SECRET = test_integrity_... (o prod_integrity_...)
 *   WOMPI_EVENTS_SECRET    = test_events_...    (o prod_events_...)
 *
 * La llave privada NO se usa. Si faltan las llaves, el botón
 * "Pagar con Wompi" simplemente no aparece.
 */
@Component
public class WompiProperties {

    public static final String CHECKOUT_URL = "https://checkout.wompi.co/p/";

    @Value("${app.wompi.public-key:}")
    private String publicKey;

    @Value("${app.wompi.integrity-secret:}")
    private String integritySecret;

    @Value("${app.wompi.events-secret:}")
    private String eventsSecret;

    /** Comisión de Wompi que se le suma al cliente: % + valor fijo, ambos más IVA. */
    @Value("${app.wompi.comision-porcentaje:2.65}")
    private BigDecimal comisionPorcentaje;

    @Value("${app.wompi.comision-fija:700}")
    private BigDecimal comisionFija;

    @Value("${app.wompi.comision-iva:19}")
    private BigDecimal comisionIva;

    /**
     * Comisión a sumar para que al negocio le llegue el total completo:
     * total a cobrar = (total + fijo·(1+IVA)) / (1 − %·(1+IVA)), redondeado
     * hacia arriba a la centena. Devuelve solo la comisión (cobro − total).
     */
    public BigDecimal comisionPara(BigDecimal total) {
        if (total == null || total.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal factorIva = BigDecimal.ONE.add(comisionIva.movePointLeft(2));
        BigDecimal porcentaje = comisionPorcentaje.movePointLeft(2).multiply(factorIva);
        BigDecimal fijo = comisionFija.multiply(factorIva);
        BigDecimal cobro = total.add(fijo).divide(BigDecimal.ONE.subtract(porcentaje), 0, RoundingMode.CEILING);
        cobro = cobro.divide(CIEN, 0, RoundingMode.CEILING).multiply(CIEN);
        return cobro.subtract(total).max(BigDecimal.ZERO);
    }

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    /**
     * Factor por el que se multiplica cada precio cuando se paga en línea,
     * para que la comisión quede repartida dentro de los productos
     * (sin renglón de comisión aparte). Ej.: 1.0358 = +3,58 %.
     */
    public BigDecimal factorEnLinea(BigDecimal total) {
        if (total == null || total.signum() <= 0) {
            return BigDecimal.ONE;
        }
        return total.add(comisionPara(total)).divide(total, 10, RoundingMode.CEILING);
    }

    /**
     * Precio unitario "en línea": precio de tienda × factor, redondeado hacia
     * arriba a la centena. Como cada renglón se redondea hacia arriba, la suma
     * siempre cubre la comisión completa de Wompi.
     */
    public static BigDecimal precioEnLinea(BigDecimal precio, BigDecimal factor) {
        return precio.multiply(factor).divide(CIEN, 0, RoundingMode.CEILING).multiply(CIEN);
    }

    /** Total a cobrar en línea: suma de (precio en línea × cantidad) de cada renglón. */
    public <T> BigDecimal totalEnLinea(java.util.Collection<T> renglones,
                                       java.util.function.Function<T, BigDecimal> precio,
                                       java.util.function.Function<T, BigDecimal> cantidad) {
        BigDecimal total = BigDecimal.ZERO;
        for (T r : renglones) {
            total = total.add(precio.apply(r).multiply(cantidad.apply(r)));
        }
        BigDecimal factor = factorEnLinea(total);
        BigDecimal totalEnLinea = BigDecimal.ZERO;
        for (T r : renglones) {
            totalEnLinea = totalEnLinea.add(precioEnLinea(precio.apply(r), factor).multiply(cantidad.apply(r)));
        }
        return totalEnLinea;
    }

    public boolean isConfigurado() {
        return !publicKey.isBlank() && !integritySecret.isBlank() && !eventsSecret.isBlank();
    }

    /** Sandbox o producción según el prefijo de la llave pública. */
    public boolean isProduccion() {
        return publicKey.startsWith("pub_prod_");
    }

    public String getApiUrl() {
        return isProduccion() ? "https://production.wompi.co/v1" : "https://sandbox.wompi.co/v1";
    }

    public String getPublicKey() { return publicKey; }
    public String getIntegritySecret() { return integritySecret; }
    public String getEventsSecret() { return eventsSecret; }
}
