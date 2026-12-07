package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.CotizacionDetalleDTO;
import com.bodegazo.ferreteria.dto.CotizacionResumenDTO;
import com.bodegazo.ferreteria.dto.ItemCarritoDTO;
import com.bodegazo.ferreteria.dto.ItemDetalleDTO;
import java.math.BigDecimal;
import com.bodegazo.ferreteria.entity.Cliente;
import com.bodegazo.ferreteria.repository.ClienteRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import com.bodegazo.ferreteria.service.CotizacionService;
import com.bodegazo.ferreteria.config.WompiProperties;
import com.bodegazo.ferreteria.utils.PdfGeneratorUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

/**
 * Cotizaciones: cualquier usuario autenticado puede ver "las suyas";
 * el personal (Empleado/Jefe de Bodega/Administrador) ve todas y puede
 * aceptarlas (genera la venta y descuenta inventario) o rechazarlas.
 */
@Controller
public class CotizacionController {

    private static final int TAMANIO_PAGINA = 10;
    private static final String SESSION_KEY = "carritoCotizacion";

    private final CotizacionService cotizacionService;
    private final ClienteRepository clienteRepository;
    private final PdfGeneratorUtil pdfGeneratorUtil;
    private final WompiProperties wompiProperties;
    private final WhatsappCotizacion whatsappCotizacion;
    @org.springframework.beans.factory.annotation.Autowired
    private com.bodegazo.ferreteria.repository.PedidoRepository pedidoRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.bodegazo.ferreteria.repository.ProductoRepository productoRepository;

    public CotizacionController(CotizacionService cotizacionService, ClienteRepository clienteRepository,
                                 PdfGeneratorUtil pdfGeneratorUtil, WompiProperties wompiProperties,
                                 WhatsappCotizacion whatsappCotizacion) {
        this.whatsappCotizacion = whatsappCotizacion;
        this.cotizacionService = cotizacionService;
        this.clienteRepository = clienteRepository;
        this.pdfGeneratorUtil = pdfGeneratorUtil;
        this.wompiProperties = wompiProperties;
    }

