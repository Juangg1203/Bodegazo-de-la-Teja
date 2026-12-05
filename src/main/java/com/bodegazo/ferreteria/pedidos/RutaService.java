package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.entity.*;
import com.bodegazo.ferreteria.exception.RecursoNoEncontradoException;
import com.bodegazo.ferreteria.repository.*;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Rutas de entrega: agrupar pedidos, asignar conductor y vehículo, ordenar y seguir cada entrega. */
@Service
public class RutaService {

    private final RutaRepository rutaRepository;
    private final EntregaRepository entregaRepository;
    private final ConductorRepository conductorRepository;
    private final VehiculoRepository vehiculoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoService pedidoService;
    private final NotificacionService notificaciones;

    public RutaService(RutaRepository rutaRepository, EntregaRepository entregaRepository,
                       ConductorRepository conductorRepository, VehiculoRepository vehiculoRepository,
                       UsuarioRepository usuarioRepository, PedidoService pedidoService,
                       NotificacionService notificaciones) {
        this.rutaRepository = rutaRepository;
        this.entregaRepository = entregaRepository;
        this.conductorRepository = conductorRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoService = pedidoService;
        this.notificaciones = notificaciones;
    }

    @Transactional(readOnly = true)
    public List<Ruta> recientes() {
        List<Ruta> rutas = rutaRepository.findTop50ByOrderByFechaSalidaDescIdDesc();
        rutas.forEach(this::inicializar);
        return rutas;
    }

    @Transactional(readOnly = true)
    public Ruta detalle(Long id) {
        Ruta r = rutaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Ruta no encontrada: " + id));
        inicializar(r);
        return r;
    }

    private void inicializar(Ruta r) {
        Hibernate.initialize(r.getConductor());
        Hibernate.initialize(r.getVehiculo());
        for (Entrega e : r.getEntregas()) {
            pedidoService.inicializar(e.getPedido());
        }
    }

    /**
     * Crea la ruta con los pedidos elegidos (en el orden recibido). Devuelve
     * avisos (p. ej. si el peso supera la capacidad del vehículo), sin bloquear.
     */
    @Transactional
    public List<String> crear(LocalDate fecha, Long conductorId, Long vehiculoId, List<Long> pedidoIds, String notas,
                              Long adminId, Ruta[] creada) {
        if (pedidoIds == null || pedidoIds.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un pedido para la ruta.");
        }
        Conductor conductor = conductorRepository.findById(conductorId)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un conductor."));
        Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un vehículo."));
        Usuario admin = usuarioRepository.getReferenceById(adminId);

        Ruta ruta = new Ruta();
        ruta.setFechaSalida(fecha == null ? LocalDate.now(PedidoService.ZONA) : fecha);
        ruta.setConductor(conductor);
        ruta.setVehiculo(vehiculo);
        ruta.setNotas(notas == null || notas.isBlank() ? null : notas.trim());
        rutaRepository.save(ruta);

        List<String> avisos = new ArrayList<>();
        BigDecimal peso = BigDecimal.ZERO;
        int orden = 1;
        for (Long id : pedidoIds) {
            Pedido p = pedidoService.bloquear(id);
            if (!Pedido.PREPARADO.equals(p.getEstado()) || p.isRecogeEnBodega()) {
                throw new IllegalStateException("El pedido " + p.getNumero() + " no está preparado para despacho a domicilio.");
            }
            Entrega e = new Entrega();
            e.setRuta(ruta);
            e.setPedido(p);
            e.setOrden(orden++);
            ruta.getEntregas().add(e);
            entregaRepository.save(e);
            pedidoService.cambiar(p, Pedido.ASIGNADO_RUTA, admin, "Asignado a la " + ruta.getNumero()
                    + " (" + conductor.getNombre() + ", " + vehiculo.getEtiqueta() + ").");
            if (p.getPesoTotalKg() != null) peso = peso.add(p.getPesoTotalKg());
        }
        if (peso.compareTo(vehiculo.getCapacidadKg()) > 0) {
            avisos.add("Ojo: los pedidos suman " + peso.stripTrailingZeros().toPlainString() + " kg y el vehículo carga "
                    + vehiculo.getCapacidadKg().stripTrailingZeros().toPlainString() + " kg.");
        }
        if (!Boolean.TRUE.equals(vehiculo.getDisponible())) {
            avisos.add("Ojo: el vehículo está marcado como no disponible.");
        }
        creada[0] = ruta;
        return avisos;
    }

