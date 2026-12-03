package com.buscaminas.consola;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Scanner;

/**
 * Única lectura por consola del juego: todas las clases comparten el mismo Scanner sobre System.in.
 */
public final class Consola {
    private static InputStream origen;
    private static Scanner teclado;
    /** Queda sin leer el resto de la línea del último número. */
    private static boolean restoPendiente;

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
        int numero = entrada.nextInt();
        restoPendiente = true;
        return numero;
    }

    /**
     * Lee una línea de texto, sin los espacios de los extremos. Puede quedar vacía.
     *
     * @throws java.util.NoSuchElementException si la entrada se terminó.
     */
    public static String leerLinea() {
        Scanner entrada = teclado();
        if (restoPendiente) {
            restoPendiente = false;
            if (entrada.hasNextLine()) {
                entrada.nextLine();
            }
        }
        return entrada.nextLine().trim();
    }

    /**
     * En una terminal, lo tecleado llega en la codificación de la consola (en Windows suele ser 850),
     * que no es la que Java usa por defecto. Con la entrada redirigida o en un IDE se usa la de Java.
     */
    private static Charset codificacion() {
        String deConsola = System.getProperty("stdout.encoding");
        if (System.console() == null || deConsola == null) {
            return Charset.defaultCharset();
        }
        return Charset.forName(deConsola);
    }

    private static Scanner teclado() {
        // Solo se crea otro Scanner si System.in se reemplazó (por ejemplo, en los tests).
        if (origen != System.in) {
            origen = System.in;
            teclado = new Scanner(origen, codificacion());
            restoPendiente = false;
        }
        return teclado;
    }
}
