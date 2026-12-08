package com.sistemaGestion.api.dto;

import com.sistemaGestion.api.model.Importadora;

import java.time.LocalDateTime;

public record ImportadoraResponseDTO(
        Long id,
        String ruc,
        String razonSocial,
        String telefono,
        String direccion,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ImportadoraResponseDTO from(Importadora i) {
        return new ImportadoraResponseDTO(i.getId(), i.getRuc(), i.getRazonSocial(), i.getTelefono(),
                i.getDireccion(), i.getEmail(), i.getCreatedAt(), i.getUpdatedAt());
    }
}
