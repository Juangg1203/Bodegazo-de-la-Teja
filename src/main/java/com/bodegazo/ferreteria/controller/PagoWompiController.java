package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.config.WompiProperties;
import com.bodegazo.ferreteria.entity.PagoWompi;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import com.bodegazo.ferreteria.service.CotizacionService;
import com.bodegazo.ferreteria.service.PagoWompiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Pago en línea de cotizaciones con Wompi.
 *
 * 1. El cliente pulsa "Pagar con Wompi" en su cotización (POST /cotizaciones/{id}/pagar-wompi):
 *    se crea el intento de pago y se le envía al Web Checkout de Wompi.
 * 2. Wompi avisa el resultado a POST /pagos/wompi/eventos (público, firmado con checksum).
 * 3. El cliente regresa a /cotizaciones/pago-wompi/resultado?id=... y ve cómo quedó.
 */
@Controller
public class PagoWompiController {

    private final PagoWompiService pagoWompiService;
    private final CotizacionService cotizacionService;
    private final WompiProperties wompi;

    private final com.bodegazo.ferreteria.repository.PedidoRepository pedidoRepository;

    public PagoWompiController(PagoWompiService pagoWompiService, CotizacionService cotizacionService,
                               WompiProperties wompi, com.bodegazo.ferreteria.repository.PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.pagoWompiService = pagoWompiService;
        this.cotizacionService = cotizacionService;
        this.wompi = wompi;
    }

    @PostMapping("/cotizaciones/{id}/pagar-wompi")
    public String pagar(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal usuario,
                        HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) {
        if (!cotizacionService.esDelUsuario(id, usuario.getId())) {
            throw new AccessDeniedException("Solo el cliente de la cotización puede pagarla.");
        }
        // Si la cotización es de un pedido con domicilio, se paga desde el pedido (incluye el domicilio).
        var pedido = pedidoRepository.findByCotizacionId(id);
        if (pedido.isPresent()) {
            return "redirect:/pedidos/" + pedido.get().getId();
        }
        if (!wompi.isConfigurado()) {
            redirectAttributes.addFlashAttribute("error", "El pago en línea no está disponible en este momento.");
            return "redirect:/cotizaciones/" + id;
        }

        PagoWompi pago;
        try {
            pago = pagoWompiService.iniciarPago(id);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cotizaciones/" + id;
        }

        model.addAttribute("pageTitle", "Redirigiendo a Wompi");
        model.addAttribute("checkoutUrl", WompiProperties.CHECKOUT_URL);
        model.addAttribute("publicKey", wompi.getPublicKey());
        model.addAttribute("referencia", pago.getReferencia());
        model.addAttribute("montoCentavos", pago.getMontoCentavos());
        model.addAttribute("firma", pagoWompiService.firmaIntegridad(pago));
        model.addAttribute("redirectUrl", urlBase(request) + "/cotizaciones/pago-wompi/resultado");
        model.addAttribute("cotizacionId", id);
        return "pages/pago-wompi-redirigir";
    }

    @GetMapping("/cotizaciones/pago-wompi/resultado")
    public String resultado(@RequestParam(name = "id", required = false) String transaccionId,
                            @AuthenticationPrincipal CustomUserPrincipal usuario, Model model) {
        Optional<PagoWompi> pago = pagoWompiService.consultarTransaccion(transaccionId);
        boolean esPersonal = usuario.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO")
                        || a.getAuthority().equals("ROLE_JEFE_BODEGA")
                        || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (pago.isPresent() && !esPersonal
                && !cotizacionService.esDelUsuario(pago.get().getCotizacionId(), usuario.getId())) {
            throw new AccessDeniedException("Este pago no es tuyo.");
        }
        model.addAttribute("pageTitle", "Resultado del pago");
        model.addAttribute("pago", pago.orElse(null));
        return "pages/pago-wompi-resultado";
    }

    /** Wompi llama aquí (sin sesión ni CSRF); la autenticidad se verifica con el checksum. */
    @PostMapping("/pagos/wompi/eventos")
    @ResponseBody
    public ResponseEntity<Void> evento(@RequestBody String cuerpo,
                                       @RequestHeader(name = "X-Event-Checksum", required = false) String checksum) {
        if (!wompi.isConfigurado()) {
            return ResponseEntity.status(503).build();
        }
        return pagoWompiService.procesarEvento(cuerpo, checksum)
                ? ResponseEntity.ok().build()
                : ResponseEntity.badRequest().build();
    }

    /** https://dominio — Render termina el HTTPS antes de llegar a la app. */
    private static String urlBase(HttpServletRequest request) {
        String esquema = Optional.ofNullable(request.getHeader("X-Forwarded-Proto")).orElse(request.getScheme());
        int puerto = request.getServerPort();
        boolean puertoNormal = request.getHeader("X-Forwarded-Proto") != null || puerto == 80 || puerto == 443;
        return esquema + "://" + request.getServerName() + (puertoNormal ? "" : ":" + puerto) + request.getContextPath();
    }
}
