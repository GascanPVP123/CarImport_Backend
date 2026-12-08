package com.sistemaGestion.api.service;

import com.sistemaGestion.api.dto.ImportadoraRequest;
import com.sistemaGestion.api.dto.ImportadoraResponseDTO;
import com.sistemaGestion.api.exception.ConflictoException;
import com.sistemaGestion.api.exception.RecursoNoEncontradoException;
import com.sistemaGestion.api.model.Importadora;
import com.sistemaGestion.api.repository.ImportadoraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.sistemaGestion.api.service.Textos.limpiar;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImportadoraService {

    private final ImportadoraRepository importadoraRepository;

    public List<ImportadoraResponseDTO> listar() {
        return importadoraRepository.findAll(Sort.by("razonSocial")).stream()
                .map(ImportadoraResponseDTO::from)
                .toList();
    }

    public ImportadoraResponseDTO obtener(Long id) {
        return ImportadoraResponseDTO.from(buscar(id));
    }

    @Transactional
    public ImportadoraResponseDTO crear(ImportadoraRequest request) {
        String ruc = request.ruc().trim();
        if (importadoraRepository.existsByRuc(ruc)) {
            throw new ConflictoException("Ya existe una importadora con RUC " + ruc);
        }
        Importadora importadora = new Importadora();
        aplicar(importadora, request, ruc);
        return ImportadoraResponseDTO.from(importadoraRepository.save(importadora));
    }

    @Transactional
    public ImportadoraResponseDTO actualizar(Long id, ImportadoraRequest request) {
        Importadora importadora = buscar(id);
        String ruc = request.ruc().trim();
        if (importadoraRepository.existsByRucAndIdNot(ruc, id)) {
            throw new ConflictoException("Ya existe una importadora con RUC " + ruc);
        }
        aplicar(importadora, request, ruc);
        return ImportadoraResponseDTO.from(importadoraRepository.save(importadora));
    }

    @Transactional
    public void eliminar(Long id) {
        importadoraRepository.delete(buscar(id));
        importadoraRepository.flush();
    }

    private Importadora buscar(Long id) {
        return importadoraRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Importadora no encontrada con ID: " + id));
    }

    private static void aplicar(Importadora importadora, ImportadoraRequest request, String ruc) {
        importadora.setRuc(ruc);
        importadora.setRazonSocial(request.razonSocial().trim());
        importadora.setTelefono(limpiar(request.telefono()));
        importadora.setDireccion(limpiar(request.direccion()));
        importadora.setEmail(limpiar(request.email()));
    }
}
