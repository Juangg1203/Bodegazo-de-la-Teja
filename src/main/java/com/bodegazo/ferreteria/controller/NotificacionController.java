package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.pedidos.NotificacionService;
import com.bodegazo.ferreteria.pedidos.Roles;
import com.bodegazo.ferreteria.security.CustomUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/** Avisos de la campanita: los del cliente o los de la bodega. */
@Controller
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    @GetMapping("/notificaciones")
    public String ver(@AuthenticationPrincipal CustomUserPrincipal u, Model model) {
        boolean personal = Roles.esGestor(u);
        model.addAttribute("pageTitle", "Avisos");
        model.addAttribute("notificaciones", personal ? service.delPersonal() : service.delUsuario(u.getId()));
        model.addAttribute("esPersonal", personal);
        return "pages/notificaciones";
    }

    @PostMapping("/notificaciones/leidas")
    public String marcarLeidas(@AuthenticationPrincipal CustomUserPrincipal u) {
        service.marcarLeidas(u.getId(), Roles.esGestor(u));
        return "redirect:/notificaciones";
    }
}
