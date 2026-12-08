package com.sistemaGestion.api.controller;

import com.sistemaGestion.api.dto.TiendaAliadaRequest;
import com.sistemaGestion.api.dto.TiendaAliadaResponseDTO;
import com.sistemaGestion.api.dto.TiendaAliadaUpdateRequest;
import com.sistemaGestion.api.service.TiendaAliadaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tiendas")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
@RequiredArgsConstructor
public class TiendaAliadaController {

    private final TiendaAliadaService tiendaAliadaService;

    @GetMapping
    public List<TiendaAliadaResponseDTO> listar() {
        return tiendaAliadaService.listar();
    }

    @GetMapping("/activas")
    public List<TiendaAliadaResponseDTO> listarActivas() {
        return tiendaAliadaService.listarActivas();
    }

    @GetMapping("/{id}")
    public TiendaAliadaResponseDTO obtener(@PathVariable Long id) {
        return tiendaAliadaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<TiendaAliadaResponseDTO> crear(@Valid @RequestBody TiendaAliadaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tiendaAliadaService.crear(request));
    }

    /** Actualización parcial: los campos omitidos o null no se modifican. */
    @PutMapping("/{id}")
    public TiendaAliadaResponseDTO actualizar(@PathVariable Long id,
                                              @Valid @RequestBody TiendaAliadaUpdateRequest request) {
        return tiendaAliadaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> eliminar(@PathVariable Long id) {
        tiendaAliadaService.eliminar(id);
        return Map.of("mensaje", "Tienda eliminada correctamente");
    }
}