    private boolean esPersonal(CustomUserPrincipal usuario) {
        return usuario.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO")
                        || a.getAuthority().equals("ROLE_JEFE_BODEGA")
                        || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    @GetMapping("/cotizaciones")
    public String listar(@AuthenticationPrincipal CustomUserPrincipal usuario,
                          @RequestParam(defaultValue = "0") int pagina,
                          Model model) {

        Sort orden = Sort.by(Sort.Direction.DESC, "fechaEmision");
        Page<CotizacionResumenDTO> resultado;

        if (esPersonal(usuario)) {
            resultado = cotizacionService.listarTodas(PageRequest.of(pagina, TAMANIO_PAGINA, orden));
        } else {
            Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
            resultado = (cliente != null)
                    ? cotizacionService.listarPorCliente(cliente.getId(), PageRequest.of(pagina, TAMANIO_PAGINA))
                    : Page.empty();
        }

        model.addAttribute("pageTitle", "Cotizaciones");
        model.addAttribute("cotizaciones", resultado);
        model.addAttribute("esPersonal", esPersonal(usuario));
        return "pages/cotizaciones-lista";
    }

    /** El personal ve todas las cotizaciones; un cliente solo las suyas. */
    private void verificarAcceso(Long cotizacionId, CustomUserPrincipal usuario) {
        if (!esPersonal(usuario) && !cotizacionService.esDelUsuario(cotizacionId, usuario.getId())) {
            throw new AccessDeniedException("No puedes ver esta cotización.");
        }
    }

    @GetMapping("/cotizaciones/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario, Model model) {
        verificarAcceso(id, usuario);
        CotizacionDetalleDTO detalle = cotizacionService.obtenerDetalle(id);
        model.addAttribute("pageTitle", "Cotización #" + id);
        model.addAttribute("cotizacion", detalle);
        model.addAttribute("esPersonal", esPersonal(usuario));
        model.addAttribute("puedePagarEnLinea", wompiProperties.isConfigurado()
                && "PENDIENTE".equals(detalle.getEstado())
                && cotizacionService.esDelUsuario(id, usuario.getId()));
        // Pagar en línea: la comisión de Wompi va dentro del precio de cada producto.
        BigDecimal factor = wompiProperties.factorEnLinea(detalle.getTotal());
        BigDecimal totalEnLinea = BigDecimal.ZERO;
        for (ItemDetalleDTO item : detalle.getItems()) {
            item.setPrecioEnLinea(WompiProperties.precioEnLinea(item.getPrecioUnitario(), factor));
            totalEnLinea = totalEnLinea.add(item.getSubtotalEnLinea());
        }
        model.addAttribute("totalEnLinea", totalEnLinea);
        pedidoRepository.findByCotizacionId(id).ifPresent(p -> {
            model.addAttribute("pedidoAsociadoId", p.getId());
            model.addAttribute("pedidoAsociadoNumero", p.getNumero());
            model.addAttribute("puedePagarEnLinea", false);
        });
        return "pages/cotizacion-detalle";
    }

    @GetMapping("/cotizaciones/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario) {
        verificarAcceso(id, usuario);
        CotizacionDetalleDTO detalle = cotizacionService.obtenerDetalle(id);
        byte[] pdf = pdfGeneratorUtil.generarCotizacionPdf(detalle);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=cotizacion-" + id + ".pdf")
                .body(pdf);
    }

    /**
     * "Comprar esta cotización": pasa los productos del presupuesto al carrito
     * y lleva al cliente a finalizar la compra (por Internet o por WhatsApp).
     */
    @PostMapping("/cotizaciones/{id}/comprar")
    public String comprar(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                          HttpServletRequest request, RedirectAttributes redirectAttributes) {
        verificarAcceso(id, usuario);
        if (esPersonal(usuario) || !cotizacionService.esDelUsuario(id, usuario.getId())) {
            return "redirect:/cotizaciones/" + id;
        }
        List<ItemCarritoDTO> carrito = new java.util.ArrayList<>();
        for (ItemDetalleDTO item : cotizacionService.obtenerDetalle(id).getItems()) {
            productoRepository.findByCodigo(item.getCodigoProducto()).ifPresent(prod ->
                    carrito.add(new ItemCarritoDTO(prod.getId(), prod.getNombre(), prod.getCodigo(),
                            item.getPrecioUnitario(), item.getCantidad())));
        }
        if (carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Los productos de esta cotización ya no están disponibles.");
            return "redirect:/cotizaciones/" + id;
        }
        request.getSession().setAttribute(SESSION_KEY, carrito);
        return "redirect:/pedidos/finalizar";
    }

    @PostMapping("/cotizaciones/confirmar")
    @SuppressWarnings("unchecked")
    public String confirmar(@RequestParam(required = false) Long clienteId,
                             @RequestParam(defaultValue = "false") boolean pagarAhora,
                             @RequestParam(defaultValue = "false") boolean descargarPdf,
                             @AuthenticationPrincipal CustomUserPrincipal usuario,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {

        HttpSession session = request.getSession();
        Object carritoObj = session.getAttribute(SESSION_KEY);
        List<ItemCarritoDTO> carrito = (carritoObj instanceof List) ? (List<ItemCarritoDTO>) carritoObj : Collections.emptyList();

        if (carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Tu carrito de cotización está vacío.");
            return "redirect:/cotizaciones/carrito";
        }

        // Un cliente solo puede crear cotizaciones a su propio nombre,
        // sin importar el clienteId que venga en el formulario.
        if (!esPersonal(usuario)) {
            Cliente propio = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
            if (propio == null) {
                redirectAttributes.addFlashAttribute("error", "Tu cuenta aún no tiene un registro de cliente asociado.");
                return "redirect:/cotizaciones/carrito";
            }
            clienteId = propio.getId();
        } else if (clienteId == null) {
            redirectAttributes.addFlashAttribute("error", "Selecciona un cliente.");
            return "redirect:/cotizaciones/carrito";
        }

        Long id = cotizacionService.crear(clienteId, usuario.getId(), carrito);
        session.removeAttribute(SESSION_KEY);

        // "Pagar ahora": el cliente sale directo a Wompi con el total exacto del carrito.
        if (pagarAhora && !esPersonal(usuario) && wompiProperties.isConfigurado()) {
            return "forward:/cotizaciones/" + id + "/pagar-wompi";
        }
        // "Solo quiero una cotización": es un presupuesto que el cliente descarga;
        // no se le envía a la bodega (lo que se envía es la remisión de un pedido).
        if (descargarPdf) {
            redirectAttributes.addFlashAttribute("mensaje", "Tu cotización #" + id + " está lista. Se está descargando el PDF.");
            redirectAttributes.addFlashAttribute("descargarPdf", true);
            return "redirect:/cotizaciones/" + id;
        }
        redirectAttributes.addFlashAttribute("mensaje", "Cotización #" + id + " creada correctamente.");
        return "redirect:/cotizaciones/" + id;
    }

    @PostMapping("/cotizaciones/{id}/aceptar")
    @PreAuthorize("hasAnyRole('EMPLEADO','JEFE_BODEGA','ADMINISTRADOR')")
    public String aceptar(@PathVariable Long id, @RequestParam String metodoPago,
                           @AuthenticationPrincipal CustomUserPrincipal usuario,
                           RedirectAttributes redirectAttributes) {
        if (deUnPedido(id, redirectAttributes)) {
            return "redirect:/cotizaciones/" + id;
        }
        try {
            Long ventaId = cotizacionService.aceptar(id, usuario.getId(), metodoPago);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Cotización aceptada. Se generó la venta #" + ventaId + " y se descontó el inventario.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cotizaciones/" + id;
    }

    @PostMapping("/cotizaciones/{id}/rechazar")
    @PreAuthorize("hasAnyRole('EMPLEADO','JEFE_BODEGA','ADMINISTRADOR')")
    public String rechazar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (deUnPedido(id, redirectAttributes)) {
            return "redirect:/cotizaciones/" + id;
        }
        cotizacionService.rechazar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Cotización rechazada.");
        return "redirect:/cotizaciones/" + id;
    }

    /** Las cotizaciones de un pedido en línea se manejan desde "Gestión de pedidos" (pago, domicilio, estados). */
    private boolean deUnPedido(Long cotizacionId, RedirectAttributes ra) {
        var pedido = pedidoRepository.findByCotizacionId(cotizacionId);
        if (pedido.isPresent()) {
            ra.addFlashAttribute("error", "Esta cotización es del pedido " + pedido.get().getNumero()
                    + ". Gestiónalo desde Gestión de pedidos.");
            return true;
        }
        return false;
    }
}
