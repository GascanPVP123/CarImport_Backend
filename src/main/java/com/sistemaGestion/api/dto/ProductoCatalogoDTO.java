package com.sistemaGestion.api.dto;

import com.sistemaGestion.api.model.Producto;

import java.math.BigDecimal;

/** Vista de catálogo para vendedores: sin precioCompra (costo) ni datos de proveedor. */
public record ProductoCatalogoDTO(
        Long id,
        String codigoSku,
        String nombre,
        String descripcion,
        String imagenUrl,
        Integer stock,
        Integer stockMinimo,
        BigDecimal precioMenor,
        BigDecimal precioMayor,
        BigDecimal precioVenta,
        String unidadMedida
) {
    public static ProductoCatalogoDTO from(Producto p) {
        return new ProductoCatalogoDTO(p.getId(), p.getCodigoSku(), p.getNombre(), p.getDescripcion(),
                p.getImagenUrl(), p.getStock(), p.getStockMinimo(), p.getPrecioMenor(),
                p.getPrecioMayor(), p.getPrecioVenta(), p.getUnidadMedida());
    }
}
