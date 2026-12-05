package com.bodegazo.ferreteria.domicilio;

import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.entity.Producto;
import com.bodegazo.ferreteria.entity.ProductoLogistica;
import com.bodegazo.ferreteria.entity.Vehiculo;
import com.bodegazo.ferreteria.entity.ZonaDomicilio;
import com.bodegazo.ferreteria.repository.ProductoLogisticaRepository;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.repository.VehiculoRepository;
import com.bodegazo.ferreteria.repository.ZonaDomicilioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Calcula el costo del domicilio de un pedido con las reglas que configura
 * el administrador: zona (ciudad/barrio), distancia desde la bodega, peso,
 * volumen y largo de los materiales, cantidad de unidades y el vehículo
 * disponible más pequeño que pueda llevarlos.
 *
 * Si falta algún dato o el pedido supera los límites, NO inventa un valor:
 * lo deja "pendiente de cotización" y dice por qué.
 */
@Service
@Transactional(readOnly = true)
public class DomicilioService {

    private static final BigDecimal RADIO_TIERRA_KM = BigDecimal.valueOf(6371.0);

    private final ConfigDomicilio config;
    private final ZonaDomicilioRepository zonaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ProductoRepository productoRepository;
    private final ProductoLogisticaRepository logisticaRepository;

    public DomicilioService(ConfigDomicilio config, ZonaDomicilioRepository zonaRepository,
                            VehiculoRepository vehiculoRepository, ProductoRepository productoRepository,
                            ProductoLogisticaRepository logisticaRepository) {
        this.config = config;
        this.zonaRepository = zonaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.productoRepository = productoRepository;
        this.logisticaRepository = logisticaRepository;
    }

    /** Lo que se necesita saber del pedido para calcular. */
    public record Solicitud(String tipoEntrega, String ciudad, String barrio, BigDecimal latitud, BigDecimal longitud,
                            Map<Long, BigDecimal> cantidadesPorProducto, BigDecimal subtotalProductos) {
    }

