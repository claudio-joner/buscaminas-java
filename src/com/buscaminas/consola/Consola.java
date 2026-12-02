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

    /**
     * Lee el siguiente número entero. Si se escribe otra cosa, avisa, descarta el resto de la línea
     * y sigue esperando.
     *
     * @throws java.util.NoSuchElementException si la entrada se terminó.
     */
    public static int leerEntero() {
        Scanner entrada = teclado();
        while (!entrada.hasNextInt()) {
            entrada.next();
            if (entrada.hasNextLine()) {
                entrada.nextLine();
            }
            System.out.println("Entrada inválida, escribe un número.");
        }
        return entrada.nextInt();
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
