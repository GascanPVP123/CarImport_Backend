package com.sistemaGestion.api.controller;

import com.sistemaGestion.api.dto.ImportadoraRequest;
import com.sistemaGestion.api.dto.ImportadoraResponseDTO;
import com.sistemaGestion.api.dto.ImportadoraUpdateRequest;
import com.sistemaGestion.api.service.ImportadoraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/importadoras")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
@RequiredArgsConstructor
public class ImportadoraController {

    private final ImportadoraService importadoraService;

    @GetMapping
    public List<ImportadoraResponseDTO> listar() {
        return importadoraService.listar();
    }

    @GetMapping("/{id}")
    public ImportadoraResponseDTO obtener(@PathVariable Long id) {
        return importadoraService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ImportadoraResponseDTO> crear(@Valid @RequestBody ImportadoraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(importadoraService.crear(request));
    }

    /** Actualización parcial: 404 si no existe, 400 si ruc/razonSocial se envían vacíos, 409 si el RUC ya existe. */
    @PutMapping("/{id}")
    public ImportadoraResponseDTO actualizar(@PathVariable Long id,
                                             @Valid @RequestBody ImportadoraUpdateRequest request) {
        return importadoraService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        importadoraService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
