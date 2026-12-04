package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.dto.RegistroFormDTO;
import com.bodegazo.ferreteria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registro público de clientes. Crea la cuenta con rol CLIENTE y su ficha
 * de cliente; después lleva al login con un mensaje de confirmación.
 * La ruta /registro ya es pública en SecurityConfig (RECURSOS_PUBLICOS).
 */
@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    private boolean yaInicioSesion() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    @GetMapping("/registro")
    public String formulario(Model model) {
        if (yaInicioSesion()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("pageTitle", "Crear cuenta");
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistroFormDTO());
        }
        return "pages/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroFormDTO form,
                            BindingResult resultado,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (yaInicioSesion()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("pageTitle", "Crear cuenta");

        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmarPassword())) {
            resultado.rejectValue("confirmarPassword", "noCoincide", "Las contraseñas no coinciden.");
        }
        if (resultado.hasErrors()) {
            // Primer error de cada campo, para mostrarlo bajo su casilla en el JSP
            Map<String, String> errores = new LinkedHashMap<>();
            resultado.getFieldErrors().forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
            model.addAttribute("errores", errores);
            model.addAttribute("error", "Revisa los datos marcados en rojo.");
            return "pages/registro";
        }

        try {
            usuarioService.registrarCliente(form);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "pages/registro";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", "No pudimos crear la cuenta: el correo o el documento ya están registrados.");
            return "pages/registro";
        }

        redirectAttributes.addFlashAttribute("mensaje", "¡Tu cuenta quedó creada! Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