    public ResultadoDomicilio calcular(Solicitud s) {
        ResultadoDomicilio r = new ResultadoDomicilio();
        if (Pedido.ENTREGA_RECOGER.equals(s.tipoEntrega())) {
            r.setEstado(Pedido.DOMI_NO_APLICA);
            r.setDetalle("El cliente recoge en la bodega.");
            return r;
        }

        calcularCarga(s, r);

        // Distancia aproximada: línea recta desde la bodega × factor de calles.
        if (s.latitud() != null && s.longitud() != null) {
            if (config.bool(ConfigDomicilio.BODEGA_CONFIRMADA)) {
                BigDecimal lat = config.numero(ConfigDomicilio.BODEGA_LAT);
                BigDecimal lng = config.numero(ConfigDomicilio.BODEGA_LNG);
                if (lat != null && lng != null) {
                    BigDecimal factor = config.numero(ConfigDomicilio.FACTOR_RUTA);
                    r.setDistanciaKm(distanciaKm(lat, lng, s.latitud(), s.longitud())
                            .multiply(factor == null ? BigDecimal.ONE : factor).setScale(2, RoundingMode.HALF_UP));
                }
            }
        }

        if (!config.bool(ConfigDomicilio.ACTIVO)) {
            r.getMotivos().add("los domicilios automáticos están pausados por la bodega");
        }

        // Pedido voluminoso o pesado: siempre se cotiza a mano.
        BigDecimal maxPeso = config.numero(ConfigDomicilio.MAX_PESO_KG);
        BigDecimal maxVol = config.numero(ConfigDomicilio.MAX_VOLUMEN_M3);
        BigDecimal maxUnid = config.numero(ConfigDomicilio.MAX_UNIDADES);
        if (r.getPesoKg() != null && maxPeso != null && r.getPesoKg().compareTo(maxPeso) > 0) {
            r.getMotivos().add("el pedido pesa " + kg(r.getPesoKg()) + " (más de " + kg(maxPeso) + ")");
        }
        if (r.getVolumenM3() != null && maxVol != null && r.getVolumenM3().compareTo(maxVol) > 0) {
            r.getMotivos().add("el pedido ocupa " + num(r.getVolumenM3()) + " m³ (más de " + num(maxVol) + " m³)");
        }
        if (maxUnid != null && r.getUnidades().compareTo(maxUnid) > 0) {
            r.getMotivos().add("son " + num(r.getUnidades()) + " unidades (más de " + num(maxUnid) + ")");
        }

        ZonaDomicilio zona = buscarZona(s.ciudad(), s.barrio(), r.getDistanciaKm(), r);
        r.setZona(zona);
        if (zona == null) {
            r.getMotivos().add("la dirección está fuera de las zonas con tarifa configurada");
        } else if (Boolean.TRUE.equals(zona.getRequiereCotizacion())) {
            r.getMotivos().add("el sector " + zona.getNombre() + " requiere cotización manual");
        }

        Vehiculo vehiculo = r.getPesoKg() == null ? null : elegirVehiculo(r);
        r.setVehiculo(vehiculo);
        if (r.getPesoKg() != null && vehiculo == null) {
            r.getMotivos().add("no hay un vehículo disponible con capacidad para este pedido");
        }

        if (r.getMotivos().isEmpty() && zona != null && vehiculo != null && r.getDistanciaKm() == null
                && (zona.getCostoPorKm().signum() > 0 || vehiculo.getCostoPorKm().signum() > 0)) {
            r.setFaltaUbicacion(true);
            r.getMotivos().add("falta marcar la ubicación en el mapa para medir la distancia");
        }

        if (!r.getMotivos().isEmpty()) {
            r.setEstado(Pedido.DOMI_PENDIENTE);
            r.setCosto(BigDecimal.ZERO);
            r.setDetalle("Requiere cotización: " + r.getMotivosTexto() + ".");
            return r;
        }

        // ---- Tarifa automática ----
        BigDecimal km = r.getDistanciaKm() == null ? BigDecimal.ZERO : r.getDistanciaKm();
        BigDecimal costo = zona.getTarifaBase()
                .add(vehiculo.getTarifaBase())
                .add(km.multiply(zona.getCostoPorKm().add(vehiculo.getCostoPorKm())))
                .add(r.getPesoKg().multiply(config.numeroOCero(ConfigDomicilio.COSTO_POR_KG)))
                .add(zona.getRecargo());
        BigDecimal minimo = config.numeroOCero(ConfigDomicilio.COSTO_MINIMO).max(zona.getCostoMinimo());
        costo = costo.max(minimo);
        BigDecimal redondeo = config.numero(ConfigDomicilio.REDONDEO);
        if (redondeo != null && redondeo.signum() > 0) {
            costo = costo.divide(redondeo, 0, RoundingMode.CEILING).multiply(redondeo);
        }
        StringBuilder detalle = new StringBuilder("Zona ").append(zona.getNombre())
                .append(" · ").append(vehiculo.getNombre())
                .append(" · ").append(kg(r.getPesoKg()));
        if (r.getDistanciaKm() != null) detalle.append(" · ").append(num(r.getDistanciaKm())).append(" km aprox.");
        if (zona.getGratisDesde() != null && zona.getGratisDesde().signum() > 0 && s.subtotalProductos() != null
                && s.subtotalProductos().compareTo(zona.getGratisDesde()) >= 0) {
            costo = BigDecimal.ZERO;
            detalle.append(" · domicilio gratis por compra mayor a $").append(num(zona.getGratisDesde()));
        }
        r.setCosto(costo.setScale(2, RoundingMode.HALF_UP));
        r.setEstado(Pedido.DOMI_CALCULADO);
        r.setDetalle(detalle.toString());
        return r;
    }

