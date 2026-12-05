package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.entity.Ruta;
import com.bodegazo.ferreteria.pedidos.PedidoService;
import com.bodegazo.ferreteria.pedidos.RutaService;
import com.bodegazo.ferreteria.repository.ConductorRepository;
import com.bodegazo.ferreteria.repository.VehiculoRepository;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/** "Rutas de entrega" del panel administrativo. */
@Controller
@RequestMapping("/administracion/rutas")
public class RutaAdminController {

    private final RutaService rutaService;
    private final PedidoService pedidoService;
    private final ConductorRepository conductorRepository;
    private final VehiculoRepository vehiculoRepository;

    public RutaAdminController(RutaService rutaService, PedidoService pedidoService,
                               ConductorRepository conductorRepository, VehiculoRepository vehiculoRepository) {
        this.rutaService = rutaService;
        this.pedidoService = pedidoService;
        this.conductorRepository = conductorRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pageTitle", "Rutas de entrega");
        model.addAttribute("pendientes", pedidoService.pendientesDeDespacho());
        model.addAttribute("rutas", rutaService.recientes());
        model.addAttribute("conductores", conductorRepository.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("vehiculos", vehiculoRepository.findByActivoTrueOrderByCapacidadKgAsc());
        model.addAttribute("hoy", LocalDate.now(PedidoService.ZONA));
        return "pages/admin/rutas";
    }

    @PostMapping
    public String crear(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        @RequestParam(required = false) Long conductorId, @RequestParam(required = false) Long vehiculoId,
                        @RequestParam(name = "pedidoIds", required = false) List<Long> pedidoIds,
                        @RequestParam(required = false) String notas,
                        @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        if (conductorId == null || vehiculoId == null) {
            ra.addFlashAttribute("error", "Elige el conductor y el vehículo.");
            return "redirect:/administracion/rutas";
        }
        try {
            Ruta[] creada = new Ruta[1];
            List<String> avisos = rutaService.crear(fecha, conductorId, vehiculoId, pedidoIds, notas, u.getId(), creada);
            ra.addFlashAttribute("mensaje", "Ruta " + creada[0].getNumero() + " creada."
                    + (avisos.isEmpty() ? "" : " " + String.join(" ", avisos)));
            return "redirect:/administracion/rutas/" + creada[0].getId();
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/administracion/rutas";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Ruta r = rutaService.detalle(id);
        model.addAttribute("pageTitle", "Ruta " + r.getNumero());
        model.addAttribute("ruta", r);
        return "pages/admin/ruta-detalle";
    }

    @PostMapping("/{id}/mover/{entregaId}")
    public String mover(@PathVariable Long id, @PathVariable Long entregaId, @RequestParam boolean arriba) {
        rutaService.mover(id, entregaId, arriba);
        return "redirect:/administracion/rutas/" + id;
    }

    @PostMapping("/{id}/quitar/{entregaId}")
    public String quitar(@PathVariable Long id, @PathVariable Long entregaId,
                         @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> rutaService.quitar(id, entregaId, u.getId()), "Pedido retirado de la ruta.");
    }

    @PostMapping("/{id}/iniciar")
    public String iniciar(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> rutaService.iniciar(id, u.getId()),
                "La ruta salió de la bodega. Los clientes ya ven su pedido \"En camino\".");
    }

    @PostMapping("/{id}/entrega/{entregaId}")
    public String marcar(@PathVariable Long id, @PathVariable Long entregaId, @RequestParam boolean entregada,
                         @RequestParam(required = false) String nota,
                         @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> rutaService.marcar(id, entregaId, entregada, nota, u.getId()),
                entregada ? "Entrega registrada." : "Se registró que no se pudo entregar; el pedido vuelve a pendientes.");
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal u, RedirectAttributes ra) {
        return ejecutar(id, ra, () -> rutaService.cancelar(id, u.getId()), "Ruta cancelada.");
    }

    private String ejecutar(Long id, RedirectAttributes ra, Runnable accion, String ok) {
        try {
            accion.run();
            ra.addFlashAttribute("mensaje", ok);
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administracion/rutas/" + id;
    }
}
