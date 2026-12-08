package com.sistemaGestion.api.service;

/** Normalización de texto de entrada compartida por los servicios de catálogo. */
final class Textos {

    private Textos() {
    }

    /** Recorta espacios; las cadenas vacías se guardan como null (evita choques en columnas UNIQUE). */
    static String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String recortado = valor.trim();
        return recortado.isEmpty() ? null : recortado;
    }
}