    /** Peso, volumen, largo y unidades del pedido. Si un producto no tiene peso, el peso total queda en null. */
    private void calcularCarga(Solicitud s, ResultadoDomicilio r) {
        BigDecimal peso = BigDecimal.ZERO;
        BigDecimal volumen = BigDecimal.ZERO;
        BigDecimal largo = BigDecimal.ZERO;
        BigDecimal unidades = BigDecimal.ZERO;
        boolean volumenCompleto = true;
        List<String> sinPeso = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> e : s.cantidadesPorProducto().entrySet()) {
            Producto p = productoRepository.findById(e.getKey()).orElse(null);
            if (p == null) continue;
            BigDecimal cant = e.getValue();
            unidades = unidades.add(cant);
            ProductoLogistica l = logisticaRepository.findById(p.getId()).orElse(null);
            BigDecimal pesoU = l != null && l.getPesoKg() != null ? l.getPesoKg()
                    : config.numero(ConfigDomicilio.PREFIJO_PESO_TIPO + p.getTipoProducto());
            BigDecimal volU = l != null && l.getVolumenM3() != null ? l.getVolumenM3()
                    : config.numero(ConfigDomicilio.PREFIJO_VOLUMEN_TIPO + p.getTipoProducto());
            if (pesoU == null) {
                sinPeso.add(p.getNombre());
            } else {
                peso = peso.add(pesoU.multiply(cant));
            }
            if (volU == null) {
                volumenCompleto = false;
            } else {
                volumen = volumen.add(volU.multiply(cant));
            }
            if (p.getLargoM() != null) largo = largo.max(p.getLargoM());
        }
        r.setUnidades(unidades);
        r.setLargoMaxM(largo);
        r.setVolumenM3(volumenCompleto ? volumen.setScale(3, RoundingMode.HALF_UP) : null);
        if (sinPeso.isEmpty()) {
            r.setPesoKg(peso.setScale(2, RoundingMode.HALF_UP));
        } else {
            r.getMotivos().add("falta el peso de: " + String.join(", ", sinPeso));
        }
    }

    /** Zona por ciudad y barrio; si la zona no lista barrios, cubre toda la ciudad (hasta su distancia máxima). */
    private ZonaDomicilio buscarZona(String ciudad, String barrio, BigDecimal km, ResultadoDomicilio r) {
        String c = normalizar(ciudad);
        String b = normalizar(barrio);
        if (c.isEmpty()) return null;
        List<ZonaDomicilio> deLaCiudad = zonaRepository.findByActivaTrueOrderByNombreAsc().stream()
                .filter(z -> normalizar(z.getCiudad()).equals(c)).toList();

        // 1) La zona que nombra el barrio.
        if (!b.isEmpty()) {
            for (ZonaDomicilio z : deLaCiudad) {
                if (z.getBarrios() != null && Arrays.stream(z.getBarrios().split("[,;\\n]"))
                        .map(DomicilioService::normalizar).anyMatch(b::equals)) {
                    return z;
                }
            }
        }
        // 2) Zonas de toda la ciudad, la de menor alcance que cubra la distancia.
        List<ZonaDomicilio> generales = deLaCiudad.stream()
                .filter(z -> z.getBarrios() == null || z.getBarrios().isBlank())
                .sorted(Comparator.comparing(ZonaDomicilio::getKmHasta, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        for (ZonaDomicilio z : generales) {
            if (z.getKmHasta() == null) return z;
            if (km == null) {
                r.setFaltaUbicacion(true);
                continue; // sin ubicación no se sabe si cae dentro de esta zona
            }
            if (km.compareTo(z.getKmHasta()) <= 0) return z;
        }
        return null;
    }

    /** El vehículo disponible más pequeño que aguante peso, volumen y largo. */
    private Vehiculo elegirVehiculo(ResultadoDomicilio r) {
        return vehiculoRepository.findByActivoTrueOrderByCapacidadKgAsc().stream()
                .filter(v -> Boolean.TRUE.equals(v.getDisponible()))
                .filter(v -> v.getCapacidadKg().compareTo(r.getPesoKg()) >= 0)
                .filter(v -> r.getVolumenM3() == null || v.getCapacidadM3().compareTo(r.getVolumenM3()) >= 0)
                .filter(v -> r.getLargoMaxM() == null || v.getLargoMaxM().compareTo(r.getLargoMaxM()) >= 0)
                .findFirst().orElse(null);
    }

    /** Distancia en línea recta (fórmula del haversine), en km. */
    static BigDecimal distanciaKm(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        double la1 = Math.toRadians(lat1.doubleValue());
        double la2 = Math.toRadians(lat2.doubleValue());
        double dLa = la2 - la1;
        double dLo = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(dLa / 2) * Math.sin(dLa / 2)
                + Math.cos(la1) * Math.cos(la2) * Math.sin(dLo / 2) * Math.sin(dLo / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RADIO_TIERRA_KM.multiply(BigDecimal.valueOf(c));
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    private static String num(BigDecimal n) {
        return n.stripTrailingZeros().toPlainString();
    }

    private static String kg(BigDecimal n) {
        return num(n.setScale(1, RoundingMode.HALF_UP)) + " kg";
    }
}
