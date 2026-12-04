package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.ItemVentaRapidaDTO;
import com.bodegazo.ferreteria.dto.LecturaFotoDTO;
import com.bodegazo.ferreteria.dto.RenglonLeidoDTO;
import com.bodegazo.ferreteria.dto.VentaRapidaFormDTO;
import com.bodegazo.ferreteria.entity.Venta;
import com.bodegazo.ferreteria.exception.RecursoNoEncontradoException;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import com.bodegazo.ferreteria.service.LecturaFotoService;
import com.bodegazo.ferreteria.service.VentaRapidaService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * "Ventas del cuaderno": se toma una foto de la página del cuaderno
 * donde se anotan las ventas del día, el sistema la lee, la persona
 * revisa/corrige los renglones y al confirmar se registra la venta
 * con esa fecha y se descuenta el inventario.
 */
@Controller
public class VentaCuadernoController {

    private final LecturaFotoService lecturaFotoService;
    private final VentaRapidaService ventaRapidaService;
    private final ProductoRepository productoRepository;

    public VentaCuadernoController(LecturaFotoService lecturaFotoService, VentaRapidaService ventaRapidaService,
                                   ProductoRepository productoRepository) {
        this.lecturaFotoService = lecturaFotoService;
        this.ventaRapidaService = ventaRapidaService;
        this.productoRepository = productoRepository;
    }

    @GetMapping("/ventas/cuaderno")
    public String inicio(@RequestParam(required = false) String manual, Model model) {
        if (manual != null) {
            prepararRevision(model, LecturaFotoSoporte.vacia(), null, hoy().toString(), Venta.PAGO_EFECTIVO);
        } else {
            model.addAttribute("pageTitle", "Ventas del cuaderno");
            model.addAttribute("lecturaDisponible", lecturaFotoService.disponible());
        }
        return "pages/ventas-cuaderno";
    }

    @GetMapping("/ventas/cuaderno/probar-conexion")
    public String probarConexion(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("resultadoConexion", lecturaFotoService.probarConexion());
        return "redirect:/ventas/cuaderno";
    }

    @PostMapping("/ventas/cuaderno/leer")
    public String leer(@RequestParam("foto") MultipartFile foto, Model model) throws IOException {
        if (!LecturaFotoSoporte.esImagen(foto)) {
            model.addAttribute("pageTitle", "Ventas del cuaderno");
            model.addAttribute("lecturaDisponible", lecturaFotoService.disponible());
            model.addAttribute("error", "Sube una foto (JPG o PNG) de la página del cuaderno.");
            return "pages/ventas-cuaderno";
        }
        LecturaFotoDTO lectura = lecturaFotoService.leerCuadernoVentas(foto.getBytes(), foto.getContentType());
        String fecha = lectura.getFecha() != null ? lectura.getFecha() : hoy().toString();
        prepararRevision(model, lectura, LecturaFotoSoporte.comoDataUrl(foto), fecha, Venta.PAGO_EFECTIVO);
        return "pages/ventas-cuaderno";
    }

    @PostMapping("/ventas/cuaderno")
    public String guardar(@ModelAttribute VentaRapidaFormDTO form,
                          @RequestParam(required = false) String fotoDataUrl,
                          @AuthenticationPrincipal CustomUserPrincipal usuario,
                          Model model, RedirectAttributes redirectAttributes) {
        if (form.getFecha() == null) form.setFecha(hoy());
        try {
            // Una venta por forma de pago (efectivo, Nequi, Daviplata...), todas a "Cliente Mostrador".
            java.util.Map<String, VentaRapidaFormDTO> porPago = new java.util.LinkedHashMap<>();
            Long idOtros = null;
            if (form.getItems() != null) {
                for (ItemVentaRapidaDTO item : form.getItems()) {
                    if (item == null || item.getProductoId() == null) continue;
                    if (item.getProductoId() == -1L) {
                        if (idOtros == null) idOtros = ventaRapidaService.idProductoOtros();
                        item.setProductoId(idOtros);
                    }
                    String pago = (item.getMetodoPago() == null || item.getMetodoPago().isBlank())
                            ? Venta.PAGO_EFECTIVO : item.getMetodoPago();
                    VentaRapidaFormDTO f = porPago.computeIfAbsent(pago, k -> {
                        VentaRapidaFormDTO nuevo = new VentaRapidaFormDTO();
                        nuevo.setClienteNuevoDocumento("MOSTRADOR");
                        nuevo.setClienteNuevoNombre("Cliente");
                        nuevo.setClienteNuevoApellido("Mostrador");
                        nuevo.setMetodoPago(k);
                        nuevo.setFecha(form.getFecha());
                        nuevo.setItems(new java.util.ArrayList<>());
                        return nuevo;
                    });
                    f.getItems().add(item);
                }
            }
            if (porPago.isEmpty()) {
                throw new IllegalArgumentException("Agrega al menos un renglón con producto, cantidad y precio.");
            }
            java.util.List<Long> ids = ventaRapidaService.registrarVarias(new java.util.ArrayList<>(porPago.values()), usuario.getId());
            redirectAttributes.addFlashAttribute("mensaje", ids.size() == 1
                    ? "Ventas del cuaderno registradas (venta #" + ids.get(0) + "). El inventario ya se descontó."
                    : "Ventas del cuaderno registradas: " + ids.size() + " ventas, una por forma de pago ("
                      + String.join(", ", porPago.keySet()) + "). El inventario ya se descontó.");
            return ids.size() == 1 ? "redirect:/ventas/" + ids.get(0) : "redirect:/ventas";
        } catch (IllegalArgumentException | RecursoNoEncontradoException e) {
            // Se vuelve a mostrar la revisión con lo que la persona ya había escrito.
            LecturaFotoDTO lectura = new LecturaFotoDTO();
            if (form.getItems() != null) {
                for (ItemVentaRapidaDTO item : form.getItems()) {
                    if (item == null) continue;
                    RenglonLeidoDTO r = new RenglonLeidoDTO();
                    r.setProductoId(item.getProductoId());
                    r.setCantidad(item.getCantidad());
                    r.setPrecioUnitario(item.getPrecioUnitario());
                    r.setMetodoPago(item.getMetodoPago());
                    lectura.getRenglones().add(r);
                }
            }
            model.addAttribute("error", e.getMessage());
            prepararRevision(model, lectura, fotoDataUrl, form.getFecha().toString(), Venta.PAGO_EFECTIVO);
            return "pages/ventas-cuaderno";
        }
    }

    private void prepararRevision(Model model, LecturaFotoDTO lectura, String fotoDataUrl, String fecha, String metodoPago) {
        model.addAttribute("pageTitle", "Revisar ventas del cuaderno");
        model.addAttribute("revisando", true);
        model.addAttribute("lectura", lectura);
        model.addAttribute("lecturaJson", LecturaFotoSoporte.json(lectura.getRenglones()));
        model.addAttribute("catalogoJson", LecturaFotoSoporte.catalogoJson(
                productoRepository.findByActivoTrue(PageRequest.of(0, 1500)).getContent()));
        model.addAttribute("fotoDataUrl", fotoDataUrl);
        model.addAttribute("fecha", fecha);
        model.addAttribute("metodoPago", metodoPago);
        model.addAttribute("metodosPago", new String[]{Venta.PAGO_EFECTIVO, Venta.PAGO_TRANSFERENCIA, Venta.PAGO_TARJETA, Venta.PAGO_CONTRAENTREGA});
    }

    private static LocalDate hoy() {
        return LocalDate.now(ZoneId.of("America/Bogota"));
    }
}
