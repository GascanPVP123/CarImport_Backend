package com.sistemaGestion.api.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Traducción centralizada de excepciones a respuestas HTTP.
 * Formato: { "error": "mensaje" } y, en errores de validación, además { "campos": { campo: mensaje } }.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Índice creado por docs/migrations/2026-11-25_01_pagos_recibos_voucher_unico.sql */
    private static final String INDICE_VOUCHER_UNICO = "ux_pagos_recibos_voucher";

    /** Operación que requiere usuario autenticado (lanzada por UsuarioActual). */
    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<Map<String, Object>> noAutenticado(NoAutenticadoException e) {
        return error(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(RecursoNoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> reglaNegocio(ReglaNegocioException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, Object>> conflicto(ConflictoException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    /** @Valid sobre un @RequestBody: 400 con el detalle de cada campo inválido. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError fe : e.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(fe.getField(), Objects.toString(fe.getDefaultMessage(), "valor inválido"));
        }
        e.getBindingResult().getGlobalErrors()
                .forEach(ge -> campos.putIfAbsent(ge.getObjectName(), ge.getDefaultMessage()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Datos de entrada inválidos");
        body.put("campos", campos);
        return ResponseEntity.badRequest().body(body);
    }

    /** Validación de parámetros simples (@RequestParam/@PathVariable con restricciones). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> restriccion(ConstraintViolationException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v ->
                campos.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Datos de entrada inválidos");
        body.put("campos", campos);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> cuerpoIlegible(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido o tiene tipos incorrectos");
    }

    /** P. ej. ?estado=FOO para un enum o /productos/abc para un id numérico. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tipoInvalido(MethodArgumentTypeMismatchException e) {
        return error(HttpStatus.BAD_REQUEST, "Valor inválido para '" + e.getName() + "': " + e.getValue());
    }

    /** ?sort=campoInexistente en un listado paginado. */
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Map<String, Object>> ordenInvalido(PropertyReferenceException e) {
        return error(HttpStatus.BAD_REQUEST, "No se puede ordenar por '" + e.getPropertyName() + "'");
    }

    /**
     * Restricciones de BD (únicos, FKs). Cubre la carrera entre dos registros del mismo voucher,
     * SKU duplicados y borrados de registros referenciados por otros.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridad(DataIntegrityViolationException e) {
        String detalle = String.valueOf(e.getMostSpecificCause().getMessage());
        String mensaje;
        if (detalle.contains(INDICE_VOUCHER_UNICO)) {
            mensaje = "El voucher ya fue registrado";
        } else if (detalle.contains("codigo_sku")) {
            mensaje = "El código SKU ya existe";
        } else if (detalle.toLowerCase().contains("foreign key") || detalle.contains("violates foreign")) {
            mensaje = "El registro está referenciado por otros datos y no puede modificarse o eliminarse";
        } else {
            mensaje = "La operación viola una restricción de integridad de datos";
        }
        log.warn("Violación de integridad: {}", detalle);
        return error(HttpStatus.CONFLICT, mensaje);
    }

    /**
     * Resto de errores. Las excepciones propias de Spring MVC (404 de ruta, 405, 415, ...) conservan
     * su código; cualquier otra cosa es un 500 sin filtrar detalles internos al cliente.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> inesperado(Exception e) {
        if (e instanceof ErrorResponse er) {
            HttpStatusCode status = er.getStatusCode();
            return ResponseEntity.status(status).body(Map.of("error",
                    Objects.toString(er.getBody().getDetail(), "Error en la petición")));
        }
        log.error("Error no controlado", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status)
                .body(Map.of("error", Objects.toString(mensaje, status.getReasonPhrase())));
    }
}
