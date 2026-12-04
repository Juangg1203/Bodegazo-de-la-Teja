package com.bodegazo.ferreteria.serviceImpl;

import com.bodegazo.ferreteria.dto.LecturaFotoDTO;
import com.bodegazo.ferreteria.dto.RenglonLeidoDTO;
import com.bodegazo.ferreteria.entity.Producto;
import com.bodegazo.ferreteria.entity.Venta;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.service.LecturaFotoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Map;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lee fotos del cuaderno de ventas y de facturas usando Google Gemini
 * (nivel gratuito). Le mandamos la foto junto con la lista de productos
 * del catálogo para que devuelva directamente qué producto es cada
 * renglón. Si la IA no reconoce el producto, se intenta emparejar por
 * palabras parecidas en el nombre. Todo lo leído pasa SIEMPRE por una
 * pantalla de revisión antes de tocar el inventario.
 */
@Service
public class LecturaFotoServiceImpl implements LecturaFotoService {

    private static final Logger log = LoggerFactory.getLogger(LecturaFotoServiceImpl.class);

    private final ProductoRepository productoRepository;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)   // más compatible con antivirus/proxies en Windows
            .connectTimeout(Duration.ofSeconds(15)).build();

    private final String apiKey;
    private final String modelo;
    private final String urlBase;

    public LecturaFotoServiceImpl(ProductoRepository productoRepository,
                                  @Value("${app.lectura.gemini-api-key:}") String apiKey,
                                  @Value("${app.lectura.gemini-modelo:gemini-2.5-flash}") String modelo,
                                  @Value("${app.lectura.gemini-url:https://generativelanguage.googleapis.com/v1beta}") String urlBase) {
        this.productoRepository = productoRepository;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.modelo = modelo;
        this.urlBase = urlBase;
    }

    @Override
    public boolean disponible() {
        return !apiKey.isEmpty();
    }

    @Override
    public LecturaFotoDTO leerCuadernoVentas(byte[] imagen, String tipoMime) {
        String instrucciones = """
                Eres un asistente de una ferretería en Colombia (venden tejas UPVC, mantos, emulsiones, asfaltos e impermeabilizantes).
                La imagen es una página de un cuaderno, escrita a mano, donde anotan las ventas del día.
                Formato típico de la página:
                - Arriba la fecha (ej. "06 noviembre - Viernes"). El año es el actual si no aparece.
                - Columna "Cantidad" a la izquierda, columna "Ventas" con el producto y columna "Total" a la derecha.
                - A veces VARIOS renglones se unen con líneas o una llave hacia UN SOLO total: ese total es la suma de esos renglones.
                - Junto a un total puede estar escrito (a veces resaltado) "Nequi", "Daviplata", "transferencia", "tarjeta"
                  o similar: es la forma de pago de ese total. Si no dice nada, es efectivo.
                - Debajo de una raya al final hay sumas, gastos y una línea "Queda": eso NO son ventas, ignóralo.
                Devuelve SOLO un JSON con esta forma:
                {"fecha": "AAAA-MM-DD o null", "renglones": [
                  {"descripcion": "texto tal como está escrito", "productoId": número o null,
                   "cantidad": número, "precioUnitario": número o null,
                   "grupo": número, "totalGrupo": número o null,
                   "metodoPago": "EFECTIVO" | "NEQUI" | "DAVIPLATA" | "TRANSFERENCIA" | "TARJETA",
                   "enMetros": true/false, "dudoso": true/false}
                ]}
                Reglas:
                - Cada renglón de producto va por separado, aunque comparta el total con otros.
                - "grupo": número que identifica el total al que pertenece el renglón. Renglones unidos al mismo total llevan
                  el MISMO grupo; un renglón con su propio total lleva un grupo distinto. "totalGrupo" es ese total, repetido en
                  cada renglón del grupo.
                - Precios en pesos colombianos: "170.000", "170000" o "170 mil" = 170000.
                - Cantidades: "1/2" = 0.5, "½" = 0.5. Si dice "mt", "m" o "metros", la cantidad son metros: pon "enMetros": true.
                - "precioUnitario" solo si está escrito explícitamente; si no, null (el sistema lo calcula del total).
                - "productoId": el id del producto del CATÁLOGO que corresponda. Ten en cuenta abreviaturas y palabras sueltas:
                  "rollo manto roofer 3500" = Manto Roofer 3500; "cuñete asfalto" = Asfalto Liquido cuñete;
                  "galón emulsión" = una Emulsion de 1 galon; "manto adhesivo" = un Manto Adhesivo. Si hay varias opciones
                  parecidas elige la más probable y marca "dudoso": true. Si no existe en el catálogo, null.
                - Marca "dudoso": true si la letra no se entiende bien o no estás seguro del producto.
                """;
        return leer(imagen, tipoMime, instrucciones);
    }

    @Override
    public LecturaFotoDTO leerFactura(byte[] imagen, String tipoMime) {
        String instrucciones = """
                Eres un asistente de una ferretería en Colombia (venden tejas UPVC, mantos e impermeabilizantes).
                La imagen es una factura o remisión de un PROVEEDOR por mercancía que llegó a la bodega.
                Devuelve SOLO un JSON con esta forma:
                {"proveedor": "nombre de la empresa que vende o null", "numeroFactura": "texto o null",
                 "fecha": "AAAA-MM-DD o null", "renglones": [
                  {"descripcion": "texto del ítem", "productoId": número o null, "cantidad": número,
                   "precioUnitario": número o null, "total": número o null, "dudoso": true/false}
                ]}
                Reglas:
                - "precioUnitario" es el valor unitario de compra (costo) en pesos colombianos; "1.250.000" significa 1250000.
                - Si solo aparece el valor total de la línea, pon "total" y deja "precioUnitario" en null.
                - "productoId" es el id del producto del CATÁLOGO que corresponda; si no estás seguro, null.
                - No incluyas subtotales, IVA, descuentos ni totales generales como renglones.
                - Marca "dudoso": true si algo no se lee bien.
                """;
        return leer(imagen, tipoMime, instrucciones);
    }

    // ------------------------------------------------------------------

    private LecturaFotoDTO leer(byte[] imagen, String tipoMime, String instrucciones) {
        LecturaFotoDTO resultado = new LecturaFotoDTO();
        if (!disponible()) {
            resultado.setAviso("La lectura automática no está activada (falta la clave gratuita de Gemini). "
                    + "Puedes escribir los renglones mirando la foto.");
            return resultado;
        }

        List<Producto> catalogo = productoRepository.findByActivoTrue(PageRequest.of(0, 1500)).getContent();
        StringBuilder lista = new StringBuilder("CATÁLOGO (id | nombre | código | unidad):\n");
        for (Producto p : catalogo) {
            lista.append(p.getId()).append(" | ").append(p.getNombre()).append(" | ")
                 .append(p.getCodigo()).append(" | ").append(p.getUnidadMedida()).append('\n');
        }

        long inicio = System.currentTimeMillis();
        try {
            // Foto más liviana = subida y lectura mucho más rápidas (y gasta menos cupo gratis).
            byte[][] reducida = reducirImagen(imagen, tipoMime);
            String datosImagen = Base64.getEncoder().encodeToString(reducida[0]);
            String mime = reducida[1] != null ? new String(reducida[1]) : (tipoMime != null ? tipoMime : "image/jpeg");
            String texto0 = instrucciones + "\n" + lista;

            // Si Google cambia o retira el modelo configurado (404), se prueba con otros.
            HttpResponse<String> respuesta = null;
            String modeloUsado = null;
            for (String m : modelosAProbar()) {
                modeloUsado = m;
                respuesta = enviar(m, cuerpo(datosImagen, mime, texto0, true));
                if (respuesta.statusCode() == 400 && respuesta.body() != null
                        && respuesta.body().toLowerCase().contains("thinking")) {
                    // Este modelo no acepta apagar el "razonamiento": se reenvía sin esa opción.
                    respuesta = enviar(m, cuerpo(datosImagen, mime, texto0, false));
                }
                if (respuesta.statusCode() != 404) break;
                log.warn("Modelo de Gemini '{}' no disponible (404), probando el siguiente", m);
            }
            log.info("Gemini ({}) respondió {} en {} s (foto de {} KB)", modeloUsado, respuesta.statusCode(),
                    (System.currentTimeMillis() - inicio) / 1000, reducida[0].length / 1024);

            int codigo = respuesta.statusCode();
            resultado.setRespuestaCruda("HTTP " + codigo + " · modelo " + modeloUsado + " · "
                    + (System.currentTimeMillis() - inicio) / 1000 + " s\n" + recortar(respuesta.body(), 4000));
            log.info("Respuesta de Gemini: {}", recortar(respuesta.body(), 4000));
            if (codigo == 429) {
                resultado.setAviso("Se alcanzó el límite gratuito de lecturas por ahora. Espera un minuto y vuelve a intentar, o escribe los renglones a mano.");
                return resultado;
            }
            if (codigo != 200) {
                String detalle = mensajeDeError(respuesta.body());
                log.warn("Gemini ({}) respondió {}: {}", modeloUsado, codigo, recortar(respuesta.body()));
                String ayuda = (codigo == 400 || codigo == 401 || codigo == 403)
                        ? " Revisa la clave GEMINI_API_KEY: créala de nuevo en aistudio.google.com/apikey, cópiala completa y reinicia el programa."
                        : "";
                resultado.setAviso("No se pudo leer la foto: Google respondió " + codigo
                        + (detalle.isEmpty() ? "" : " (" + detalle + ")") + "." + ayuda);
                return resultado;
            }

            JsonNode raiz = mapper.readTree(respuesta.body());
            JsonNode candidato = raiz.path("candidates").path(0);
            String texto = textoDeRespuesta(candidato);
            if (texto.isBlank()) {
                String razon = candidato.path("finishReason").asText(raiz.path("promptFeedback").path("blockReason").asText("sin respuesta"));
                log.warn("Gemini no devolvió texto. Razón: {}. Respuesta: {}", razon, recortar(respuesta.body()));
                resultado.setAviso("La foto se envió pero Google no devolvió datos (" + razon + "). Intenta con otra foto o escribe los renglones a mano.");
                return resultado;
            }
            JsonNode datos = mapper.readTree(extraerJson(texto));
            datos = normalizarEstructura(datos);
            convertir(datos, resultado, catalogo);

            if (resultado.getRenglones().isEmpty()) {
                resultado.setAviso("No se encontraron renglones en la foto. Revisa que esté derecha y con buena luz, o escríbelos a mano.");
            }
        } catch (java.net.http.HttpConnectTimeoutException | java.net.ConnectException | java.nio.channels.UnresolvedAddressException e) {
            log.warn("No se pudo conectar con Google", e);
            resultado.setAviso("El programa no logró conectarse con Google (" + e.getClass().getSimpleName()
                    + "). Revisa que el computador tenga internet y que el antivirus o el firewall no bloqueen a Java. "
                    + "Usa el botón \"Probar conexión con Google\" para comprobarlo.");
        } catch (java.net.http.HttpTimeoutException e) {
            long seg = (System.currentTimeMillis() - inicio) / 1000;
            log.warn("Gemini no respondió en {} s", seg, e);
            resultado.setAviso("Google no respondió en " + seg + " segundos. Usa el botón \"Probar conexión con Google\" "
                    + "para ver si la conexión funciona, o escribe los renglones a mano.");
        } catch (Exception e) {
            log.warn("Error leyendo foto con Gemini", e);
            resultado.setAviso("No se pudo leer la foto. Detalle técnico: " + e.getClass().getSimpleName()
                    + (e.getMessage() != null ? ": " + recortar(e.getMessage()) : "")
                    + ". Puedes escribir los renglones mirando la foto.");
        }
        return resultado;
    }

    private void convertir(JsonNode datos, LecturaFotoDTO resultado, List<Producto> catalogo) {
        resultado.setFecha(textoONull(datos.path("fecha")));
        resultado.setProveedor(textoONull(datos.path("proveedor")));
        resultado.setNumeroFactura(textoONull(datos.path("numeroFactura")));

        Set<Long> idsValidos = new HashSet<>();
        catalogo.forEach(p -> idsValidos.add(p.getId()));

        Map<Long, Producto> porId = new java.util.HashMap<>();
        catalogo.forEach(p -> porId.put(p.getId(), p));
        // grupo -> [renglones, total]
        Map<String, List<RenglonLeidoDTO>> grupos = new java.util.LinkedHashMap<>();
        Map<String, BigDecimal> totalesGrupo = new java.util.HashMap<>();
        Map<String, String> pagosGrupo = new java.util.HashMap<>();

        int n = 0;
        for (JsonNode r : datos.path("renglones")) {
            n++;
            RenglonLeidoDTO renglon = new RenglonLeidoDTO();
            renglon.setDescripcion(textoONull(r.path("descripcion")));
            renglon.setDudoso(r.path("dudoso").asBoolean(false));
            renglon.setMetodoPago(normalizarPago(textoONull(r.path("metodoPago"))));

            BigDecimal cantidad = numero(r.path("cantidad"));
            if (cantidad == null || cantidad.signum() <= 0) cantidad = BigDecimal.ONE;
            renglon.setCantidad(cantidad);
            renglon.setPrecioUnitario(numero(r.path("precioUnitario")));

            Long id = r.path("productoId").canConvertToLong() ? r.path("productoId").asLong() : null;
            if (id == null || !idsValidos.contains(id)) {
                id = emparejarPorNombre(renglon.getDescripcion(), catalogo);
            }
            renglon.setProductoId(id);

            // Mantos vendidos por metro: el inventario se lleva en rollos (de 10 m normalmente).
            Producto prod = id != null ? porId.get(id) : null;
            boolean enMetros = r.path("enMetros").asBoolean(false)
                    || (renglon.getDescripcion() != null
                        && renglon.getDescripcion().toLowerCase().matches("^\\s*(mts?|m|metros?)[\\s.].*"));
            if (enMetros && prod != null && prod.getUnidadMedida() != null
                    && prod.getUnidadMedida().toLowerCase().contains("rollo")) {
                BigDecimal largo = (prod.getLargoM() != null && prod.getLargoM().signum() > 0) ? prod.getLargoM() : BigDecimal.TEN;
                BigDecimal metros = cantidad;
                renglon.setCantidad(metros.divide(largo, 2, RoundingMode.HALF_UP));
                renglon.setNota(metros.stripTrailingZeros().toPlainString() + " m = "
                        + renglon.getCantidad().stripTrailingZeros().toPlainString() + " rollo(s) de "
                        + largo.stripTrailingZeros().toPlainString() + " m");
            }

            // Total del renglón o del grupo de renglones unidos a un mismo total.
            String grupo = r.path("grupo").isMissingNode() || r.path("grupo").isNull()
                    ? "solo-" + n : r.path("grupo").asText();
            BigDecimal total = numero(r.path("totalGrupo"));
            if (total == null) total = numero(r.path("total"));
            grupos.computeIfAbsent(grupo, k -> new ArrayList<>()).add(renglon);
            if (total != null) totalesGrupo.putIfAbsent(grupo, total);
            if (renglon.getMetodoPago() != null && !Venta.PAGO_EFECTIVO.equals(renglon.getMetodoPago())) {
                pagosGrupo.putIfAbsent(grupo, renglon.getMetodoPago());
            }
            resultado.getRenglones().add(renglon);
        }

        for (Map.Entry<String, List<RenglonLeidoDTO>> e : grupos.entrySet()) {
            List<RenglonLeidoDTO> lineas = e.getValue();
            String pago = pagosGrupo.getOrDefault(e.getKey(), Venta.PAGO_EFECTIVO);
            lineas.forEach(l -> l.setMetodoPago(pago));
            BigDecimal total = totalesGrupo.get(e.getKey());
            if (total == null) continue;
            repartirTotal(lineas, total, porId);
            if (lineas.size() > 1) {
                String nota = "Comparte total de $" + String.format("%,.0f", total).replace(',', '.') + ": revisa el precio";
                lineas.forEach(l -> l.setNota(l.getNota() == null ? nota : l.getNota() + ". " + nota));
            }
        }
    }

    /**
     * Varios renglones con un solo total: el total se reparte en proporción al
     * precio de catálogo de cada producto (o por partes iguales si no hay
     * precio), respetando los precios que sí venían escritos.
     */
    static void repartirTotal(List<RenglonLeidoDTO> lineas, BigDecimal total, Map<Long, Producto> porId) {
        BigDecimal conocido = BigDecimal.ZERO;
        List<RenglonLeidoDTO> sinPrecio = new ArrayList<>();
        for (RenglonLeidoDTO l : lineas) {
            if (l.getPrecioUnitario() != null) conocido = conocido.add(l.getPrecioUnitario().multiply(l.getCantidad()));
            else sinPrecio.add(l);
        }
        if (sinPrecio.isEmpty()) return;
        BigDecimal resto = total.subtract(conocido);
        if (resto.signum() <= 0) return;

        List<BigDecimal> pesos = new ArrayList<>();
        BigDecimal suma = BigDecimal.ZERO;
        for (RenglonLeidoDTO l : sinPrecio) {
            Producto p = l.getProductoId() != null ? porId.get(l.getProductoId()) : null;
            BigDecimal base = (p != null && p.getPrecioVenta() != null && p.getPrecioVenta().signum() > 0)
                    ? p.getPrecioVenta() : BigDecimal.ONE;
            BigDecimal peso = base.multiply(l.getCantidad());
            pesos.add(peso);
            suma = suma.add(peso);
        }
        // Si solo algunos tienen precio de catálogo, los demás se reparten por partes iguales.
        boolean mezclado = sinPrecio.stream().anyMatch(l -> l.getProductoId() == null || porId.get(l.getProductoId()) == null);
        for (int k = 0; k < sinPrecio.size(); k++) {
            RenglonLeidoDTO l = sinPrecio.get(k);
            BigDecimal parte = mezclado
                    ? resto.divide(BigDecimal.valueOf(sinPrecio.size()), 2, RoundingMode.HALF_UP)
                    : resto.multiply(pesos.get(k)).divide(suma, 2, RoundingMode.HALF_UP);
            l.setPrecioUnitario(parte.divide(l.getCantidad(), 0, RoundingMode.HALF_UP));
        }
    }

    private static String normalizarPago(String t) {
        if (t == null) return null;
        String x = t.toUpperCase();
        if (x.contains("NEQ")) return Venta.PAGO_NEQUI;
        if (x.contains("DAVI")) return Venta.PAGO_DAVIPLATA;
        if (x.contains("TRANSF") || x.contains("BANCOL")) return Venta.PAGO_TRANSFERENCIA;
        if (x.contains("TARJ") || x.contains("DATAF")) return Venta.PAGO_TARJETA;
        return Venta.PAGO_EFECTIVO;
    }

    /** Busca el producto cuyo nombre comparta más palabras con lo escrito. */
    static Long emparejarPorNombre(String descripcion, List<Producto> catalogo) {
        if (descripcion == null || descripcion.isBlank()) return null;
        Set<String> palabras = palabras(descripcion);
        if (palabras.isEmpty()) return null;

        Long mejor = null;
        double mejorPuntaje = 0;
        for (Producto p : catalogo) {
            Set<String> delProducto = palabras(p.getNombre() + " " + p.getCodigo());
            long coinciden = palabras.stream().filter(w -> delProducto.stream()
                    .anyMatch(x -> x.equals(w) || (w.length() >= 4 && x.startsWith(w)) || (x.length() >= 4 && w.startsWith(x))))
                    .count();
            double puntaje = (double) coinciden / palabras.size();
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejor = p.getId();
            }
        }
        return mejorPuntaje >= 0.5 ? mejor : null;
    }

    private static Set<String> palabras(String texto) {
        String limpio = Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9 ]", " ");
        Set<String> resultado = new HashSet<>();
        for (String w : limpio.split("\\s+")) {
            if (w.length() >= 2 && !Set.of("de", "la", "el", "en", "con", "para", "por", "und", "un", "x").contains(w)) {
                resultado.add(w);
            }
        }
        return resultado;
    }

    private static BigDecimal numero(JsonNode n) {
        if (n == null || n.isNull() || n.isMissingNode()) return null;
        if (n.isNumber()) return n.decimalValue();
        String crudo = n.asText("").trim().replace("½", "1/2");
        java.util.regex.Matcher fr = java.util.regex.Pattern.compile("^(\\d+)\\s*/\\s*(\\d+)$").matcher(crudo);
        if (fr.matches() && !"0".equals(fr.group(2))) {
            return new BigDecimal(fr.group(1)).divide(new BigDecimal(fr.group(2)), 4, RoundingMode.HALF_UP).stripTrailingZeros();
        }
        String t = crudo.replaceAll("[^0-9,.]", "");
        if (t.isEmpty()) return null;
        // En Colombia el punto separa miles: "35.000" -> 35000; la coma separa decimales.
        t = t.replace(".", "").replace(",", ".");
        try { return new BigDecimal(t); } catch (NumberFormatException e) { return null; }
    }

    private static String textoONull(JsonNode n) {
        if (n == null || n.isNull() || n.isMissingNode()) return null;
        String t = n.asText("").trim();
        return t.isEmpty() || t.equalsIgnoreCase("null") ? null : t;
    }

    private String cuerpo(String datosImagen, String mime, String texto, boolean sinRazonamiento) throws Exception {
        ObjectNode cuerpo = mapper.createObjectNode();
        ArrayNode partes = cuerpo.putArray("contents").addObject().putArray("parts");
        if (datosImagen != null) {
            partes.addObject().putObject("inline_data").put("mime_type", mime).put("data", datosImagen);
        }
        partes.addObject().put("text", texto);
        ObjectNode config = cuerpo.putObject("generationConfig");
        config.put("responseMimeType", "application/json");
        config.put("temperature", 0);
        if (sinRazonamiento) {
            // Leer un cuaderno no necesita "pensar": apagarlo hace la respuesta varias veces más rápida.
            config.putObject("thinkingConfig").put("thinkingBudget", 0);
        }
        return mapper.writeValueAsString(cuerpo);
    }

    /** Achica la foto a máx. 1600 px por lado en JPEG. Devuelve {bytes, mime}; si no se puede, la original. */
    static byte[][] reducirImagen(byte[] original, String tipoMime) {
        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(original));
            if (img == null) return new byte[][]{original, null};
            int max = Math.max(img.getWidth(), img.getHeight());
            if (max <= 1600 && original.length <= 900_000) return new byte[][]{original, null};
            double escala = Math.min(1.0, 1600.0 / max);
            int w = (int) Math.round(img.getWidth() * escala), h = (int) Math.round(img.getHeight() * escala);
            java.awt.image.BufferedImage salida = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = salida.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.drawImage(img, 0, 0, w, h, null);
            g.dispose();
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageWriter writer = javax.imageio.ImageIO.getImageWritersByFormatName("jpeg").next();
            javax.imageio.ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.82f);
            try (javax.imageio.stream.ImageOutputStream ios = javax.imageio.ImageIO.createImageOutputStream(out)) {
                writer.setOutput(ios);
                writer.write(null, new javax.imageio.IIOImage(salida, null, null), param);
            }
            writer.dispose();
            return new byte[][]{out.toByteArray(), "image/jpeg".getBytes()};
        } catch (Exception e) {
            return new byte[][]{original, null};
        }
    }

    @Override
    public String probarConexion() {
        if (!disponible()) return "Falta la clave: la variable GEMINI_API_KEY no está configurada (o el programa se abrió antes de crearla).";
        long inicio = System.currentTimeMillis();
        try {
            String resp = "";
            for (String m : modelosAProbar()) {
                HttpResponse<String> r = enviar(m, cuerpo(null, null, "Responde solo este JSON: {\"ok\": true}", true));
                if (r.statusCode() == 400 && r.body().toLowerCase().contains("thinking")) {
                    r = enviar(m, cuerpo(null, null, "Responde solo este JSON: {\"ok\": true}", false));
                }
                long seg = (System.currentTimeMillis() - inicio) / 1000;
                if (r.statusCode() == 200) return "OK: Google respondió en " + seg + " s con el modelo " + m + ". La lectura de fotos debería funcionar.";
                resp = "Google respondió " + r.statusCode() + " con el modelo " + m + " (" + mensajeDeError(r.body()) + ") en " + seg + " s.";
                if (r.statusCode() != 404) break;
            }
            return resp;
        } catch (Exception e) {
            log.warn("Prueba de conexión con Gemini falló", e);
            return "Sin conexión con Google después de " + (System.currentTimeMillis() - inicio) / 1000 + " s: "
                    + e.getClass().getSimpleName() + (e.getMessage() != null ? " - " + recortar(e.getMessage()) : "")
                    + ". Revisa internet, antivirus o firewall (deben dejar salir a Java).";
        }
    }

    private HttpResponse<String> enviar(String modeloNombre, String json) throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(urlBase + "/models/" + modeloNombre + ":generateContent"))
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return http.send(peticion, HttpResponse.BodyHandlers.ofString());
    }

    private List<String> modelosAProbar() {
        java.util.LinkedHashSet<String> modelos = new java.util.LinkedHashSet<>();
        modelos.add(modelo);
        modelos.add("gemini-2.5-flash");
        modelos.add("gemini-2.5-flash-lite");
        modelos.add("gemini-flash-latest");
        return new java.util.ArrayList<>(modelos);
    }

    /** Une el texto de todas las partes de la respuesta (sin las de "pensamiento"). */
    private static String textoDeRespuesta(JsonNode candidato) {
        StringBuilder sb = new StringBuilder();
        for (JsonNode parte : candidato.path("content").path("parts")) {
            if (parte.path("thought").asBoolean(false)) continue;
            sb.append(parte.path("text").asText(""));
        }
        return sb.toString().trim();
    }

    /** Saca el JSON aunque venga envuelto en ```json ... ``` o con texto alrededor. */
    private static String extraerJson(String t) {
        t = t.trim();
        int ini = -1;
        for (int k = 0; k < t.length(); k++) {
            char c = t.charAt(k);
            if (c == '{' || c == '[') { ini = k; break; }
        }
        int fin = Math.max(t.lastIndexOf('}'), t.lastIndexOf(']'));
        return (ini >= 0 && fin > ini) ? t.substring(ini, fin + 1) : t;
    }

    private String mensajeDeError(String cuerpo) {
        try {
            return recortar(mapper.readTree(cuerpo).path("error").path("message").asText(""));
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Acepta variaciones en lo que devuelve la IA: lista suelta, otra clave en
     * vez de "renglones" (ventas, items...) o nombres de campo distintos.
     */
    private JsonNode normalizarEstructura(JsonNode datos) {
        ObjectNode raiz;
        if (datos.isArray()) {
            raiz = mapper.createObjectNode();
            raiz.set("renglones", datos);
        } else if (datos.isObject()) {
            raiz = (ObjectNode) datos.deepCopy();
        } else {
            return mapper.createObjectNode();
        }
        if (!raiz.path("renglones").isArray()) {
            java.util.Iterator<Map.Entry<String, JsonNode>> it = raiz.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                if (e.getValue().isArray()) { raiz.set("renglones", e.getValue()); break; }
            }
        }
        ArrayNode lista = mapper.createArrayNode();
        for (JsonNode r : raiz.path("renglones")) {
            if (!r.isObject()) continue;
            ObjectNode o = (ObjectNode) r.deepCopy();
            copiarSiFalta(o, "descripcion", "producto", "nombre", "detalle", "texto", "item");
            copiarSiFalta(o, "cantidad", "cant", "unidades", "qty");
            copiarSiFalta(o, "precioUnitario", "precio", "valorUnitario", "precio_unitario");
            copiarSiFalta(o, "totalGrupo", "total", "valor", "subtotal", "valorTotal");
            copiarSiFalta(o, "metodoPago", "pago", "formaPago", "medioPago");
            lista.add(o);
        }
        raiz.set("renglones", lista);
        return raiz;
    }

    private static void copiarSiFalta(ObjectNode o, String destino, String... alternativas) {
        if (o.hasNonNull(destino)) return;
        for (String a : alternativas) {
            if (o.hasNonNull(a)) { o.set(destino, o.get(a)); return; }
        }
    }

    private static String recortar(String s, int max) {
        return s == null ? "" : (s.length() > max ? s.substring(0, max) + "…" : s);
    }

    private static String recortar(String s) {
        return s == null ? "" : (s.length() > 500 ? s.substring(0, 500) + "…" : s);
    }
}
