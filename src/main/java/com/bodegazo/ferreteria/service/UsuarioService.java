package com.bodegazo.ferreteria.service;

import com.bodegazo.ferreteria.dto.RegistroFormDTO;
import com.bodegazo.ferreteria.dto.UsuarioFormDTO;
import com.bodegazo.ferreteria.dto.UsuarioResumenDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UsuarioService {

    Page<UsuarioResumenDTO> listar(String busqueda, Pageable pageable);

    UsuarioFormDTO obtenerFormularioPorId(Long id);

    /** Crea o actualiza (según si form.getId() es null). Si password viene vacío al editar, no la cambia. */
    Long guardar(UsuarioFormDTO form);

    void desactivar(Long id);

    void activar(Long id);

    /**
     * Registro público: crea un usuario con rol CLIENTE y su ficha de cliente.
     * Si ya existía un cliente con ese documento sin cuenta (por ejemplo, creado
     * en una venta de mostrador), se le asocia la nueva cuenta en vez de duplicarlo.
     * Lanza IllegalArgumentException con un mensaje para el usuario si algo no cuadra.
     */
    Long registrarCliente(RegistroFormDTO form);
}
