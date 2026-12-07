package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.domicilio.ConfigDomicilio;
import com.bodegazo.ferreteria.entity.Conductor;
import com.bodegazo.ferreteria.entity.Producto;
import com.bodegazo.ferreteria.entity.ProductoLogistica;
import com.bodegazo.ferreteria.entity.Vehiculo;
import com.bodegazo.ferreteria.entity.ZonaDomicilio;
import com.bodegazo.ferreteria.repository.ConductorRepository;
import com.bodegazo.ferreteria.repository.ProductoLogisticaRepository;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.repository.VehiculoRepository;
import com.bodegazo.ferreteria.repository.ZonaDomicilioRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Configurar domicilios": zonas y tarifas, vehículos y su capacidad,
 * conductores, pesos de los productos y reglas generales del cálculo.
 */
@Controller
@RequestMapping("/administracion/domicilios")
public class DomicilioAdminController {

    static final Map<String, String> TIPOS_PRODUCTO = new LinkedHashMap<>();
    static {
        TIPOS_PRODUCTO.put(Producto.TEJA_UPVC, "Tejas UPVC");
        TIPOS_PRODUCTO.put(Producto.IMPERMEABILIZANTE, "Impermeabilizantes");
        TIPOS_PRODUCTO.put(Producto.ACCESORIO, "Accesorios");
    }

    private final ConfigDomicilio config;
    private final ZonaDomicilioRepository zonaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ConductorRepository conductorRepository;
    private final ProductoRepository productoRepository;
    private final ProductoLogisticaRepository logisticaRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.bodegazo.ferreteria.pedidos.DatosPago datosPago;

