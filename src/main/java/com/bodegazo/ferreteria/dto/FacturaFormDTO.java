package com.bodegazo.ferreteria.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

/** Factura de ingreso de mercancía con varias líneas (cada línea suma stock). */
public class FacturaFormDTO {
    private Long proveedorId;          // proveedor ya registrado
    private String proveedorNuevo;     // o el nombre de uno nuevo (se crea solo)
    private String numeroFactura;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    private boolean actualizarCosto = true; // dejar el costo del producto igual al de esta factura
    private List<ItemFacturaDTO> items;

    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long proveedorId) { this.proveedorId = proveedorId; }

    public String getProveedorNuevo() { return proveedorNuevo; }
    public void setProveedorNuevo(String proveedorNuevo) { this.proveedorNuevo = proveedorNuevo; }

    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public boolean isActualizarCosto() { return actualizarCosto; }
    public void setActualizarCosto(boolean actualizarCosto) { this.actualizarCosto = actualizarCosto; }

    public List<ItemFacturaDTO> getItems() { return items; }
    public void setItems(List<ItemFacturaDTO> items) { this.items = items; }
}
