package com.sistemaGestion.api.controller;

import com.sistemaGestion.api.dto.MovimientoRequest;
import com.sistemaGestion.api.dto.MovimientoResponseDTO;
import com.sistemaGestion.api.dto.ResumenCuentasDTO;
import com.sistemaGestion.api.dto.SaldoTiendaDTO;
import com.sistemaGestion.api.exception.RecursoNoEncontradoException;
import com.sistemaGestion.api.exception.ReglaNegocioException;
import com.sistemaGestion.api.model.*;
import com.sistemaGestion.api.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cuentas-corrientes")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class CuentaCorrienteController {

    private final CuentaCorrienteRepository cuentaCorrienteRepository;
    private final TiendaAliadaRepository tiendaAliadaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final NotaVentaRepository notaVentaRepository;
    private final PedidoRepository pedidoRepository;

    public CuentaCorrienteController(
            CuentaCorrienteRepository cuentaCorrienteRepository,
            TiendaAliadaRepository tiendaAliadaRepository,
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            NotaVentaRepository notaVentaRepository,
            PedidoRepository pedidoRepository) {
        this.cuentaCorrienteRepository = cuentaCorrienteRepository;
        this.tiendaAliadaRepository = tiendaAliadaRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.notaVentaRepository = notaVentaRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // ========== SALDOS ==========

    @GetMapping("/saldos")
    public ResponseEntity<List<SaldoTiendaDTO>> obtenerSaldos() {
        List<SaldoTiendaDTO> saldos = cuentaCorrienteRepository.findSaldosTiendas().stream()
                .map(CuentaCorrienteController::aSaldoDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(saldos);
    }

    @GetMapping("/saldos/{tiendaId}")
    public ResponseEntity<SaldoTiendaDTO> obtenerSaldoPorTienda(@PathVariable Long tiendaId) {
        VistaSaldoTienda v = cuentaCorrienteRepository.findSaldoByTiendaId(tiendaId);
        if (v == null) {
            throw new RecursoNoEncontradoException("Tienda no encontrada");
        }
        return ResponseEntity.ok(aSaldoDTO(v));
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenCuentasDTO> obtenerResumen() {
        var resumen = cuentaCorrienteRepository.findResumenGeneral();
        ResumenCuentasDTO dto = new ResumenCuentasDTO();
        dto.setTotalDebe(resumen.getTotalDebe());
        dto.setTotalHaber(resumen.getTotalHaber());
        dto.setSaldoNeto(resumen.getSaldoNeto());
        dto.setTotalTiendas(resumen.getTotalTiendas());
        return ResponseEntity.ok(dto);
    }

    // ========== MOVIMIENTOS ==========

    @GetMapping("/movimientos/{tiendaId}")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerMovimientos(@PathVariable Long tiendaId) {
        return ResponseEntity.ok(cuentaCorrienteRepository.findByTiendaIdOrderByFechaDesc(tiendaId)
                .stream().map(MovimientoResponseDTO::from).toList());
    }

    @GetMapping("/movimientos/cliente/{clienteId}")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerMovimientosCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(cuentaCorrienteRepository.findByClienteIdOrderByFechaDesc(clienteId)
                .stream().map(MovimientoResponseDTO::from).toList());
    }

    @PostMapping("/movimientos")
    public ResponseEntity<MovimientoResponseDTO> crearMovimiento(@RequestBody MovimientoRequest request) {
        if (request.getTiendaId() == null && request.getClienteId() == null) {
            throw new ReglaNegocioException("Debe indicar tiendaId o clienteId");
        }

        // TODO: tomar el usuario autenticado del SecurityContext en lugar del id fijo
        Usuario usuario = usuarioRepository.findById(1L)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        CuentaCorriente movimiento = new CuentaCorriente();
        if (request.getTiendaId() != null) {
            movimiento.setTienda(tiendaAliadaRepository.findById(request.getTiendaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Tienda no encontrada")));
        }
        if (request.getClienteId() != null) {
            movimiento.setCliente(clienteRepository.findById(request.getClienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado")));
        }
        if (request.getNotaVentaId() != null) {
            movimiento.setNotaVenta(notaVentaRepository.getReferenceById(request.getNotaVentaId()));
        }
        if (request.getPedidoId() != null) {
            movimiento.setPedido(pedidoRepository.getReferenceById(request.getPedidoId()));
        }
        movimiento.setTipo(enumValido(CuentaCorriente.Tipo.class, request.getTipo(), "tipo"));
        movimiento.setOrigen(enumValido(CuentaCorriente.Origen.class, request.getOrigen(), "origen"));
        movimiento.setConcepto(request.getConcepto());
        movimiento.setMonto(request.getMonto());
        movimiento.setFecha(request.getFecha() != null ? request.getFecha() : LocalDate.now());
        movimiento.setFechaVencimiento(request.getFechaVencimiento());
        movimiento.setReferencia(request.getReferencia());
        movimiento.setDocumentoRef(request.getDocumentoRef());
        movimiento.setObservaciones(request.getObservaciones());
        movimiento.setUsuario(usuario);

        CuentaCorriente guardado = cuentaCorrienteRepository.save(movimiento);
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimientoResponseDTO.from(guardado));
    }

    private static SaldoTiendaDTO aSaldoDTO(VistaSaldoTienda v) {
        SaldoTiendaDTO dto = new SaldoTiendaDTO();
        dto.setTiendaId(v.getTiendaId());
        dto.setTiendaNombre(v.getTiendaNombre());
        dto.setTelefono(v.getTelefono());
        dto.setTotalDebe(v.getTotalDebe() != null ? v.getTotalDebe() : BigDecimal.ZERO);
        dto.setTotalHaber(v.getTotalHaber() != null ? v.getTotalHaber() : BigDecimal.ZERO);
        dto.setSaldoNeto(v.getSaldoNeto() != null ? v.getSaldoNeto() : BigDecimal.ZERO);
        dto.setEstadoSaldo(v.getEstadoSaldo());
        return dto;
    }

    private static <E extends Enum<E>> E enumValido(Class<E> tipo, String valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("'" + campo + "' es obligatorio");
        }
        try {
            return Enum.valueOf(tipo, valor);
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("Valor inválido para '" + campo + "': " + valor
                    + ". Valores permitidos: " + Arrays.toString(tipo.getEnumConstants()));
        }
    }
}