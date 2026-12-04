package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.FacturaFormDTO;
import com.bodegazo.ferreteria.dto.ItemFacturaDTO;
import com.bodegazo.ferreteria.dto.LecturaFotoDTO;
import com.bodegazo.ferreteria.dto.RenglonLeidoDTO;
import com.bodegazo.ferreteria.entity.Entrada;
import com.bodegazo.ferreteria.entity.Proveedor;
import com.bodegazo.ferreteria.exception.RecursoNoEncontradoException;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.repository.ProveedorRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import com.bodegazo.ferreteria.service.InventarioService;
import com.bodegazo.ferreteria.service.LecturaFotoService;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Facturas de ingreso de mercancía — apartado propio dentro de
 * inventario (Jefe de Bodega / Administrador). Se puede subir la foto de
 * la factura del proveedor para que se lea sola, revisar y confirmar:
 * cada línea suma stock y queda como entrada con el número de factura.
 */
@Controller
public class FacturaIngresoController {

    private final LecturaFotoService lecturaFotoService;
    private final InventarioService inventarioService;
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;

    public FacturaIngresoController(LecturaFotoService lecturaFotoService, InventarioService inventarioService,
                                    ProductoRepository productoRepository, ProveedorRepository proveedorRepository) {
        this.lecturaFotoService = lecturaFotoService;
        this.inventarioService = inventarioService;
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
    }

    @GetMapping("/inventario/facturas")
    public String listar(Model model) {
        model.addAttribute("pageTitle", "Facturas de ingreso");
        model.addAttribute("facturas", inventarioService.listarFacturas());
        model.addAttribute("lecturaDisponible", lecturaFotoService.disponible());
        return "pages/facturas-lista";
    }

    @GetMapping("/inventario/facturas/ver")
    public String detalle(@RequestParam String numero, Model model) {
        List<Entrada> lineas = inventarioService.detalleFactura(numero);
        if (lineas.isEmpty()) {
            throw new RecursoNoEncontradoException("No existe la factura " + numero);
        }
        BigDecimal total = lineas.stream()
                .map(e -> e.getCantidad().multiply(e.getCostoUnitario()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Entrada primera = lineas.get(0);
        model.addAttribute("pageTitle", "Factura " + numero);
        model.addAttribute("numero", numero);
        model.addAttribute("proveedor", primera.getProveedor() != null ? primera.getProveedor().getNombreEmpresa() : "—");
        model.addAttribute("fecha", primera.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        model.addAttribute("lineas", lineas);
        model.addAttribute("total", total);
        return "pages/factura-detalle";
    }

    @GetMapping("/inventario/facturas/nueva")
    public String nueva(Model model) {
        prepararRevision(model, LecturaFotoSoporte.vacia(), null, new FacturaFormDTO());
        return "pages/factura-form";
    }

    @PostMapping("/inventario/facturas/leer")
    public String leer(@RequestParam("foto") MultipartFile foto, Model model, RedirectAttributes redirectAttributes) throws IOException {
        if (!LecturaFotoSoporte.esImagen(foto)) {
            redirectAttributes.addFlashAttribute("error", "Sube una foto (JPG o PNG) de la factura.");
            return "redirect:/inventario/facturas";
        }
        LecturaFotoDTO lectura = lecturaFotoService.leerFactura(foto.getBytes(), foto.getContentType());

        FacturaFormDTO form = new FacturaFormDTO();
        form.setNumeroFactura(lectura.getNumeroFactura());
        if (lectura.getFecha() != null) {
            try { form.setFecha(LocalDate.parse(lectura.getFecha())); } catch (Exception ignorada) { /* fecha ilegible */ }
        }
        if (lectura.getProveedor() != null) {
            Proveedor existente = buscarProveedor(lectura.getProveedor());
            if (existente != null) form.setProveedorId(existente.getId());
            else form.setProveedorNuevo(lectura.getProveedor());
        }
        prepararRevision(model, lectura, LecturaFotoSoporte.comoDataUrl(foto), form);
        return "pages/factura-form";
    }

    @PostMapping("/inventario/facturas")
    public String guardar(@ModelAttribute FacturaFormDTO form,
                          @RequestParam(required = false) String fotoDataUrl,
                          @AuthenticationPrincipal CustomUserPrincipal usuario,
                          Model model, RedirectAttributes redirectAttributes) {
        try {
            inventarioService.registrarFactura(form, usuario.getId());
            redirectAttributes.addFlashAttribute("mensaje",
                    "Factura " + form.getNumeroFactura().trim() + " registrada. El stock ya quedó sumado.");
            return "redirect:/inventario/facturas";
        } catch (IllegalArgumentException | RecursoNoEncontradoException e) {
            LecturaFotoDTO lectura = new LecturaFotoDTO();
            if (form.getItems() != null) {
                for (ItemFacturaDTO item : form.getItems()) {
                    if (item == null) continue;
                    RenglonLeidoDTO r = new RenglonLeidoDTO();
                    r.setProductoId(item.getProductoId());
                    r.setCantidad(item.getCantidad());
                    r.setPrecioUnitario(item.getCostoUnitario());
                    lectura.getRenglones().add(r);
                }
            }
            model.addAttribute("error", e.getMessage());
            prepararRevision(model, lectura, fotoDataUrl, form);
            return "pages/factura-form";
        }
    }

    private void prepararRevision(Model model, LecturaFotoDTO lectura, String fotoDataUrl, FacturaFormDTO form) {
        if (form.getFecha() == null) form.setFecha(LocalDate.now(ZoneId.of("America/Bogota")));
        model.addAttribute("pageTitle", "Registrar factura de ingreso");
        model.addAttribute("form", form);
        model.addAttribute("lectura", lectura);
        model.addAttribute("lecturaJson", LecturaFotoSoporte.json(lectura.getRenglones()));
        model.addAttribute("catalogoJson", LecturaFotoSoporte.catalogoJson(
                productoRepository.findByActivoTrue(PageRequest.of(0, 1500)).getContent()));
        model.addAttribute("proveedores", proveedorRepository.findByActivoTrue());
        model.addAttribute("fotoDataUrl", fotoDataUrl);
        model.addAttribute("lecturaDisponible", lecturaFotoService.disponible());
    }

    private Proveedor buscarProveedor(String nombreLeido) {
        String buscado = nombreLeido.toLowerCase().replaceAll("[^a-z0-9áéíóúñ ]", "").trim();
        for (Proveedor p : proveedorRepository.findByActivoTrue()) {
            String nombre = p.getNombreEmpresa().toLowerCase().replaceAll("[^a-z0-9áéíóúñ ]", "").trim();
            if (!nombre.isEmpty() && (nombre.contains(buscado) || buscado.contains(nombre))) {
                return p;
            }
        }
        return null;
    }
}
