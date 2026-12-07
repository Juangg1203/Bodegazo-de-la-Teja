package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.config.WompiProperties;
import com.bodegazo.ferreteria.domicilio.ConfigDomicilio;
import com.bodegazo.ferreteria.domicilio.ResultadoDomicilio;
import com.bodegazo.ferreteria.dto.ItemCarritoDTO;
import com.bodegazo.ferreteria.entity.Cliente;
import com.bodegazo.ferreteria.entity.DetalleCotizacion;
import com.bodegazo.ferreteria.entity.DireccionEntrega;
import com.bodegazo.ferreteria.entity.PagoWompi;
import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.entity.Producto;
import com.bodegazo.ferreteria.pedidos.DatosEntregaForm;
import com.bodegazo.ferreteria.pedidos.DatosPago;
import com.bodegazo.ferreteria.pedidos.RemisionService;
import com.bodegazo.ferreteria.pedidos.PedidoService;
import com.bodegazo.ferreteria.pedidos.Roles;
import com.bodegazo.ferreteria.repository.ClienteRepository;
import com.bodegazo.ferreteria.repository.DireccionEntregaRepository;
import com.bodegazo.ferreteria.repository.PagoWompiRepository;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import com.bodegazo.ferreteria.service.PagoWompiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

/**
 * Tienda en línea, lado del cliente: finalizar la compra (dirección,
 * domicilio, método de pago), "Mis pedidos" con su seguimiento y las
 * acciones del cliente sobre su pedido.
 */
@Controller
public class PedidoController {

    private static final String CARRITO = "carritoCotizacion";
    private static final String DATOS = "checkoutDatos";

    private final PedidoService pedidoService;
    private final PagoWompiService pagoWompiService;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final DireccionEntregaRepository direccionRepository;
    private final PagoWompiRepository pagoWompiRepository;
    private final WompiProperties wompi;
    private final ConfigDomicilio configDomicilio;
    private final DatosPago datosPago;
    private final RemisionService remisionService;

    public PedidoController(PedidoService pedidoService, PagoWompiService pagoWompiService,
                            ClienteRepository clienteRepository, ProductoRepository productoRepository,
                            DireccionEntregaRepository direccionRepository, PagoWompiRepository pagoWompiRepository,
                            WompiProperties wompi, ConfigDomicilio configDomicilio,
                            DatosPago datosPago, RemisionService remisionService) {
        this.datosPago = datosPago;
        this.remisionService = remisionService;
        this.pedidoService = pedidoService;
        this.pagoWompiService = pagoWompiService;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.direccionRepository = direccionRepository;
        this.pagoWompiRepository = pagoWompiRepository;
        this.wompi = wompi;
        this.configDomicilio = configDomicilio;
    }

    // ------------------------------------------------------------------
    // Paso 1: datos de entrega
    // ------------------------------------------------------------------

    @GetMapping("/pedidos/finalizar")
    public String finalizar(@AuthenticationPrincipal CustomUserPrincipal usuario, HttpSession session, Model model,
                            RedirectAttributes ra) {
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if (cliente == null || Roles.esPersonal(usuario)) {
            ra.addFlashAttribute("error", Roles.esPersonal(usuario)
                    ? "La compra en línea es para clientes. Desde aquí puedes crear una cotización."
                    : "Tu cuenta aún no tiene un registro de cliente asociado.");
            return "redirect:/cotizaciones/carrito";
        }
        List<ItemCarritoDTO> carrito = carritoActualizado(session);
        if (carrito.isEmpty()) {
            ra.addFlashAttribute("error", "Tu carrito está vacío.");
            return "redirect:/cotizaciones/carrito";
        }
        DatosEntregaForm datos = session.getAttribute(DATOS) instanceof DatosEntregaForm d ? d : prellenar(cliente);
        model.addAttribute("datos", datos);
        prepararPaso1(carrito, model);
        return "pages/pedido-finalizar";
    }

    // ------------------------------------------------------------------
    // Paso 2: resumen, domicilio y método de pago
    // ------------------------------------------------------------------

