package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.domicilio.ConfigDomicilio;
import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.repository.ConfiguracionRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cuentas para consignar (Nequi, bancos) que escribe el administrador en
 * "Configurar domicilios", y el enlace de WhatsApp con el que el cliente
 * le envía la remisión de su pedido a la bodega.
 */
@Component
public class DatosPago {

    /** Claves de configuración: una cuenta por renglón (máx. 255 caracteres cada una). */
    public static final List<String> CLAVES_CUENTAS = List.of("PAGO_CUENTA_1", "PAGO_CUENTA_2", "PAGO_CUENTA_3", "PAGO_CUENTA_4");

    private static final String CLAVE_REMISION = "REMISION_CLAVE";

    private final ConfigDomicilio config;
    private final ConfiguracionRepository configuracionRepository;

    public DatosPago(ConfigDomicilio config, ConfiguracionRepository configuracionRepository) {
        this.config = config;
        this.configuracionRepository = configuracionRepository;
    }

    /** Cuentas escritas por la bodega, sin las vacías. */
    public List<String> cuentas() {
        List<String> r = new ArrayList<>();
        for (String k : CLAVES_CUENTAS) {
            String v = config.texto(k);
            if (v != null && !v.isBlank()) r.add(v.trim());
        }
        return r;
    }

    /** Las 4 casillas tal como están (para el formulario del administrador). */
    public List<String> casillas() {
        List<String> r = new ArrayList<>();
        for (String k : CLAVES_CUENTAS) r.add(config.texto(k));
        return r;
    }

    /** Firma del enlace público de la remisión (HMAC del id con una clave guardada en configuraciones). */
    public String firmaRemision(Long pedidoId) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(clave().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] h = mac.doFinal(("remision:" + pedidoId).getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(h, 0, 16);
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean firmaValida(Long pedidoId, String firma) {
        return firma != null && java.security.MessageDigest.isEqual(
                firmaRemision(pedidoId).getBytes(StandardCharsets.UTF_8), firma.getBytes(StandardCharsets.UTF_8));
    }

    private synchronized String clave() {
        String c = config.texto(CLAVE_REMISION);
        if (c == null || c.isBlank()) {
            byte[] b = new byte[32];
            new java.security.SecureRandom().nextBytes(b);
            c = java.util.HexFormat.of().formatHex(b);
            config.guardar(CLAVE_REMISION, c, "Clave interna para firmar los enlaces de remisión");
        }
        return c;
    }

    public String numeroWhatsapp() {
        String numero = configuracionRepository.findByClave("EMPRESA_WHATSAPP")
                .map(c -> c.getValor()).orElse("3176944377").replaceAll("\\D", "");
        if (numero.length() == 10) numero = "57" + numero;
        return numero;
    }

    /** Número para mostrar, ej. "317 694 4377". */
    public String numeroVisible() {
        String n = numeroWhatsapp();
        if (n.startsWith("57") && n.length() == 12) n = n.substring(2);
        return n.length() == 10 ? n.substring(0, 3) + " " + n.substring(3, 6) + " " + n.substring(6) : n;
    }

    /** Mensaje que acompaña la remisión cuando el cliente la envía por WhatsApp. */
    public String textoRemision(Pedido p, String urlRemision) {
        StringBuilder t = new StringBuilder();
        t.append("Hola, envío la remisión de mi pedido ").append(p.getNumero());
        if (p.getDireccion() != null && p.getDireccion().getNombreContacto() != null
                && !p.getDireccion().getNombreContacto().isBlank()) {
            t.append(" (").append(p.getDireccion().getNombreContacto()).append(")");
        } else if (p.getCliente() != null) {
            t.append(" (").append(p.getCliente().getNombre());
            if (p.getCliente().getApellido() != null) t.append(" ").append(p.getCliente().getApellido());
            t.append(")");
        }
        t.append(".\nTotal: ").append(pesos(p.getTotal()));
        t.append(p.isRecogeEnBodega() ? "\nLo recojo en la bodega." : "\nEntrega a domicilio.");
        t.append("\nQuiero pagar por Nequi o consignación. Quedo atento(a) para enviar el comprobante.");
        if (urlRemision != null) t.append("\nRemisión: ").append(urlRemision);
        return t.toString();
    }

    public String enlaceRemision(Pedido p, String urlRemision) {
        return "https://wa.me/" + numeroWhatsapp() + "?text="
                + URLEncoder.encode(textoRemision(p, urlRemision), StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String pesos(BigDecimal v) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("es", "CO"));
        f.setMaximumFractionDigits(0);
        return "$" + f.format(v == null ? BigDecimal.ZERO : v);
    }
}
