package com.bodegazo.ferreteria.service;

import com.bodegazo.ferreteria.dto.LecturaFotoDTO;

public interface LecturaFotoService {

    /** true si hay clave de Gemini configurada (si no, todo se escribe a mano). */
    boolean disponible();

    /** Lee la foto de una página del cuaderno de ventas del día. Nunca lanza: si falla, devuelve un aviso. */
    LecturaFotoDTO leerCuadernoVentas(byte[] imagen, String tipoMime);

    /** Lee la foto de una factura de compra a proveedor. Nunca lanza: si falla, devuelve un aviso. */
    LecturaFotoDTO leerFactura(byte[] imagen, String tipoMime);

    /** Manda una consulta mínima a Google y devuelve en palabras si funcionó y cuánto tardó. */
    String probarConexion();
}