    @PostMapping("/pedidos/revisar")
    public String revisar(@Valid @ModelAttribute("datos") DatosEntregaForm datos, BindingResult br,
                          @AuthenticationPrincipal CustomUserPrincipal usuario, HttpSession session, Model model,
                          RedirectAttributes ra) {
        if (clienteRepository.findByUsuarioId(usuario.getId()).isEmpty() || Roles.esPersonal(usuario)) {
            return "redirect:/cotizaciones/carrito";
        }
        List<ItemCarritoDTO> carrito = carritoActualizado(session);
        if (carrito.isEmpty()) {
            ra.addFlashAttribute("error", "Tu carrito está vacío.");
            return "redirect:/cotizaciones/carrito";
        }
        if (datos.isDomicilio()) {
            if (vacio(datos.getDepartamento())) br.rejectValue("departamento", "req", "Escribe el departamento.");
            if (vacio(datos.getCiudad())) br.rejectValue("ciudad", "req", "Escribe la ciudad o municipio.");
            if (vacio(datos.getBarrio())) br.rejectValue("barrio", "req", "Escribe el barrio.");
            if (vacio(datos.getDireccion())) br.rejectValue("direccion", "req", "Escribe la dirección exacta.");
        } else {
            datos.setLatitud(null);
            datos.setLongitud(null);
        }
        if (br.hasErrors()) {
            prepararPaso1(carrito, model);
            return "pages/pedido-finalizar";
        }
        session.setAttribute(DATOS, datos);

        ResultadoDomicilio domi = pedidoService.cotizarDomicilio(carrito, datos);
        BigDecimal subtotal = carrito.stream().map(ItemCarritoDTO::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<PedidoService.RenglonEnLinea> enLinea = pedidoService.renglonesEnLinea(
                carrito.stream().map(ItemCarritoDTO::getNombre).toList(),
                carrito.stream().map(ItemCarritoDTO::getPrecioUnitario).toList(),
                carrito.stream().map(ItemCarritoDTO::getCantidad).toList(),
                domi.getCosto());

        model.addAttribute("pageTitle", "Resumen de tu compra");
        model.addAttribute("carrito", carrito);
        model.addAttribute("imagenes", imagenes(carrito));
        model.addAttribute("datos", datos);
        model.addAttribute("domicilio", domi);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("total", subtotal.add(domi.getCosto()));
        model.addAttribute("renglonesEnLinea", enLinea);
        model.addAttribute("totalEnLinea", PedidoService.sumar(enLinea));
        model.addAttribute("pagoEnLineaDisponible", wompi.isConfigurado());
        model.addAttribute("cuentasPago", datosPago.cuentas());
        model.addAttribute("faltantes", pedidoService.faltantes(carrito));
        return "pages/pedido-resumen";
    }

    @PostMapping("/pedidos/crear")
    public String crear(@RequestParam String metodo, @AuthenticationPrincipal CustomUserPrincipal usuario,
                        HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if (cliente == null || Roles.esPersonal(usuario) || !(session.getAttribute(DATOS) instanceof DatosEntregaForm datos)) {
            return "redirect:/pedidos/finalizar";
        }
        List<ItemCarritoDTO> carrito = carritoActualizado(session);
        if (carrito.isEmpty()) {
            ra.addFlashAttribute("error", "Tu carrito está vacío.");
            return "redirect:/cotizaciones/carrito";
        }
        Pedido p;
        try {
            p = pedidoService.crear(usuario.getId(), cliente.getId(), carrito, datos,
                    "COTIZAR".equals(metodo) ? null : metodo);
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cotizaciones/carrito";
        }
        session.removeAttribute(CARRITO);
        session.removeAttribute(DATOS);

        if (Pedido.METODO_WOMPI.equals(p.getMetodoPago()) && p.isDomicilioResuelto() && wompi.isConfigurado()) {
            return "forward:/pedidos/" + p.getId() + "/pagar-wompi";
        }
        ra.addFlashAttribute("mensaje", Pedido.DOMI_PENDIENTE.equals(p.getEstadoDomicilio())
                ? "Enviamos tu solicitud. La bodega revisará la dirección y los materiales para confirmar el costo del domicilio."
                : Pedido.METODO_BODEGA.equals(p.getMetodoPago())
                    ? "¡Listo! Tu pedido " + p.getNumero() + " quedó registrado. Último paso: envía la remisión a la bodega por WhatsApp."
                    : "¡Listo! Tu pedido " + p.getNumero() + " quedó registrado.");
        return "redirect:/pedidos/" + p.getId();
    }

    // ------------------------------------------------------------------
    // Mis pedidos
    // ------------------------------------------------------------------

    @GetMapping("/pedidos")
    public String misPedidos(@AuthenticationPrincipal CustomUserPrincipal usuario, Model model) {
        if (Roles.esPersonal(usuario)) {
            return "redirect:/administracion/pedidos";
        }
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
        model.addAttribute("pageTitle", "Mis pedidos");
        model.addAttribute("pedidos", cliente == null ? List.of() : pedidoService.delCliente(cliente.getId()));
        return "pages/mis-pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario, Model model,
                          HttpServletRequest request) {
        if (Roles.esPersonal(usuario)) {
            return "redirect:/administracion/pedidos/" + id;
        }
        verificar(id, usuario);
        Pedido p = pedidoService.detalle(id);
        model.addAttribute("pageTitle", "Pedido " + p.getNumero());
        model.addAttribute("pedido", p);
        model.addAttribute("pagoEnLineaDisponible", wompi.isConfigurado());
        List<PedidoService.RenglonEnLinea> enLinea = pedidoService.renglonesEnLinea(p);
        model.addAttribute("totalEnLinea", PedidoService.sumar(enLinea));
        model.addAttribute("cotizacionesDomicilio", pedidoService.cotizacionesDomicilio(id));
        model.addAttribute("pasos", pasosLineaTiempo(p));
        pedidoService.entregaActual(id).ifPresent(e -> model.addAttribute("entrega", e));
        model.addAttribute("pagos", pagoWompiRepository.findByPedidoIdOrderByFechaCreacionDesc(id));
        String urlRemision = urlBase(request) + "/remision/" + id + "/" + datosPago.firmaRemision(id);
        model.addAttribute("cuentasPago", datosPago.cuentas());
        model.addAttribute("whatsappRemision", datosPago.enlaceRemision(p, urlRemision));
        model.addAttribute("textoRemision", datosPago.textoRemision(p, null));
        model.addAttribute("whatsappNumero", datosPago.numeroVisible());
        return "pages/pedido-detalle";
    }

    /** Enlace de la remisión que viaja por WhatsApp: público, pero solo con la firma correcta. */
    @GetMapping("/remision/{id}/{firma}")
    public ResponseEntity<byte[]> remisionCompartida(@PathVariable Long id, @PathVariable String firma) {
        if (!datosPago.firmaValida(id, firma)) {
            return ResponseEntity.notFound().build();
        }
        Pedido p = pedidoService.detalle(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=remision-" + p.getNumero() + ".pdf")
                .body(remisionService.pdf(id));
    }

    /** Remisión del pedido en PDF: la descarga el cliente dueño del pedido o el personal de la bodega. */
    @GetMapping("/pedidos/{id}/remision.pdf")
    public ResponseEntity<byte[]> remision(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario) {
        if (!Roles.esPersonal(usuario)) {
            verificar(id, usuario);
        }
        Pedido p = pedidoService.detalle(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=remision-" + p.getNumero() + ".pdf")
                .body(remisionService.pdf(id));
    }

    @PostMapping("/pedidos/{id}/aceptar-domicilio")
    public String aceptarDomicilio(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                                   RedirectAttributes ra) {
        verificar(id, usuario);
        return ejecutar(id, ra, () -> pedidoService.aceptarDomicilio(id, usuario.getId()),
                "Aceptaste el valor del domicilio. Ahora elige cómo pagar.");
    }

    @PostMapping("/pedidos/{id}/recoger")
    public String recoger(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                          RedirectAttributes ra) {
        verificar(id, usuario);
        return ejecutar(id, ra, () -> pedidoService.cambiarARecoger(id, usuario.getId()),
                "Listo: recogerás tu pedido en la bodega, sin costo de domicilio.");
    }

    @PostMapping("/pedidos/{id}/pagar-bodega")
    public String pagarEnBodega(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                                RedirectAttributes ra) {
        verificar(id, usuario);
        return ejecutar(id, ra, () -> pedidoService.elegirPagoEnBodega(id, usuario.getId()),
                "Perfecto: compras por WhatsApp. Envía la remisión a la bodega y paga por Nequi, consignación o en la bodega.");
    }

    @PostMapping("/pedidos/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @RequestParam(required = false) String motivo,
                           @AuthenticationPrincipal CustomUserPrincipal usuario, RedirectAttributes ra) {
        verificar(id, usuario);
        return ejecutar(id, ra, () -> pedidoService.cancelar(id, usuario.getId(), false, motivo), "Cancelaste el pedido.");
    }

    @PostMapping("/pedidos/{id}/pagar-wompi")
    public String pagarWompi(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                             HttpServletRequest request, Model model, RedirectAttributes ra) {
        verificar(id, usuario);
        if (!wompi.isConfigurado()) {
            ra.addFlashAttribute("error", "El pago en línea no está disponible en este momento. Puedes pagar en la bodega.");
            return "redirect:/pedidos/" + id;
        }
        PagoWompi pago;
        try {
            pago = pedidoService.iniciarPagoWompi(id, usuario.getId());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/" + id;
        }
        model.addAttribute("pageTitle", "Redirigiendo a Wompi");
        model.addAttribute("checkoutUrl", WompiProperties.CHECKOUT_URL);
        model.addAttribute("publicKey", wompi.getPublicKey());
        model.addAttribute("referencia", pago.getReferencia());
        model.addAttribute("montoCentavos", pago.getMontoCentavos());
        model.addAttribute("firma", pagoWompiService.firmaIntegridad(pago));
        model.addAttribute("redirectUrl", urlBase(request) + "/pedidos/pago/resultado");
        model.addAttribute("pedidoId", id);
        model.addAttribute("pedidoNumero", String.format("PED-%05d", id));
        return "pages/pago-wompi-redirigir";
    }

    /**
     * Wompi devuelve aquí al cliente. El estado se consulta a Wompi desde el
     * servidor; regresar a esta página nunca marca nada como pagado por sí solo.
     */
    @GetMapping("/pedidos/pago/resultado")
    public String resultadoPago(@RequestParam(name = "id", required = false) String transaccionId,
                                @AuthenticationPrincipal CustomUserPrincipal usuario, Model model) {
        Optional<PagoWompi> pago = pagoWompiService.consultarTransaccion(transaccionId);
        if (pago.isPresent() && pago.get().getPedidoId() != null && !Roles.esPersonal(usuario)) {
            verificar(pago.get().getPedidoId(), usuario);
        }
        model.addAttribute("pageTitle", "Resultado del pago");
        model.addAttribute("pago", pago.orElse(null));
        return "pages/pago-wompi-resultado";
    }

    // ------------------------------------------------------------------

    private void verificar(Long pedidoId, CustomUserPrincipal usuario) {
        if (!pedidoService.esDelUsuario(pedidoId, usuario.getId())) {
            throw new AccessDeniedException("Este pedido no es tuyo.");
        }
    }

    private String ejecutar(Long id, RedirectAttributes ra, Runnable accion, String ok) {
        try {
            accion.run();
            ra.addFlashAttribute("mensaje", ok);
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    private void prepararPaso1(List<ItemCarritoDTO> carrito, Model model) {
        model.addAttribute("pageTitle", "Finalizar compra");
        model.addAttribute("carrito", carrito);
        model.addAttribute("imagenes", imagenes(carrito));
        model.addAttribute("subtotal", carrito.stream().map(ItemCarritoDTO::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("faltantes", pedidoService.faltantes(carrito));
        model.addAttribute("bodegaLat", configDomicilio.texto(ConfigDomicilio.BODEGA_LAT));
        model.addAttribute("bodegaLng", configDomicilio.texto(ConfigDomicilio.BODEGA_LNG));
    }

    /** Carrito con precios vigentes del catálogo y sin productos borrados. */
    @SuppressWarnings("unchecked")
    private List<ItemCarritoDTO> carritoActualizado(HttpSession session) {
        if (!(session.getAttribute(CARRITO) instanceof List<?> lista)) return List.of();
        List<ItemCarritoDTO> carrito = (List<ItemCarritoDTO>) lista;
        carrito.removeIf(i -> productoRepository.findById(i.getProductoId()).isEmpty());
        for (ItemCarritoDTO i : carrito) {
            productoRepository.findById(i.getProductoId()).ifPresent(p -> i.setPrecioUnitario(p.getPrecioVenta()));
        }
        return carrito;
    }

    private Map<Long, String> imagenes(List<ItemCarritoDTO> carrito) {
        Map<Long, String> m = new HashMap<>();
        for (ItemCarritoDTO i : carrito) {
            productoRepository.findById(i.getProductoId()).map(Producto::getImagenPrincipal)
                    .ifPresent(img -> m.put(i.getProductoId(), img));
        }
        return m;
    }

    private DatosEntregaForm prellenar(Cliente c) {
        DatosEntregaForm d = new DatosEntregaForm();
        DireccionEntrega ultima = direccionRepository.findFirstByClienteIdOrderByFechaCreacionDesc(c.getId()).orElse(null);
        if (ultima != null) {
            d.setNombreCompleto(ultima.getNombreContacto());
            d.setCelular(ultima.getCelular());
            d.setCorreo(ultima.getCorreo());
            d.setDepartamento(ultima.getDepartamento() == null ? "Santander" : ultima.getDepartamento());
            d.setCiudad(ultima.getCiudad());
            d.setBarrio(ultima.getBarrio());
            d.setDireccion(ultima.getDireccion());
            d.setComplemento(ultima.getComplemento());
            d.setIndicaciones(ultima.getIndicaciones());
            d.setLatitud(ultima.getLatitud());
            d.setLongitud(ultima.getLongitud());
            return d;
        }
        d.setNombreCompleto((c.getNombre() + " " + c.getApellido()).trim());
        d.setCelular(c.getTelefono());
        d.setCorreo(c.getCorreo() != null ? c.getCorreo() : (c.getUsuario() != null ? c.getUsuario().getCorreo() : null));
        d.setCiudad(c.getCiudad());
        d.setDireccion(c.getDireccion());
        return d;
    }

    /** Pasos de la línea de tiempo que ve el cliente: [clave, texto, hecho(true/false), actual]. */
    static List<Map<String, Object>> pasosLineaTiempo(Pedido p) {
        List<String[]> pasos = new ArrayList<>();
        pasos.add(new String[]{Pedido.RECIBIDO, "Pedido recibido"});
        pasos.add(new String[]{Pedido.PAGO_VERIFICADO, p.isRecogeEnBodega() || !Pedido.PAGO_CONTRA_ENTREGA.equals(p.getEstadoPago())
                ? "Pago verificado" : "Contra entrega autorizada"});
        pasos.add(new String[]{Pedido.EN_PREPARACION, "En preparación"});
        if (p.isRecogeEnBodega()) {
            pasos.add(new String[]{Pedido.PREPARADO, "Listo para recoger"});
        } else {
            pasos.add(new String[]{Pedido.ASIGNADO_RUTA, "Asignado a ruta"});
            pasos.add(new String[]{Pedido.EN_CAMINO, "En camino"});
        }
        pasos.add(new String[]{Pedido.ENTREGADO, "Entregado"});

        int nivel = nivel(p.getEstado());
        List<Map<String, Object>> r = new ArrayList<>();
        int ultimoHecho = -1;
        for (int i = 0; i < pasos.size(); i++) {
            if (nivel >= nivel(pasos.get(i)[0])) ultimoHecho = i;
        }
        for (int i = 0; i < pasos.size(); i++) {
            Map<String, Object> m = new HashMap<>();
            m.put("clave", pasos.get(i)[0]);
            m.put("texto", pasos.get(i)[1]);
            m.put("hecho", i <= ultimoHecho);
            m.put("actual", i == ultimoHecho);
            r.add(m);
        }
        return r;
    }

    private static int nivel(String estado) {
        return switch (estado) {
            case Pedido.RECIBIDO, Pedido.PAGO_PENDIENTE -> 0;
            case Pedido.PAGO_VERIFICADO, Pedido.CONFIRMADO -> 1;
            case Pedido.EN_PREPARACION -> 2;
            case Pedido.PREPARADO -> 3;
            case Pedido.ASIGNADO_RUTA -> 4;
            case Pedido.EN_CAMINO -> 5;
            case Pedido.ENTREGADO -> 6;
            default -> -1;
        };
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    private static String urlBase(HttpServletRequest request) {
        String esquema = Optional.ofNullable(request.getHeader("X-Forwarded-Proto")).orElse(request.getScheme());
        int puerto = request.getServerPort();
        boolean puertoNormal = request.getHeader("X-Forwarded-Proto") != null || puerto == 80 || puerto == 443;
        return esquema + "://" + request.getServerName() + (puertoNormal ? "" : ":" + puerto) + request.getContextPath();
    }
}
