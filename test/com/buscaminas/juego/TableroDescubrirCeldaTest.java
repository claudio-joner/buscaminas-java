package com.buscaminas.juego;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** T-017: Tablero.descubrirCelda. */
class TableroDescubrirCeldaTest {

    // Mina única en (0,0): (0,1), (1,0) y (1,1) valen 1 y el resto 0.
    private final Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});
    private final Celda[][] celdas = TableroTestUtil.celdas(tablero);

    @Test
    void unaPosicionFueraDelTableroEsInvalidaYNoDescubreNada() {
        assertEquals(ResultadoJugada.INVALIDA, tablero.descubrirCelda(-1, 0));
        assertEquals(ResultadoJugada.INVALIDA, tablero.descubrirCelda(0, Tablero.COLUMNAS));
        assertEquals(0, tablero.contarCeldasDescubiertas());
    }

    @Test
    void unaCeldaYaDescubiertaEsInvalida() {
        tablero.descubrirCelda(1, 1);

        assertEquals(ResultadoJugada.INVALIDA, tablero.descubrirCelda(1, 1));
        assertEquals(1, tablero.contarCeldasDescubiertas());
    }

    @Test
    void unaCeldaConNumeroSoloSeDescubreElla() {
        assertEquals(ResultadoJugada.SEGURA, tablero.descubrirCelda(1, 1));

        assertTrue(celdas[1][1].estaDescubierta());
        assertEquals(1, tablero.contarCeldasDescubiertas());
    }

    @Test
    void unaCeldaConMinaDevuelveMina() {
        assertEquals(ResultadoJugada.MINA, tablero.descubrirCelda(0, 0));

        assertTrue(celdas[0][0].estaDescubierta());
        assertEquals(0, tablero.contarCeldasDescubiertas());
    }

    @Test
    void unaCeldaConCeroAbreLasVecinas() {
        assertEquals(ResultadoJugada.SEGURA, tablero.descubrirCelda(7, 7));

        assertTrue(celdas[6][6].estaDescubierta());
        assertEquals(Tablero.FILAS * Tablero.COLUMNAS - 1, tablero.contarCeldasDescubiertas());
        assertFalse(celdas[0][0].estaDescubierta());
    }
}
