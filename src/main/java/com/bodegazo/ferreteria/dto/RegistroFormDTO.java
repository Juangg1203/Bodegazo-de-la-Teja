package com.bodegazo.ferreteria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario público de registro (/registro).
 * Crea una cuenta con rol CLIENTE y su ficha de cliente asociada.
 */
public class RegistroFormDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 80, message = "El nombre es demasiado largo.")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio.")
    @Size(max = 80, message = "El apellido es demasiado largo.")
    private String apellido;

    @NotBlank(message = "Selecciona el tipo de documento.")
    @Pattern(regexp = "CC|CE|NIT|PAS", message = "Tipo de documento no válido.")
    private String tipoDocumento = "CC";

    @NotBlank(message = "El número de documento es obligatorio.")
    @Pattern(regexp = "[0-9A-Za-z-]{4,30}", message = "El documento solo puede tener números, letras o guiones (4 a 30 caracteres).")
    private String numeroDocumento;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Escribe un correo válido.")
    @Size(max = 150, message = "El correo es demasiado largo.")
    private String correo;

    @Pattern(regexp = "^$|[0-9+ ]{7,20}", message = "Escribe un teléfono válido (solo números).")
    private String telefono;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 8, max = 72, message = "La contraseña debe tener al menos 8 caracteres.")
    private String password;

    @NotBlank(message = "Confirma tu contraseña.")
    private String confirmarPassword;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmarPassword() { return confirmarPassword; }
    public void setConfirmarPassword(String confirmarPassword) { this.confirmarPassword = confirmarPassword; }
}
