package com.sistemaGestion.api.dto;

import com.sistemaGestion.api.model.TiendaAliada;

import java.time.LocalDateTime;

public record TiendaAliadaResponseDTO(
        Long id,
        String nombre,
        String ruc,
        String direccion,
        String telefono,
        String contacto,
        String email,
        String observaciones,
        Boolean activo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TiendaAliadaResponseDTO from(TiendaAliada t) {
        return new TiendaAliadaResponseDTO(t.getId(), t.getNombre(), t.getRuc(), t.getDireccion(),
                t.getTelefono(), t.getContacto(), t.getEmail(), t.getObservaciones(), t.getActivo(),
                t.getCreatedAt(), t.getUpdatedAt());
    }
}
