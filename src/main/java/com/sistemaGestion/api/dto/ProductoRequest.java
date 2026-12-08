package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Alta/edición de producto. Los precios y stockMinimo nulos toman el valor por defecto
 * de la entidad (0 y 3 respectivamente).
 */
public record ProductoRequest(
        @NotBlank(message = "El código SKU es obligatorio")
        @Size(max = 50) String codigoSku,
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 150) String nombre,
        @Size(max = 255) String imagenUrl,
        String descripcion,
        @PositiveOrZero(message = "El precio de compra no puede ser negativo") BigDecimal precioCompra,
        @PositiveOrZero(message = "El precio de venta no puede ser negativo") BigDecimal precioVenta,
        @PositiveOrZero(message = "El precio por menor no puede ser negativo") BigDecimal precioMenor,
        @PositiveOrZero(message = "El precio por mayor no puede ser negativo") BigDecimal precioMayor,
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock,
        @PositiveOrZero(message = "El stock mínimo no puede ser negativo") Integer stockMinimo,
        @Size(max = 20) String unidadMedida,
        Long importadoraId,
        Long proveedorId
) {
}
