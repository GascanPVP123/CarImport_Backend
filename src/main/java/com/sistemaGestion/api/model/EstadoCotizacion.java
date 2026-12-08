package com.sistemaGestion.api.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Ciclo de vida de una cotización. Se persiste por nombre (EnumType.STRING), así que los valores
 * coinciden con los textos que ya se guardaban en cotizaciones.estado.
 *
 * Transiciones permitidas (ver bloque static):
 * <ul>
 *   <li>BORRADOR → ENVIADA, APROBADA, RECHAZADA, ANULADA</li>
 *   <li>ENVIADA → BORRADOR, APROBADA, RECHAZADA, VENCIDA, ANULADA</li>
 *   <li>APROBADA → CONVERTIDA, ANULADA</li>
 *   <li>RECHAZADA, VENCIDA → BORRADOR (reabrir)</li>
 *   <li>CONVERTIDA, ANULADA → estados finales</li>
 * </ul>
 */
public enum EstadoCotizacion {
    BORRADOR,
    ENVIADA,
    APROBADA,
    RECHAZADA,
    VENCIDA,
    CONVERTIDA,
    ANULADA;

    private Set<EstadoCotizacion> siguientes;

    static {
        BORRADOR.siguientes = EnumSet.of(ENVIADA, APROBADA, RECHAZADA, ANULADA);
        ENVIADA.siguientes = EnumSet.of(BORRADOR, APROBADA, RECHAZADA, VENCIDA, ANULADA);
        APROBADA.siguientes = EnumSet.of(CONVERTIDA, ANULADA);
        RECHAZADA.siguientes = EnumSet.of(BORRADOR);
        VENCIDA.siguientes = EnumSet.of(BORRADOR);
        CONVERTIDA.siguientes = EnumSet.noneOf(EstadoCotizacion.class);
        ANULADA.siguientes = EnumSet.noneOf(EstadoCotizacion.class);
    }

    public boolean puedeCambiarA(EstadoCotizacion destino) {
        return destino != null && siguientes.contains(destino);
    }

    public Set<EstadoCotizacion> siguientes() {
        return Collections.unmodifiableSet(siguientes);
    }
}
