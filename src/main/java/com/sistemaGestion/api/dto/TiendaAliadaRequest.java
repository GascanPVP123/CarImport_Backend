package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta de tienda aliada. Si {@code activo} es null se crea activa. */
public record TiendaAliadaRequest(
        @NotBlank(message = "El nombre de la tienda es obligatorio")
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
