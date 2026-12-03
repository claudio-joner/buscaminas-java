package com.buscaminas.juego;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class TableroTest {

    // ---- T-015: construcción ----

    @Test
    void tableroTiene8x8Celdas() {
        Celda[][] celdas = TableroTestUtil.celdas(new Tablero());

        assertEquals(8, celdas.length);
        for (Celda[] fila : celdas) {
            assertEquals(8, fila.length);
        }
    }

    @RepeatedTest(20)
    void tableroTieneExactamente10Minas() {
        assertEquals(10, TableroTestUtil.contarMinas(TableroTestUtil.conMinasAlAzar()));
    }

    @RepeatedTest(20)
    void minasCercanasCoincideConLasMinasVecinas() {
        Celda[][] celdas = TableroTestUtil.celdas(TableroTestUtil.conMinasAlAzar());

        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                assertEquals(vecinasConMina(celdas, f, c), celdas[f][c].getMinasCercanas(),
                        "celda (" + f + "," + c + ")");
            }
        }
    }

    @Test
    void minasCercanasEnEsquinasYBordes() {
        // Minas en (0,1), (1,0) y (7,6)
        Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 1}, new int[]{1, 0}, new int[]{7, 6});
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        assertEquals(2, celdas[0][0].getMinasCercanas()); // esquina superior izquierda
        assertEquals(1, celdas[7][7].getMinasCercanas()); // esquina inferior derecha
        assertEquals(1, celdas[6][7].getMinasCercanas()); // borde derecho
        assertEquals(1, celdas[7][5].getMinasCercanas()); // borde inferior
        assertEquals(0, celdas[0][7].getMinasCercanas()); // esquina superior derecha
    }

    private static int vecinasConMina(Celda[][] celdas, int fila, int columna) {
        int cantidad = 0;
        for (int i = fila - 1; i <= fila + 1; i++) {
            for (int j = columna - 1; j <= columna + 1; j++) {
                boolean dentro = i >= 0 && i < celdas.length && j >= 0 && j < celdas[0].length;
                if (dentro && !(i == fila && j == columna) && celdas[i][j].tieneMina()) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    // ---- T-011: las minas se colocan en la primera jugada ----

    @Test
    void unTableroNuevoTodaviaNoTieneMinas() {
        assertEquals(0, TableroTestUtil.contarMinas(new Tablero()));
    }

    @RepeatedTest(200)
    void laPrimeraJugadaNuncaEsUnaMina() {
        Tablero tablero = new Tablero();

        assertEquals(ResultadoJugada.SEGURA, tablero.descubrirCelda(3, 4));
        assertEquals(10, TableroTestUtil.contarMinas(tablero));
    }

    @Test
    void unaPosicionInvalidaNoColocaLasMinas() {
        Tablero tablero = new Tablero();

        tablero.descubrirCelda(8, 8);

        assertEquals(0, TableroTestUtil.contarMinas(tablero));
    }

    @Test
    void lasJugadasSiguientesNoVuelvenAColocarMinas() {
        Tablero tablero = TableroTestUtil.conMinasAlAzar();
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                tablero.descubrirCelda(f, c);
            }
        }

        assertSame(celdas, TableroTestUtil.celdas(tablero));
        assertEquals(10, TableroTestUtil.contarMinas(tablero));
    }

    // ---- T-030: tamaño configurable ----

    @ParameterizedTest
    @CsvSource({"5, 4", "8, 10", "10, 15", "15, 34", "20, 60"})
    void cadaTamanoTieneAlMenosEl15PorCientoDeMinas(int tamano, int minas) {
        Tablero tablero = new Tablero(tamano);

        tablero.descubrirCelda(tamano - 1, tamano - 1);

        assertEquals(tamano, tablero.getTamano());
        assertEquals(tamano, TableroTestUtil.celdas(tablero)[0].length);
        assertEquals(minas, TableroTestUtil.contarMinas(tablero));
        assertTrue(minas * 100 >= tamano * tamano * 15);
    }

    @ParameterizedTest
    @CsvSource({"5", "20"})
    void seGanaAlDescubrirTodoLoQueNoEsMina(int tamano) {
        Tablero tablero = new Tablero(tamano);
        tablero.descubrirCelda(0, 0);

        descubrirSinMina(TableroTestUtil.celdas(tablero));

        assertTrue(tablero.ganoJugador());
        assertTrue(tablero.posicionValida(tamano - 1, tamano - 1));
        assertFalse(tablero.posicionValida(tamano, 0));
    }

    @Test
    void noSePuedeCrearUnTableroFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> new Tablero(4));
        assertThrows(IllegalArgumentException.class, () -> new Tablero(21));
    }

    // ---- T-016: posicionValida ----

    @Test
    void posicionValidaAceptaLosLimites0Y7() {
        Tablero tablero = new Tablero();

        assertTrue(tablero.posicionValida(0, 0));
        assertTrue(tablero.posicionValida(0, 7));
        assertTrue(tablero.posicionValida(7, 0));
        assertTrue(tablero.posicionValida(7, 7));
    }

    @Test
    void posicionValidaRechazaNegativos() {
        Tablero tablero = new Tablero();

        assertFalse(tablero.posicionValida(-1, 0));
        assertFalse(tablero.posicionValida(0, -1));
        assertFalse(tablero.posicionValida(-1, -1));
    }

    @Test
    void posicionValidaRechazaFueraDeRango() {
        Tablero tablero = new Tablero();

        assertFalse(tablero.posicionValida(8, 0));
        assertFalse(tablero.posicionValida(0, 8));
        assertFalse(tablero.posicionValida(8, 8));
        assertFalse(tablero.posicionValida(100, 100));
    }

    // ---- T-018: abrirCeros ----

    @Test
    void abrirCerosExpandePorCeldasConCeroYSeDetieneEnNumeros() {
        // Mina única en (0,0): todo es 0 salvo (0,1), (1,0) y (1,1), que valen 1
        Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        tablero.abrirCeros(7, 7);

        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                boolean esLaMina = f == 0 && c == 0;
                assertEquals(!esLaMina, celdas[f][c].estaDescubierta(), "celda (" + f + "," + c + ")");
            }
        }
    }

    @Test
    void abrirCerosEnCeldaConNumeroSoloDescubreEsaCelda() {
        Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        tablero.abrirCeros(1, 1); // vale 1

        assertTrue(celdas[1][1].estaDescubierta());
        assertFalse(celdas[2][2].estaDescubierta());
        assertFalse(celdas[0][1].estaDescubierta());
    }

    @Test
    void abrirCerosNoDesbordaLosBordesDesdeUnaEsquina() {
        Tablero tablero = TableroTestUtil.conMinas(new int[]{7, 7});

        assertDoesNotThrow(() -> tablero.abrirCeros(0, 0));
        assertTrue(TableroTestUtil.celdas(tablero)[0][0].estaDescubierta());
    }

    @Test
    void abrirCerosConPosicionInvalidaNoHaceNada() {
        Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});

        assertDoesNotThrow(() -> tablero.abrirCeros(-1, 3));
        assertDoesNotThrow(() -> tablero.abrirCeros(8, 8));
        for (Celda[] fila : TableroTestUtil.celdas(tablero)) {
            for (Celda celda : fila) {
                assertFalse(celda.estaDescubierta());
            }
        }
    }

    // ---- T-019: ganoJugador y revelarMinas ----

    @Test
    void ganoJugadorEsFalsoAlInicio() {
        assertFalse(new Tablero().ganoJugador());
    }

    @Test
    void ganoJugadorEsFalsoConUnaCeldaSinMinaPendiente() {
        Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        descubrirSinMina(celdas);
        celdas[7][7] = new Celda(); // celda sin descubrir

        assertFalse(tablero.ganoJugador());
    }

    @Test
    void ganoJugadorEsVerdaderoAlDescubrirTodasLasCeldasSinMina() {
        Tablero tablero = TableroTestUtil.conMinasAlAzar();

        descubrirSinMina(TableroTestUtil.celdas(tablero));

        assertTrue(tablero.ganoJugador());
    }

    @Test
    void descubrirSoloMinasNoCuentaParaLaVictoria() {
        Tablero tablero = TableroTestUtil.conMinasAlAzar();

        tablero.revelarMinas();

        assertFalse(tablero.ganoJugador());
    }

    @Test
    void revelarMinasDescubreTodasLasMinasYSoloEsas() {
        Tablero tablero = TableroTestUtil.conMinasAlAzar();
        Celda[][] celdas = TableroTestUtil.celdas(tablero);

        // La primera jugada ya descubrió celdas sin mina: se compara solo lo que cambia al revelar.
        boolean[][] antes = new boolean[Tablero.FILAS][Tablero.COLUMNAS];
        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                antes[f][c] = celdas[f][c].estaDescubierta();
            }
        }

        tablero.revelarMinas();

        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                assertEquals(antes[f][c] || celdas[f][c].tieneMina(), celdas[f][c].estaDescubierta());
            }
        }
    }

    private static void descubrirSinMina(Celda[][] celdas) {
        for (Celda[] fila : celdas) {
            for (Celda celda : fila) {
                if (!celda.tieneMina()) {
                    celda.descubrir();
                }
            }
        }
    }
}
