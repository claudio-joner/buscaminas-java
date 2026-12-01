package com.buscaminas.juego;

/** Resultado de intentar descubrir una celda. */
public enum ResultadoJugada {
    /** Posición fuera del tablero o celda ya descubierta: la jugada no cuenta. */
    INVALIDA,
    /** Se descubrió una celda sin mina. */
    SEGURA,
    /** Se descubrió una mina. */
    MINA
}
