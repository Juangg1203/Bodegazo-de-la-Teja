package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.LecturaFotoDTO;
import com.bodegazo.ferreteria.entity.Producto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Utilidades compartidas por las pantallas que leen fotos (cuaderno y facturas). */
final class LecturaFotoSoporte {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private LecturaFotoSoporte() {
    }

    static boolean esImagen(MultipartFile foto) {
        return foto != null && !foto.isEmpty() && foto.getContentType() != null
                && foto.getContentType().startsWith("image/");
    }

    /** La foto como data-URL para mostrarla al lado de la tabla de revisión (no se guarda en el servidor). */
    static String comoDataUrl(MultipartFile foto) throws IOException {
        return "data:" + foto.getContentType() + ";base64," + Base64.getEncoder().encodeToString(foto.getBytes());
    }

    /** Catálogo resumido en JSON para los selectores de producto de la pantalla. */
    static String catalogoJson(List<Producto> productos) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Producto p : productos) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("nombre", p.getNombre());
            m.put("codigo", p.getCodigo());
            m.put("precio", p.getPrecioVenta());
            m.put("costo", p.getCosto());
            m.put("unidad", p.getUnidadMedida());
            m.put("stock", p.getInventario() != null ? p.getInventario().getStockActual() : BigDecimal.ZERO);
            lista.add(m);
        }
        return json(lista);
    }

    static String json(Object o) {
        try {
            // "</" se escapa para que el JSON pueda ir dentro de un <script> sin cerrarlo.
            return MAPPER.writeValueAsString(o).replace("</", "<\\/");
        } catch (Exception e) {
            return "null";
        }
    }

    static LecturaFotoDTO vacia() {
        return new LecturaFotoDTO();
    }
}