    public DomicilioAdminController(ConfigDomicilio config, ZonaDomicilioRepository zonaRepository,
                                    VehiculoRepository vehiculoRepository, ConductorRepository conductorRepository,
                                    ProductoRepository productoRepository, ProductoLogisticaRepository logisticaRepository) {
        this.config = config;
        this.zonaRepository = zonaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.conductorRepository = conductorRepository;
        this.productoRepository = productoRepository;
        this.logisticaRepository = logisticaRepository;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) Long zona, @RequestParam(required = false) Long vehiculo,
                      @RequestParam(required = false) Long conductor, Model model) {
        model.addAttribute("pageTitle", "Configurar domicilios");
        Map<String, String> general = new LinkedHashMap<>();
        for (String k : ConfigDomicilio.POR_DEFECTO.keySet()) general.put(k, config.texto(k));
        for (String t : TIPOS_PRODUCTO.keySet()) {
            general.put(ConfigDomicilio.PREFIJO_PESO_TIPO + t, config.texto(ConfigDomicilio.PREFIJO_PESO_TIPO + t));
            general.put(ConfigDomicilio.PREFIJO_VOLUMEN_TIPO + t, config.texto(ConfigDomicilio.PREFIJO_VOLUMEN_TIPO + t));
        }
        model.addAttribute("cfg", general);
        model.addAttribute("cuentasPago", datosPago.casillas());
        model.addAttribute("tiposProducto", TIPOS_PRODUCTO);
        model.addAttribute("zonas", zonaRepository.findAllByOrderByCiudadAscNombreAsc());
        model.addAttribute("vehiculos", vehiculoRepository.findAllByOrderByCapacidadKgAsc());
        model.addAttribute("conductores", conductorRepository.findAllByOrderByNombreAsc());
        model.addAttribute("zonaForm", zona == null ? nuevaZona() : zonaRepository.findById(zona).orElse(nuevaZona()));
        model.addAttribute("vehiculoForm", vehiculo == null ? nuevoVehiculo() : vehiculoRepository.findById(vehiculo).orElse(nuevoVehiculo()));
        model.addAttribute("conductorForm", conductor == null ? new Conductor() : conductorRepository.findById(conductor).orElse(new Conductor()));

        List<Producto> productos = productoRepository.findAll(Sort.by("tipoProducto", "nombre"));
        Map<Long, ProductoLogistica> logistica = new HashMap<>();
        logisticaRepository.findAll().forEach(l -> logistica.put(l.getProductoId(), l));
        model.addAttribute("productos", productos);
        model.addAttribute("logistica", logistica);

        // Qué falta para que el cálculo automático funcione.
        boolean hayZona = zonaRepository.findByActivaTrueOrderByNombreAsc().stream().anyMatch(z -> !Boolean.TRUE.equals(z.getRequiereCotizacion()));
        boolean hayVehiculo = vehiculoRepository.findByActivoTrueOrderByCapacidadKgAsc().stream().anyMatch(v -> Boolean.TRUE.equals(v.getDisponible()));
        long sinPeso = productos.stream().filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .filter(p -> (logistica.get(p.getId()) == null || logistica.get(p.getId()).getPesoKg() == null)
                        && config.numero(ConfigDomicilio.PREFIJO_PESO_TIPO + p.getTipoProducto()) == null)
                .count();
        model.addAttribute("hayZona", hayZona);
        model.addAttribute("hayVehiculo", hayVehiculo);
        model.addAttribute("productosSinPeso", sinPeso);
        model.addAttribute("bodegaConfirmada", config.bool(ConfigDomicilio.BODEGA_CONFIRMADA));
        return "pages/admin/domicilios";
    }

    /** Nequi y cuentas para consignar que ve el cliente cuando compra por WhatsApp. */
    @PostMapping("/cuentas")
    public String cuentas(@RequestParam(name = "cuenta", required = false) List<String> cuentas, RedirectAttributes ra) {
        List<String> claves = com.bodegazo.ferreteria.pedidos.DatosPago.CLAVES_CUENTAS;
        for (int i = 0; i < claves.size(); i++) {
            String v = cuentas != null && i < cuentas.size() && cuentas.get(i) != null ? cuentas.get(i).trim() : "";
            if (v.length() > 250) v = v.substring(0, 250);
            config.guardar(claves.get(i), v, "Cuenta para pagar compras por WhatsApp #" + (i + 1));
        }
        ra.addFlashAttribute("mensaje", "Cuentas para pagar guardadas.");
        return "redirect:/administracion/domicilios#cuentas";
    }

    @PostMapping("/general")
    public String general(HttpServletRequest req, RedirectAttributes ra) {
        try {
            for (String k : List.of(ConfigDomicilio.COSTO_MINIMO, ConfigDomicilio.COSTO_POR_KG, ConfigDomicilio.MAX_PESO_KG,
                    ConfigDomicilio.MAX_VOLUMEN_M3, ConfigDomicilio.MAX_UNIDADES, ConfigDomicilio.REDONDEO,
                    ConfigDomicilio.FACTOR_RUTA, ConfigDomicilio.BODEGA_LAT, ConfigDomicilio.BODEGA_LNG)) {
                config.guardar(k, numeroValido(req.getParameter(k), k), "Domicilios: " + k);
            }
            for (String t : TIPOS_PRODUCTO.keySet()) {
                String kp = ConfigDomicilio.PREFIJO_PESO_TIPO + t;
                String kv = ConfigDomicilio.PREFIJO_VOLUMEN_TIPO + t;
                config.guardar(kp, numeroValido(req.getParameter(kp), kp), "Domicilios: peso por defecto (kg) de " + t);
                config.guardar(kv, numeroValido(req.getParameter(kv), kv), "Domicilios: volumen por defecto (m3) de " + t);
            }
            config.guardar(ConfigDomicilio.ACTIVO, req.getParameter(ConfigDomicilio.ACTIVO) != null ? "true" : "false",
                    "Domicilios: cálculo automático activo");
            if (req.getParameter("confirmarBodega") != null) {
                config.guardar(ConfigDomicilio.BODEGA_CONFIRMADA, "true", "Domicilios: ubicación de la bodega confirmada");
            }
            ra.addFlashAttribute("mensaje", "Reglas generales guardadas.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administracion/domicilios#general";
    }

    @PostMapping("/zonas")
    public String guardarZona(@ModelAttribute ZonaDomicilio form, RedirectAttributes ra) {
        if (vacio(form.getNombre()) || vacio(form.getCiudad())) {
            ra.addFlashAttribute("error", "La zona necesita nombre y ciudad.");
            return "redirect:/administracion/domicilios#zonas";
        }
        ZonaDomicilio z = form.getId() == null ? new ZonaDomicilio() : zonaRepository.findById(form.getId()).orElse(new ZonaDomicilio());
        z.setNombre(form.getNombre().trim());
        z.setCiudad(form.getCiudad().trim());
        z.setBarrios(vacio(form.getBarrios()) ? null : form.getBarrios().trim());
        z.setKmHasta(form.getKmHasta());
        z.setTarifaBase(cero(form.getTarifaBase()));
        z.setCostoPorKm(cero(form.getCostoPorKm()));
        z.setCostoMinimo(cero(form.getCostoMinimo()));
        z.setGratisDesde(form.getGratisDesde());
        z.setRecargo(cero(form.getRecargo()));
        z.setRequiereCotizacion(Boolean.TRUE.equals(form.getRequiereCotizacion()));
        z.setActiva(Boolean.TRUE.equals(form.getActiva()));
        zonaRepository.save(z);
        ra.addFlashAttribute("mensaje", "Zona \"" + z.getNombre() + "\" guardada.");
        return "redirect:/administracion/domicilios#zonas";
    }

    @PostMapping("/zonas/{id}/eliminar")
    public String eliminarZona(@PathVariable Long id, RedirectAttributes ra) {
        try {
            zonaRepository.deleteById(id);
            zonaRepository.flush();
            ra.addFlashAttribute("mensaje", "Zona eliminada.");
        } catch (DataIntegrityViolationException e) {
            zonaRepository.findById(id).ifPresent(z -> { z.setActiva(false); zonaRepository.save(z); });
            ra.addFlashAttribute("mensaje", "La zona ya se usó en pedidos: quedó desactivada en vez de borrada.");
        }
        return "redirect:/administracion/domicilios#zonas";
    }

    @PostMapping("/vehiculos")
    public String guardarVehiculo(@ModelAttribute Vehiculo form, RedirectAttributes ra) {
        if (vacio(form.getNombre()) || form.getCapacidadKg() == null || form.getLargoMaxM() == null) {
            ra.addFlashAttribute("error", "El vehículo necesita nombre, capacidad en kg y largo máximo.");
            return "redirect:/administracion/domicilios#vehiculos";
        }
        Vehiculo v = form.getId() == null ? new Vehiculo() : vehiculoRepository.findById(form.getId()).orElse(new Vehiculo());
        v.setNombre(form.getNombre().trim());
        v.setTipo(vacio(form.getTipo()) ? "CARRO" : form.getTipo());
        v.setPlaca(vacio(form.getPlaca()) ? null : form.getPlaca().trim().toUpperCase());
        v.setCapacidadKg(form.getCapacidadKg());
        v.setCapacidadM3(form.getCapacidadM3() == null ? BigDecimal.valueOf(999) : form.getCapacidadM3());
        v.setLargoMaxM(form.getLargoMaxM());
        v.setTarifaBase(cero(form.getTarifaBase()));
        v.setCostoPorKm(cero(form.getCostoPorKm()));
        v.setDisponible(Boolean.TRUE.equals(form.getDisponible()));
        v.setActivo(Boolean.TRUE.equals(form.getActivo()));
        vehiculoRepository.save(v);
        ra.addFlashAttribute("mensaje", "Vehículo \"" + v.getNombre() + "\" guardado.");
        return "redirect:/administracion/domicilios#vehiculos";
    }

    @PostMapping("/vehiculos/{id}/eliminar")
    public String eliminarVehiculo(@PathVariable Long id, RedirectAttributes ra) {
        try {
            vehiculoRepository.deleteById(id);
            vehiculoRepository.flush();
            ra.addFlashAttribute("mensaje", "Vehículo eliminado.");
        } catch (DataIntegrityViolationException e) {
            vehiculoRepository.findById(id).ifPresent(v -> { v.setActivo(false); vehiculoRepository.save(v); });
            ra.addFlashAttribute("mensaje", "El vehículo ya se usó: quedó desactivado en vez de borrado.");
        }
        return "redirect:/administracion/domicilios#vehiculos";
    }

    @PostMapping("/conductores")
    public String guardarConductor(@ModelAttribute Conductor form, RedirectAttributes ra) {
        if (vacio(form.getNombre())) {
            ra.addFlashAttribute("error", "Escribe el nombre del conductor.");
            return "redirect:/administracion/domicilios#conductores";
        }
        Conductor c = form.getId() == null ? new Conductor() : conductorRepository.findById(form.getId()).orElse(new Conductor());
        c.setNombre(form.getNombre().trim());
        c.setTelefono(vacio(form.getTelefono()) ? null : form.getTelefono().trim());
        c.setDocumento(vacio(form.getDocumento()) ? null : form.getDocumento().trim());
        c.setActivo(Boolean.TRUE.equals(form.getActivo()));
        conductorRepository.save(c);
        ra.addFlashAttribute("mensaje", "Conductor \"" + c.getNombre() + "\" guardado.");
        return "redirect:/administracion/domicilios#conductores";
    }

    @PostMapping("/conductores/{id}/eliminar")
    public String eliminarConductor(@PathVariable Long id, RedirectAttributes ra) {
        try {
            conductorRepository.deleteById(id);
            conductorRepository.flush();
            ra.addFlashAttribute("mensaje", "Conductor eliminado.");
        } catch (DataIntegrityViolationException e) {
            conductorRepository.findById(id).ifPresent(c -> { c.setActivo(false); conductorRepository.save(c); });
            ra.addFlashAttribute("mensaje", "El conductor ya tiene rutas: quedó inactivo en vez de borrado.");
        }
        return "redirect:/administracion/domicilios#conductores";
    }

    /** Guarda de una vez el peso y el volumen de todos los productos. */
    @PostMapping("/pesos")
    public String pesos(HttpServletRequest req, RedirectAttributes ra) {
        try {
            int n = 0;
            for (Producto p : productoRepository.findAll()) {
                String peso = req.getParameter("peso_" + p.getId());
                String vol = req.getParameter("vol_" + p.getId());
                if (peso == null && vol == null) continue;
                BigDecimal pe = numero(peso, "peso de " + p.getNombre());
                BigDecimal vo = numero(vol, "volumen de " + p.getNombre());
                ProductoLogistica l = logisticaRepository.findById(p.getId()).orElse(null);
                if (pe == null && vo == null) {
                    if (l != null) logisticaRepository.delete(l);
                    continue;
                }
                if (l == null) {
                    l = new ProductoLogistica();
                    l.setProductoId(p.getId());
                }
                l.setPesoKg(pe);
                l.setVolumenM3(vo);
                logisticaRepository.save(l);
                n++;
            }
            ra.addFlashAttribute("mensaje", "Pesos y medidas guardados (" + n + " productos).");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administracion/domicilios#pesos";
    }

    private static ZonaDomicilio nuevaZona() {
        ZonaDomicilio z = new ZonaDomicilio();
        z.setCiudad("Bucaramanga");
        return z;
    }

    private static Vehiculo nuevoVehiculo() {
        Vehiculo v = new Vehiculo();
        v.setTipo("CARRO");
        return v;
    }

    private static String numeroValido(String v, String campo) {
        BigDecimal n = numero(v, campo);
        return n == null ? "" : n.toPlainString();
    }

    private static BigDecimal numero(String v, String campo) {
        if (v == null || v.isBlank()) return null;
        try {
            BigDecimal n = new BigDecimal(v.trim().replace(",", "."));
            if (n.signum() < 0 && !campo.endsWith("_LNG") && !campo.endsWith("_LAT")) {
                throw new IllegalArgumentException("El valor de " + campo + " no puede ser negativo.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Revisa el número de " + campo + ": \"" + v + "\".");
        }
    }

    private static BigDecimal cero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
