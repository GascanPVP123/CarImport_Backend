package com.sistemaGestion.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImportadoraRequest(
        @NotBlank(message = "El RUC es obligatorio")
        @Size(max = 11, message = "El RUC admite como máximo 11 caracteres") String ruc,
        @NotBlank(message = "La razón social es obligatoria")
        @Size(max = 150) String razonSocial,
        @Size(max = 20) String telefono,
        @Size(max = 200) String direccion,
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 100) String email
) {
}
