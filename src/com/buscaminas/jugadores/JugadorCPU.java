package com.buscaminas.jugadores;

import com.buscaminas.juego.VistaTablero;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * CPU de nivel Normal: deduce celdas seguras y minas a partir de cada número y, si no puede,
 * elige al azar entre las celdas tapadas que no sabe que son mina.
 */
public class JugadorCPU extends Jugador {
    private static final long serialVersionUID = 1L;

    private transient Random azar;

    public JugadorCPU(String nombre){
        super(nombre);
    }

    public JugadorCPU(String nombre, Random azar){
        super(nombre);
        this.azar = azar;
    }

    @Override
    public int[] elegirCelda(VistaTablero tablero) {
        boolean[][] minas = new boolean[tablero.filas()][tablero.columnas()];
        boolean[][] seguras = new boolean[tablero.filas()][tablero.columnas()];
        deducir(tablero, minas, seguras);

        List<int[]> candidatas = new ArrayList<>();
        List<int[]> desconocidas = new ArrayList<>();
        for (int f = 0; f < tablero.filas(); f++) {
            for (int c = 0; c < tablero.columnas(); c++) {
                if (seguras[f][c]) {
                    candidatas.add(new int[]{f, c});
                } else if (!tablero.estaDescubierta(f, c) && !minas[f][c]) {
                    desconocidas.add(new int[]{f, c});
                }
            }
        }
        if (candidatas.isEmpty()) {
            candidatas = desconocidas;
        }

        if (azar == null) {
            azar = new Random();
        }
        return candidatas.get(azar.nextInt(candidatas.size()));
    }

    /** Repite las dos reglas sobre cada número hasta que no se aprende nada nuevo. */
    private void deducir(VistaTablero tablero, boolean[][] minas, boolean[][] seguras) {
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            for (int f = 0; f < tablero.filas(); f++) {
                for (int c = 0; c < tablero.columnas(); c++) {
                    if (tablero.estaDescubierta(f, c)) {
                        cambio |= analizar(tablero, f, c, minas, seguras);
                    }
                }
            }
        }
    }

    /** @return true si el número de esta celda permitió saber algo de sus vecinas. */
    private boolean analizar(VistaTablero tablero, int fila, int columna, boolean[][] minas, boolean[][] seguras) {
        int minasConocidas = 0;
        List<int[]> sinSaber = new ArrayList<>();
        for (int f = Math.max(0, fila - 1); f <= Math.min(tablero.filas() - 1, fila + 1); f++) {
            for (int c = Math.max(0, columna - 1); c <= Math.min(tablero.columnas() - 1, columna + 1); c++) {
                if (tablero.estaDescubierta(f, c) || seguras[f][c]) {
                    continue;
                }
                if (minas[f][c]) {
                    minasConocidas++;
                } else {
                    sinSaber.add(new int[]{f, c});
                }
            }
        }
        if (sinSaber.isEmpty()) {
            return false;
        }

        int faltan = tablero.minasCercanas(fila, columna) - minasConocidas;
        // Ya están todas sus minas: el resto es seguro. Faltan tantas como quedan: todas son minas.
        if (faltan != 0 && faltan != sinSaber.size()) {
            return false;
        }
        boolean[][] destino = faltan == 0 ? seguras : minas;
        for (int[] p : sinSaber) {
            destino[p[0]][p[1]] = true;
        }
        return true;
    }
}
