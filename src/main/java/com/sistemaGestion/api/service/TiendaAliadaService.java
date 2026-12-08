package com.sistemaGestion.api.service;

import com.sistemaGestion.api.dto.TiendaAliadaRequest;
import com.sistemaGestion.api.dto.TiendaAliadaResponseDTO;
import com.sistemaGestion.api.dto.TiendaAliadaUpdateRequest;
import com.sistemaGestion.api.exception.ConflictoException;
import com.sistemaGestion.api.exception.RecursoNoEncontradoException;
import com.sistemaGestion.api.model.TiendaAliada;
import com.sistemaGestion.api.repository.TiendaAliadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.sistemaGestion.api.service.Textos.limpiar;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TiendaAliadaService {

    private final TiendaAliadaRepository tiendaAliadaRepository;

    public List<TiendaAliadaResponseDTO> listar() {
        return tiendaAliadaRepository.findAll().stream().map(TiendaAliadaResponseDTO::from).toList();
    }

    public List<TiendaAliadaResponseDTO> listarActivas() {
        return tiendaAliadaRepository.findByActivoTrue().stream().map(TiendaAliadaResponseDTO::from).toList();
    }

    public TiendaAliadaResponseDTO obtener(Long id) {
        return TiendaAliadaResponseDTO.from(buscar(id));
    }

    @Transactional
    public TiendaAliadaResponseDTO crear(TiendaAliadaRequest request) {
        String ruc = limpiar(request.ruc());
        if (ruc != null && tiendaAliadaRepository.existsByRuc(ruc)) {
            throw new ConflictoException("El RUC '" + ruc + "' ya existe");
        }
        TiendaAliada tienda = new TiendaAliada();
        tienda.setNombre(request.nombre().trim());
        tienda.setRuc(ruc);
        tienda.setDireccion(limpiar(request.direccion()));
        tienda.setTelefono(limpiar(request.telefono()));
        tienda.setContacto(limpiar(request.contacto()));
        tienda.setEmail(limpiar(request.email()));
        tienda.setObservaciones(limpiar(request.observaciones()));
        tienda.setActivo(request.activo() == null || request.activo());
        return TiendaAliadaResponseDTO.from(tiendaAliadaRepository.save(tienda));
    }

    /** Actualización parcial: solo se modifican los campos presentes (no null) en la petición. */
    @Transactional
    public TiendaAliadaResponseDTO actualizar(Long id, TiendaAliadaUpdateRequest request) {
        TiendaAliada tienda = buscar(id);

        if (request.nombre() != null) {
            tienda.setNombre(request.nombre().trim());
        }
        if (request.ruc() != null) {
            String ruc = limpiar(request.ruc());
            if (ruc != null && tiendaAliadaRepository.existsByRucAndIdNot(ruc, id)) {
                throw new ConflictoException("El RUC '" + ruc + "' ya existe");
            }
            tienda.setRuc(ruc);
        }
        if (request.direccion() != null) {
            tienda.setDireccion(request.direccion().trim());
        }
        if (request.telefono() != null) {
            tienda.setTelefono(request.telefono().trim());
        }
        if (request.contacto() != null) {
            tienda.setContacto(request.contacto().trim());
        }
        if (request.email() != null) {
            tienda.setEmail(request.email().trim());
        }
        if (request.observaciones() != null) {
            tienda.setObservaciones(request.observaciones().trim());
        }
        if (request.activo() != null) {
            tienda.setActivo(request.activo());
        }
        return TiendaAliadaResponseDTO.from(tiendaAliadaRepository.save(tienda));
    }

    @Transactional
    public void eliminar(Long id) {
        tiendaAliadaRepository.delete(buscar(id));
        tiendaAliadaRepository.flush();
    }

    private TiendaAliada buscar(Long id) {
        return tiendaAliadaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tienda no encontrada con ID: " + id));
    }
}
