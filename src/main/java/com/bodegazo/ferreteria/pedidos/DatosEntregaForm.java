package com.bodegazo.ferreteria.pedidos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.math.BigDecimal;

/** Datos que el cliente escribe al finalizar la compra. Se guarda en sesión entre los dos pasos. */
public class DatosEntregaForm implements Serializable {

    @NotBlank(message = "Escribe tu nombre completo.")
    @Size(max = 150)
    private String nombreCompleto;

    @NotBlank(message = "Escribe tu número de celular.")
    @Pattern(regexp = "^[0-9 +()-]{7,20}$", message = "Escribe un celular válido (solo números).")
    private String celular;

    @NotBlank(message = "Escribe tu correo electrónico.")
    @Email(message = "Escribe un correo válido.")
    @Size(max = 150)
    private String correo;

    /** DOMICILIO o RECOGER. */
    @NotBlank
    @Pattern(regexp = "DOMICILIO|RECOGER")
    private String tipoEntrega = "DOMICILIO";

    @Size(max = 80) private String departamento = "Santander";
    @Size(max = 80) private String ciudad;
    @Size(max = 100) private String barrio;
    @Size(max = 200) private String direccion;
    @Size(max = 150) private String complemento;
    @Size(max = 500) private String indicaciones;

    @DecimalMin("-90") @DecimalMax("90")
    private BigDecimal latitud;
    @DecimalMin("-180") @DecimalMax("180")
    private BigDecimal longitud;

    public boolean isDomicilio() { return "DOMICILIO".equals(tipoEntrega); }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { this.nombreCompleto = v; }
    public String getCelular() { return celular; }
    public void setCelular(String v) { this.celular = v; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { this.correo = v; }
    public String getTipoEntrega() { return tipoEntrega; }
    public void setTipoEntrega(String v) { this.tipoEntrega = v; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String v) { this.departamento = v; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String v) { this.ciudad = v; }
    public String getBarrio() { return barrio; }
    public void setBarrio(String v) { this.barrio = v; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String v) { this.direccion = v; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String v) { this.complemento = v; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String v) { this.indicaciones = v; }
    public BigDecimal getLatitud() { return latitud; }
    public void setLatitud(BigDecimal v) { this.latitud = v; }
    public BigDecimal getLongitud() { return longitud; }
    public void setLongitud(BigDecimal v) { this.longitud = v; }
}
