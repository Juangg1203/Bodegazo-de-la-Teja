package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.entity.Notificacion;
import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.entity.Usuario;
import com.bodegazo.ferreteria.repository.NotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Avisos dentro de la web (campanita en la barra). Es el único canal de
 * notificación propio del sistema; para escribirle al cliente por fuera,
 * la bodega usa el botón de WhatsApp del pedido.
 */
@Service
public class NotificacionService {

    private final NotificacionRepository repo;

    public NotificacionService(NotificacionRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void alCliente(Pedido pedido, String tipo, String titulo, String mensaje) {
        Usuario usuario = pedido.getCliente() == null ? null : pedido.getCliente().getUsuario();
        if (usuario == null) return;
        Notificacion n = nueva(pedido, tipo, titulo, mensaje);
        n.setUsuario(usuario);
        repo.save(n);
    }

    @Transactional
    public void alPersonal(Pedido pedido, String tipo, String titulo, String mensaje) {
        Notificacion n = nueva(pedido, tipo, titulo, mensaje);
        n.setParaPersonal(true);
        repo.save(n);
    }

    private static Notificacion nueva(Pedido pedido, String tipo, String titulo, String mensaje) {
        Notificacion n = new Notificacion();
        n.setPedidoId(pedido.getId());
        n.setTipo(tipo);
        n.setTitulo(recortar(titulo, 150));
        n.setMensaje(recortar(mensaje, 500));
        return n;
    }

    @Transactional(readOnly = true)
    public List<Notificacion> delUsuario(Long usuarioId) {
        return repo.findTop50ByUsuarioIdOrderByFechaDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Notificacion> delPersonal() {
        return repo.findTop50ByParaPersonalTrueOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public long sinLeer(Long usuarioId, boolean esPersonal) {
        return esPersonal ? repo.countByParaPersonalTrueAndLeidaFalse() : repo.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Transactional
    public void marcarLeidas(Long usuarioId, boolean esPersonal) {
        if (esPersonal) {
            repo.marcarLeidasDePersonal();
        } else {
            repo.marcarLeidasDeUsuario(usuarioId);
        }
    }

    private static String recortar(String s, int max) {
        return s == null ? "" : (s.length() <= max ? s : s.substring(0, max - 1) + "…");
    }
}
