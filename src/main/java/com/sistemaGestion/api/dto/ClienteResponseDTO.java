package com.sistemaGestion.api.dto;

import com.sistemaGestion.api.model.Cliente;

import java.time.LocalDateTime;

public record ClienteResponseDTO(
        Long id,
        String nombre,
        String documento,
        String direccion,
        String telefono,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ClienteResponseDTO from(Cliente c) {
        return new ClienteResponseDTO(c.getId(), c.getNombre(), c.getDocumento(), c.getDireccion(),
                c.getTelefono(), c.getEmail(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
