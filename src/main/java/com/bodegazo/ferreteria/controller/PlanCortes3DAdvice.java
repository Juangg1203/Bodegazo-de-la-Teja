package com.bodegazo.ferreteria.controller;

import com.bodegazo.ferreteria.entity.Producto;
import com.bodegazo.ferreteria.repository.ProductoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulación 3D del Plan de Cortes: deja en el modelo de las páginas de
 * PlanCortesController la lista de tejas UPVC activas del catálogo (código,
 * nombre, largo y ancho) como JSON, para que la vista 3D modele la teja
 * escogida con su perfil y color reales.
 *
 * Va aparte (y no dentro del controlador) para no tocar el código existente.
 */
@ControllerAdvice(assignableTypes = PlanCortesController.class)
public class PlanCortes3DAdvice {

    private final ProductoRepository productoRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PlanCortes3DAdvice(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @ModelAttribute("tejas3dJson")
    public String tejas3dJson() {
        List<Map<String, Object>> tejas = new ArrayList<>();
        try {
            for (Producto p : productoRepository.findByTipoProductoIn(List.of("TEJA_UPVC"), Pageable.unpaged())) {
                if (Boolean.FALSE.equals(p.getActivo())) {
                    continue;
                }
                Map<String, Object> t = new LinkedHashMap<>();
                t.put("codigo", p.getCodigo());
                t.put("nombre", p.getNombre());
                t.put("largoM", p.getLargoM());
                t.put("anchoM", p.getAnchoM());
                t.put("grosorMm", p.getGrosorMm());
                tejas.add(t);
            }
            return objectMapper.writeValueAsString(tejas);
        } catch (Exception e) {
            // Si falla la consulta, la vista 3D usa los perfiles genéricos.
            return "[]";
        }
    }
}
