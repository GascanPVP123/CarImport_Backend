package com.sistemaGestion.api.dto;

import com.sistemaGestion.api.model.Importadora;
import com.sistemaGestion.api.model.Producto;
import com.sistemaGestion.api.model.Proveedor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Vista completa de producto (administración). Incluye precioCompra. */
public record ProductoDTO(
        Long id,
        String codigoSku,
        String nombre,
        String descripcion,
        String imagenUrl,
        Integer stock,
        Integer stockMinimo,
        BigDecimal precioCompra,
        BigDecimal precioMenor,
        BigDecimal precioMayor,
        BigDecimal precioVenta,
        String unidadMedida,
        Long importadoraId,
        String importadoraRazonSocial,
        Long proveedorId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductoDTO from(Producto p) {
        Importadora imp = p.getImportadora();
        Proveedor prov = p.getProveedor();
        return new ProductoDTO(p.getId(), p.getCodigoSku(), p.getNombre(), p.getDescripcion(),
                p.getImagenUrl(), p.getStock(), p.getStockMinimo(), p.getPrecioCompra(),
                p.getPrecioMenor(), p.getPrecioMayor(), p.getPrecioVenta(), p.getUnidadMedida(),
                imp != null ? imp.getId() : null,
                imp != null ? imp.getRazonSocial() : null,
                prov != null ? prov.getId() : null,
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
