package com.buscaminas.juego;

/** Lo que un jugador puede saber del tablero: qué celdas están abiertas y sus números, nunca dónde hay minas. */
public interface VistaTablero {
    int filas();

    int columnas();

    boolean estaDescubierta(int fila, int columna);

    /**
     * @return cantidad de minas vecinas de una celda descubierta.
     * @throws IllegalStateException si la celda está tapada.
     */
    int minasCercanas(int fila, int columna);
}
