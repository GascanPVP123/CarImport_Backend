package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Actualización parcial de tienda aliada: los campos null se dejan como están
 * (mismo comportamiento que tenía el PUT antes del refactor).
 */
public record TiendaAliadaUpdateRequest(
        @Pattern(regexp = ".*\\S.*", message = "El nombre no puede quedar vacío")
        @Size(max = 150) String nombre,
        @Size(max = 11) String ruc,
        @Size(max = 255) String direccion,
        @Size(max = 20) String telefono,
        @Size(max = 100) String contacto,
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100) String email,
        String observaciones,
        Boolean activo
) {
}