    /** Sube o baja una entrega en el orden de visita. */
    @Transactional
    public void mover(Long rutaId, Long entregaId, boolean arriba) {
        Ruta r = rutaRepository.findById(rutaId).orElseThrow();
        if (Ruta.FINALIZADA.equals(r.getEstado()) || Ruta.CANCELADA.equals(r.getEstado())) return;
        List<Entrega> lista = new ArrayList<>(r.getEntregas());
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(entregaId)) {
                int j = arriba ? i - 1 : i + 1;
                if (j < 0 || j >= lista.size()) return;
                Entrega tmp = lista.get(i);
                lista.set(i, lista.get(j));
                lista.set(j, tmp);
                break;
            }
        }
        for (int i = 0; i < lista.size(); i++) lista.get(i).setOrden(i + 1);
    }

    /** Saca un pedido de una ruta que no ha salido; vuelve a "Preparado para despacho". */
    @Transactional
    public void quitar(Long rutaId, Long entregaId, Long adminId) {
        Ruta r = rutaRepository.findById(rutaId).orElseThrow();
        if (!Ruta.PLANEADA.equals(r.getEstado())) {
            throw new IllegalStateException("Solo se pueden quitar pedidos antes de que la ruta salga.");
        }
        Entrega e = r.getEntregas().stream().filter(x -> x.getId().equals(entregaId)).findFirst().orElseThrow();
        Pedido p = pedidoService.bloquear(e.getPedido().getId());
        r.getEntregas().remove(e);
        entregaRepository.delete(e);
        if (Pedido.ASIGNADO_RUTA.equals(p.getEstado())) {
            pedidoService.cambiar(p, Pedido.PREPARADO, usuarioRepository.getReferenceById(adminId),
                    "Retirado de la " + r.getNumero() + ".");
        }
    }

    /** La ruta sale de la bodega: todos sus pedidos pasan a "En camino" y el cliente recibe el aviso. */
    @Transactional
    public void iniciar(Long rutaId, Long adminId) {
        Ruta r = rutaRepository.findById(rutaId).orElseThrow();
        if (!Ruta.PLANEADA.equals(r.getEstado())) {
            throw new IllegalStateException("Esta ruta ya salió o está cerrada.");
        }
        if (r.getEntregas().isEmpty()) {
            throw new IllegalStateException("La ruta no tiene pedidos.");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        r.setEstado(Ruta.EN_CAMINO);
        r.setFechaInicio(OffsetDateTime.now());
        for (Entrega e : r.getEntregas()) {
            if (!Entrega.PENDIENTE.equals(e.getEstado())) continue;
            Pedido p = pedidoService.bloquear(e.getPedido().getId());
            if (p.isCancelado()) continue;
            e.setEstado(Entrega.EN_CAMINO);
            pedidoService.cambiar(p, Pedido.EN_CAMINO, admin, "Salió de la bodega en la " + r.getNumero()
                    + " con " + r.getConductor().getNombre() + ".");
        }
    }

    /** Resultado de una entrega: entregada o no se pudo (vuelve a quedar pendiente de despacho). */
    @Transactional
    public void marcar(Long rutaId, Long entregaId, boolean entregada, String nota, Long adminId) {
        Ruta r = rutaRepository.findById(rutaId).orElseThrow();
        if (!Ruta.EN_CAMINO.equals(r.getEstado())) {
            throw new IllegalStateException("Primero marca la salida de la ruta.");
        }
        Entrega e = r.getEntregas().stream().filter(x -> x.getId().equals(entregaId)).findFirst().orElseThrow();
        if (!Entrega.EN_CAMINO.equals(e.getEstado())) {
            throw new IllegalStateException("Esta entrega ya tiene resultado.");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        Pedido p = pedidoService.bloquear(e.getPedido().getId());
        String n = nota == null || nota.isBlank() ? null : nota.trim();
        e.setNota(n);
        e.setFechaEntrega(OffsetDateTime.now());
        if (entregada) {
            e.setEstado(Entrega.ENTREGADA);
            pedidoService.cambiar(p, Pedido.ENTREGADO, admin, "Entregado por " + r.getConductor().getNombre()
                    + (n == null ? "." : ". " + n));
            if (Pedido.PAGO_CONTRA_ENTREGA.equals(p.getEstadoPago())) {
                notificaciones.alPersonal(p, "COBRAR_CONTRA_ENTREGA", "Registrar cobro de " + p.getNumero(),
                        "Se entregó contra entrega. Registra el pago recibido.");
            }
        } else {
            e.setEstado(Entrega.NO_ENTREGADA);
            pedidoService.cambiar(p, Pedido.PREPARADO, admin, "No se pudo entregar" + (n == null ? "." : ": " + n)
                    + " Queda pendiente para otra ruta.");
            notificaciones.alCliente(p, "ENTREGA_FALLIDA", "No pudimos entregar tu pedido",
                    "Intentamos entregar el pedido " + p.getNumero() + " y no fue posible"
                            + (n == null ? "" : " (" + n + ")") + ". Te contactaremos para programar otra entrega.");
        }
        boolean todas = r.getEntregas().stream().noneMatch(x -> Entrega.EN_CAMINO.equals(x.getEstado())
                || Entrega.PENDIENTE.equals(x.getEstado()));
        if (todas) {
            r.setEstado(Ruta.FINALIZADA);
            r.setFechaFin(OffsetDateTime.now());
        }
    }

    /** Cancela una ruta que no ha salido: sus pedidos vuelven a "Preparado para despacho". */
    @Transactional
    public void cancelar(Long rutaId, Long adminId) {
        Ruta r = rutaRepository.findById(rutaId).orElseThrow();
        if (!Ruta.PLANEADA.equals(r.getEstado())) {
            throw new IllegalStateException("Solo se puede cancelar una ruta que no ha salido.");
        }
        Usuario admin = usuarioRepository.getReferenceById(adminId);
        for (Entrega e : r.getEntregas()) {
            Pedido p = pedidoService.bloquear(e.getPedido().getId());
            e.setEstado(Entrega.NO_ENTREGADA);
            e.setNota("Ruta cancelada.");
            if (Pedido.ASIGNADO_RUTA.equals(p.getEstado())) {
                pedidoService.cambiar(p, Pedido.PREPARADO, admin, "La " + r.getNumero() + " se canceló.");
            }
        }
        r.setEstado(Ruta.CANCELADA);
    }
}
