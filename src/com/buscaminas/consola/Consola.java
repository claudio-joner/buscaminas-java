package com.buscaminas.consola;

import java.io.InputStream;
import java.util.Scanner;

/**
 * Única lectura por consola del juego: todas las clases comparten el mismo Scanner sobre System.in.
 */
public final class Consola {
    private static InputStream origen;
    private static Scanner teclado;

    private Consola() {
    }

    /** Lee el siguiente número entero. */
    public static int leerEntero() {
        return teclado().nextInt();
    }

    private static Scanner teclado() {
        // Solo se crea otro Scanner si System.in se reemplazó (por ejemplo, en los tests).
        if (origen != System.in) {
            origen = System.in;
            teclado = new Scanner(origen);
        }
        return teclado;
    }
}
