package com.bodegazo.ferreteria.service;

import com.bodegazo.ferreteria.dto.VentaRapidaFormDTO;

public interface VentaRapidaService {
    /** Registra la venta directamente (sin pasar por cotización), descuenta inventario y deja el movimiento. */
    Long registrar(VentaRapidaFormDTO form, Long usuarioId);

    /** Registra varias ventas juntas (ej. una por forma de pago del cuaderno): o se guardan todas o ninguna. */
    java.util.List<Long> registrarVarias(java.util.List<VentaRapidaFormDTO> formularios, Long usuarioId);

    /** Producto comodín (oculto del catálogo) para ventas de algo que no está en el catálogo. */
    Long idProductoOtros();
}
