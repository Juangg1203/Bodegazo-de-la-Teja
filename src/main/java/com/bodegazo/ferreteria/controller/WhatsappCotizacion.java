package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.CotizacionDetalleDTO;
import com.bodegazo.ferreteria.dto.ItemDetalleDTO;
import com.bodegazo.ferreteria.repository.ConfiguracionRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Arma el enlace de WhatsApp (wa.me) con el detalle de una cotización,
 * para que el cliente se la envíe a la tienda y pague allá (sin comisión).
 */
@Component
public class WhatsappCotizacion {

    private final ConfiguracionRepository configuracionRepository;

    public WhatsappCotizacion(ConfiguracionRepository configuracionRepository) {
        this.configuracionRepository = configuracionRepository;
    }

    public String enlace(CotizacionDetalleDTO cotizacion) {
        String numero = configuracionRepository.findByClave("EMPRESA_WHATSAPP")
                .map(c -> c.getValor()).orElse("").replaceAll("\\D", "");
        if (numero.length() == 10) {
            numero = "57" + numero; // celular colombiano sin indicativo
        }

        StringBuilder texto = new StringBuilder();
        texto.append("Hola, quiero hacer este pedido (cotización #").append(cotizacion.getId()).append("):\n");
        for (ItemDetalleDTO item : cotizacion.getItems()) {
            texto.append("• ").append(cantidad(item.getCantidad())).append(" x ").append(item.getNombreProducto())
                    .append(" = ").append(pesos(item.getSubtotal())).append("\n");
        }
        texto.append("Total: ").append(pesos(cotizacion.getTotal())).append("\n");
        texto.append("A nombre de: ").append(cotizacion.getClienteNombre());

        return "https://wa.me/" + numero + "?text=" + URLEncoder.encode(texto.toString(), StandardCharsets.UTF_8)
                .replace("+", "%20");
    }

    private static String pesos(BigDecimal valor) {
        NumberFormat f = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return "$" + f.format(valor);
    }

    private static String cantidad(BigDecimal c) {
        return c.stripTrailingZeros().toPlainString();
    }
}
