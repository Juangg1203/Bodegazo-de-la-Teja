package com.bodegazo.ferreteria.dto;

import java.util.ArrayList;
import java.util.List;

/** Resultado de leer una foto: los renglones y, si es factura, sus datos de cabecera. */
public class LecturaFotoDTO {
    private String fecha;          // yyyy-MM-dd si se pudo leer
    private String proveedor;      // solo facturas
    private String numeroFactura;  // solo facturas
    private List<RenglonLeidoDTO> renglones = new ArrayList<>();
    private String aviso;
    private String respuestaCruda; // lo que devolvió Google, para diagnosticar si algo falla          // mensaje para mostrar si la lectura falló o no está configurada

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

    public List<RenglonLeidoDTO> getRenglones() { return renglones; }
    public void setRenglones(List<RenglonLeidoDTO> renglones) { this.renglones = renglones; }

    public String getAviso() { return aviso; }
    public void setAviso(String aviso) { this.aviso = aviso; }

    public String getRespuestaCruda() { return respuestaCruda; }
    public void setRespuestaCruda(String respuestaCruda) { this.respuestaCruda = respuestaCruda; }
}
