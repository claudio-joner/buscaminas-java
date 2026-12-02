package com.buscaminas.jugadores;

import com.buscaminas.juego.VistaTablero;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** T-012: deducción de la CPU de nivel Normal. */
class JugadorCPUTest {

    @Test
    void marcaLaMinaDeducidaYNoLaElige() {
        // El 1 de (0,0) tiene una sola vecina tapada: (0,1) es mina y nunca se elige.
        VistaTablero vista = vista("1#",
                                   "11",
                                   "##");

        for (int semilla = 0; semilla < 50; semilla++) {
            assertEquals(2, elegir(vista, semilla)[0], "semilla " + semilla);
        }
    }

    @Test
    void eligeLaCeldaSeguraDeducida() {
        // El 1 de (0,0) solo toca (0,1) tapada: es mina. Entonces el 1 de (1,0) ya tiene la suya y (2,0) y (2,1)
        // son seguras. La columna 3 queda sin información.
        VistaTablero vista = vista("1#2#",
                                   "12##",
                                   "####");

        for (int semilla = 0; semilla < 50; semilla++) {
            int[] eleccion = elegir(vista, semilla);

            assertEquals(2, eleccion[0], "semilla " + semilla);
            assertTrue(eleccion[1] <= 1, "semilla " + semilla);
        }
    }

    @Test
    void sinInformacionEligeCualquierCeldaTapada() {
        VistaTablero vista = vista("##",
                                   "##");

        int[] eleccion = elegir(vista, 7);

        assertFalse(vista.estaDescubierta(eleccion[0], eleccion[1]));
    }

    private static int[] elegir(VistaTablero vista, int semilla) {
        return new JugadorCPU("CPU", new Random(semilla)).elegirCelda(vista);
    }

    /** '#' es una celda tapada; un dígito, una descubierta con ese número. */
    private static VistaTablero vista(String... filas) {
        return new VistaTablero() {
            @Override
            public int filas() {
                return filas.length;
            }

            @Override
            public int columnas() {
                return filas[0].length();
            }

            @Override
            public boolean estaDescubierta(int fila, int columna) {
                return filas[fila].charAt(columna) != '#';
            }

            @Override
            public int minasCercanas(int fila, int columna) {
                assertTrue(estaDescubierta(fila, columna), "la CPU miró una celda tapada");
                return filas[fila].charAt(columna) - '0';
            }
        };
    }
}
