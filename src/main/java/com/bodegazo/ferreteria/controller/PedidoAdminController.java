package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.entity.Venta;
import com.bodegazo.ferreteria.pedidos.PedidoService;
import com.bodegazo.ferreteria.repository.ConfiguracionRepository;
import com.bodegazo.ferreteria.repository.PagoWompiRepository;
import com.bodegazo.ferreteria.repository.VehiculoRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/** "Gestión de pedidos" del panel administrativo (Administrador y Jefe de Bodega). */
@Controller
@RequestMapping("/administracion/pedidos")
public class PedidoAdminController {

    private final PedidoService pedidoService;
    private final VehiculoRepository vehiculoRepository;
    private final PagoWompiRepository pagoWompiRepository;
    private final ConfiguracionRepository configuracionRepository;

    public PedidoAdminController(PedidoService pedidoService, VehiculoRepository vehiculoRepository,
                                 PagoWompiRepository pagoWompiRepository, ConfiguracionRepository configuracionRepository) {
        this.pedidoService = pedidoService;
        this.vehiculoRepository = vehiculoRepository;
        this.pagoWompiRepository = pagoWompiRepository;
        this.configuracionRepository = configuracionRepository;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(required = false) String cliente,
                         @RequestParam(required = false) String estadoPago,
                         @RequestParam(required = false) String estado,
                         Model model) {
        model.addAttribute("pageTitle", "Gestión de pedidos");
        model.addAttribute("pedidos", pedidoService.buscar(desde, hasta, cliente, estadoPago, estado));
        model.addAttribute("contadores", pedidoService.contadores());
        model.addAttribute("estados", Pedido.ESTADOS);
        model.addAttribute("nombresEstado", Pedido.NOMBRE_ESTADO);
        model.addAttribute("estadosPago", Pedido.ESTADOS_PAGO);
        model.addAttribute("nombresEstadoPago", Pedido.NOMBRE_ESTADO_PAGO);
        model.addAttribute("fDesde", desde);
        model.addAttribute("fHasta", hasta);
        model.addAttribute("fCliente", cliente);
        model.addAttribute("fEstadoPago", estadoPago);
        model.addAttribute("fEstado", estado);
        return "pages/admin/pedidos-lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Pedido p = pedidoService.detalle(id);
        model.addAttribute("pageTitle", "Pedido " + p.getNumero());
        model.addAttribute("pedido", p);
        model.addAttribute("siguientes", pedidoService.siguientesEstados(p));
        model.addAttribute("nombresEstado", Pedido.NOMBRE_ESTADO);
        model.addAttribute("vehiculos", vehiculoRepository.findByActivoTrueOrderByCapacidadKgAsc());
        model.addAttribute("cotizacionesDomicilio", pedidoService.cotizacionesDomicilio(id));
        model.addAttribute("pagos", pagoWompiRepository.findByPedidoIdOrderByFechaCreacionDesc(id));
        model.addAttribute("mediosPago", List.of(Venta.PAGO_EFECTIVO, Venta.PAGO_TRANSFERENCIA, Venta.PAGO_NEQUI,
                Venta.PAGO_DAVIPLATA, Venta.PAGO_TARJETA));
        pedidoService.entregaActual(id).ifPresent(e -> model.addAttribute("entrega", e));
        model.addAttribute("whatsappCliente", whatsapp(p));
        return "pages/admin/pedido-detalle";
    }

    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam String nuevo, @RequestParam(required = false) String nota,
                         @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> pedidoService.cambiarEstadoManual(id, nuevo, u.getId(), nota),
                "Estado actualizado a \"" + Pedido.NOMBRE_ESTADO.getOrDefault(nuevo, nuevo) + "\".");
    }

    @PostMapping("/{id}/registrar-pago")
    public String registrarPago(@PathVariable Long id, @RequestParam String medio,
                                @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> pedidoService.registrarPagoPresencial(id, u.getId(), medio),
                "Pago registrado. Se generó la venta y se descontó el inventario.");
    }

    @PostMapping("/{id}/contra-entrega")
    public String contraEntrega(@PathVariable Long id, @RequestParam(required = false) String nota,
                                @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> pedidoService.autorizarContraEntrega(id, u.getId(), nota),
                "Autorizaste pago contra entrega. El pedido quedó confirmado y el inventario apartado.");
    }

    @PostMapping("/{id}/cotizar-domicilio")
    public String cotizarDomicilio(@PathVariable Long id, @RequestParam BigDecimal valor,
                                   @RequestParam(required = false) Long vehiculoId,
                                   @RequestParam(required = false) String nota,
                                   @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> pedidoService.cotizarDomicilioManual(id, u.getId(), valor, vehiculoId, nota),
                "Valor del domicilio enviado al cliente. Podrá pagar cuando lo acepte.");
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @RequestParam(required = false) String motivo,
                           @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> pedidoService.cancelar(id, u.getId(), true, motivo), "Pedido cancelado.");
    }

    private String ejecutar(Long id, RedirectAttributes ra, Runnable accion, String ok) {
        try {
            accion.run();
            ra.addFlashAttribute("mensaje", ok);
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administracion/pedidos/" + id;
    }

    /** Enlace para escribirle al cliente por WhatsApp con el estado de su pedido. */
    private String whatsapp(Pedido p) {
        String cel = p.getDireccion() != null ? p.getDireccion().getCelular() : p.getCliente().getTelefono();
        if (cel == null) return null;
        String numero = cel.replaceAll("\\D", "");
        if (numero.length() == 10) numero = "57" + numero;
        String empresa = configuracionRepository.findByClave("EMPRESA_NOMBRE").map(c -> c.getValor()).orElse("la bodega");
        String texto = "Hola " + (p.getDireccion() != null ? p.getDireccion().getNombreContacto() : p.getCliente().getNombre())
                + ", te escribimos de " + empresa + " sobre tu pedido " + p.getNumero() + ". Estado: " + p.getEstadoTexto() + ".";
        return "https://wa.me/" + numero + "?text=" + URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
