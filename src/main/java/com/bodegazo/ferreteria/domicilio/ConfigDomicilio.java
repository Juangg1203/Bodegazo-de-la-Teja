package com.bodegazo.ferreteria.domicilio;

import com.bodegazo.ferreteria.entity.Configuracion;
import com.bodegazo.ferreteria.repository.ConfiguracionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parámetros generales de domicilios, guardados en la tabla configuraciones
 * (los mismos que el administrador cambia en "Configurar domicilios").
 */
@Component
public class ConfigDomicilio {

    public static final String ACTIVO = "DOMICILIO_ACTIVO";
    public static final String BODEGA_LAT = "DOMICILIO_BODEGA_LAT";
    public static final String BODEGA_LNG = "DOMICILIO_BODEGA_LNG";
    public static final String BODEGA_CONFIRMADA = "DOMICILIO_BODEGA_CONFIRMADA";
    public static final String FACTOR_RUTA = "DOMICILIO_FACTOR_RUTA";
    public static final String COSTO_MINIMO = "DOMICILIO_COSTO_MINIMO";
    public static final String COSTO_POR_KG = "DOMICILIO_COSTO_POR_KG";
    public static final String MAX_PESO_KG = "DOMICILIO_MAX_PESO_KG";
    public static final String MAX_VOLUMEN_M3 = "DOMICILIO_MAX_VOLUMEN_M3";
    public static final String MAX_UNIDADES = "DOMICILIO_MAX_UNIDADES";
    public static final String REDONDEO = "DOMICILIO_REDONDEO";
    public static final String PREFIJO_PESO_TIPO = "DOMICILIO_PESO_";
    public static final String PREFIJO_VOLUMEN_TIPO = "DOMICILIO_VOLUMEN_";

    /** Valores iniciales (los mismos que siembra la migración). */
    public static final Map<String, String> POR_DEFECTO = new LinkedHashMap<>();
    static {
        POR_DEFECTO.put(ACTIVO, "true");
        POR_DEFECTO.put(BODEGA_LAT, "7.1193");
        POR_DEFECTO.put(BODEGA_LNG, "-73.1227");
        POR_DEFECTO.put(BODEGA_CONFIRMADA, "false");
        POR_DEFECTO.put(FACTOR_RUTA, "1.35");
        POR_DEFECTO.put(COSTO_MINIMO, "8000");
        POR_DEFECTO.put(COSTO_POR_KG, "0");
        POR_DEFECTO.put(MAX_PESO_KG, "500");
        POR_DEFECTO.put(MAX_VOLUMEN_M3, "3");
        POR_DEFECTO.put(MAX_UNIDADES, "80");
        POR_DEFECTO.put(REDONDEO, "500");
    }

    private final ConfiguracionRepository repo;

    public ConfigDomicilio(ConfiguracionRepository repo) {
        this.repo = repo;
    }

    public String texto(String clave) {
        return repo.findByClave(clave).map(Configuracion::getValor)
                .orElse(POR_DEFECTO.getOrDefault(clave, ""));
    }

    public boolean bool(String clave) {
        return "true".equalsIgnoreCase(texto(clave).trim());
    }

    /** Número o null si está vacío o mal escrito. */
    public BigDecimal numero(String clave) {
        String v = texto(clave);
        if (v == null || v.isBlank()) return null;
        try {
            return new BigDecimal(v.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public BigDecimal numeroOCero(String clave) {
        BigDecimal n = numero(clave);
        return n == null ? BigDecimal.ZERO : n;
    }

    @Transactional
    public void guardar(String clave, String valor, String descripcion) {
        Configuracion c = repo.findByClave(clave).orElseGet(() -> {
            Configuracion nueva = new Configuracion();
            nueva.setClave(clave);
            nueva.setDescripcion(descripcion);
            return nueva;
        });
        c.setValor(valor == null ? "" : valor.trim());
        c.setFechaActualizacion(OffsetDateTime.now());
        repo.save(c);
    }
}
