package com.sistemaGestion.api.controller;

import com.sistemaGestion.api.dto.CargoPendienteDTO;
import com.sistemaGestion.api.dto.PagoReciboRequest;
import com.sistemaGestion.api.dto.PagoReciboResponseDTO;
import com.sistemaGestion.api.service.PagoReciboService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Tesorería — pagos/vouchers de clientes y su aplicación a cargos de cuenta corriente.
 *
 * POST   /api/pagos-recibos                              registrar pago (+ asignaciones opcionales)
 * GET    /api/pagos-recibos?clienteId=&desde=&hasta=     listar (resumen)
 * GET    /api/pagos-recibos/{id}                         detalle con asignaciones
 * GET    /api/pagos-recibos/cargos-pendientes/{clienteId} cargos por cobrar del cliente
 * DELETE /api/pagos-recibos/{id}                         anular pago (revierte estados de cargos)
 *
 * Los errores se traducen en GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/pagos-recibos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PagoReciboController {

    private final PagoReciboService pagoReciboService;

    @PostMapping
    public ResponseEntity<PagoReciboResponseDTO> registrar(@RequestBody PagoReciboRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoReciboService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<PagoReciboResponseDTO>> listar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(pagoReciboService.listar(clienteId, desde, hasta));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoReciboResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(pagoReciboService.obtener(id));
    }

    @GetMapping("/cargos-pendientes/{clienteId}")
    public ResponseEntity<List<CargoPendienteDTO>> cargosPendientes(@PathVariable Long clienteId) {
        return ResponseEntity.ok(pagoReciboService.cargosPendientes(clienteId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> anular(@PathVariable Long id) {
        pagoReciboService.anular(id);
        return ResponseEntity.noContent().build();
    }
}
