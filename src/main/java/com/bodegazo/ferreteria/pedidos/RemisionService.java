package com.bodegazo.ferreteria.pedidos;

import com.bodegazo.ferreteria.entity.Cliente;
import com.bodegazo.ferreteria.entity.DetalleCotizacion;
import com.bodegazo.ferreteria.entity.DireccionEntrega;
import com.bodegazo.ferreteria.entity.Pedido;
import com.bodegazo.ferreteria.repository.PedidoRepository;
import com.bodegazo.ferreteria.utils.PdfGeneratorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Arma el PDF de la remisión de un pedido (lo que el cliente compró y cómo se le entrega). */
@Service
public class RemisionService {

    private final PedidoRepository pedidoRepository;
    private final PdfGeneratorUtil pdf;
    private final DatosPago datosPago;

    public RemisionService(PedidoRepository pedidoRepository, PdfGeneratorUtil pdf, DatosPago datosPago) {
        this.pedidoRepository = pedidoRepository;
        this.pdf = pdf;
        this.datosPago = datosPago;
    }

    @Transactional(readOnly = true)
    public byte[] pdf(Long pedidoId) {
        Pedido p = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
        Cliente c = p.getCliente();
        DireccionEntrega d = p.getDireccion();

        List<PdfGeneratorUtil.RenglonRemision> renglones = new ArrayList<>();
        for (DetalleCotizacion det : p.getCotizacion().getDetalles()) {
            renglones.add(new PdfGeneratorUtil.RenglonRemision(
                    det.getProducto().getNombre(), det.getProducto().getCodigo(),
                    det.getCantidad(), det.getPrecioUnitario(), det.getSubtotal()));
        }

        String nombre = d != null && d.getNombreContacto() != null ? d.getNombreContacto()
                : (c.getNombre() + (c.getApellido() == null ? "" : " " + c.getApellido()));
        String entrega;
        String domicilio;
        if (p.isRecogeEnBodega()) {
            entrega = "Recoge en la bodega";
            domicilio = "Sin costo";
        } else {
            entrega = d == null ? "A domicilio" : d.getDireccionCompleta()
                    + (d.getDepartamento() == null ? "" : ", " + d.getDepartamento());
            domicilio = p.isDomicilioResuelto() ? null : "Por confirmar";
        }

        return pdf.generarRemisionPdf(new PdfGeneratorUtil.Remision(
                "REMISIÓN " + p.getNumero(),
                p.getFechaTexto(),
                nombre,
                c.getNumeroDocumento(),
                d != null && d.getCelular() != null ? d.getCelular() : c.getTelefono(),
                entrega,
                d == null ? null : d.getIndicaciones(),
                p.getMetodoPagoTexto(),
                p.getEstadoPagoTexto(),
                renglones,
                p.getSubtotalProductos(),
                p.getCostoDomicilio(),
                domicilio,
                p.getTotal(),
                datosPago.cuentas()));
    }
}
