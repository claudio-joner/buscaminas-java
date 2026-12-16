package com.buscaminas.persistencia;

/**
 * Una fila de la tabla {@code celda}. La clave es partida, fila y columna.
 *
 * @param jugadorId quién la descubrió; null si nadie
 */
public record FilaCelda(int partidaId, int fila, int columna, boolean mina,
                        int minasCercanas, boolean descubierta, Integer jugadorId) {
}
