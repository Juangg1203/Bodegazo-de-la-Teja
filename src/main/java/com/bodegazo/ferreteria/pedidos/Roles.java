package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.security.CustomUserPrincipal;

/** Ayuda para saber si quien navega es personal de la bodega. */
public final class Roles {

    private Roles() {
    }

    /** Administrador o Jefe de Bodega: quienes gestionan pedidos, domicilios y rutas. */
    public static boolean esGestor(CustomUserPrincipal u) {
        return u != null && u.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_JEFE_BODEGA")
                || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    public static boolean esPersonal(CustomUserPrincipal u) {
        return u != null && u.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO")
                || a.getAuthority().equals("ROLE_JEFE_BODEGA") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }
}
