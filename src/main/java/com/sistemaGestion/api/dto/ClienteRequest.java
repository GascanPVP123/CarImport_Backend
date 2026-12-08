package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150) String nombre,
        @Size(max = 20) String documento,
        @Size(max = 200) String direccion,
        @Size(max = 20) String telefono,
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100) String email
) {
}
