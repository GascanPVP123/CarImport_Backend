package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Actualización parcial de importadora: los campos null se dejan como están.
 * ruc y razonSocial, si se envían, no pueden quedar vacíos.
 */
public record ImportadoraUpdateRequest(
        @Pattern(regexp = ".*\\S.*", message = "El RUC es obligatorio")
        @Size(max = 11, message = "El RUC admite como máximo 11 caracteres") String ruc,
        @Pattern(regexp = ".*\\S.*", message = "La razón social es obligatoria")
        @Size(max = 150) String razonSocial,
        @Size(max = 20) String telefono,
        @Size(max = 200) String direccion,
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100) String email
) {
}
