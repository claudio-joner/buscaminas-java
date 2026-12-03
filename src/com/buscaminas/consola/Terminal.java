package com.buscaminas.consola;

import java.io.IOException;

/** Prepara la terminal donde corre el juego. */
public final class Terminal {

    private Terminal() {
    }

    /**
     * Activa los colores ANSI si hace falta.
     *
     * @return false si la terminal no puede mostrarlos.
     */
    public static boolean prepararColores() {
        if ("dumb".equals(System.getenv("TERM"))) {
            return false;
        }
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        // Sin consola (IDE o salida redirigida) no hay nada que activar.
        if (!windows || System.console() == null) {
            return true;
        }
        return activarEnWindows();
    }

    /**
     * La consola clásica de Windows muestra los códigos ANSI como texto hasta que se activa su
     * interpretación. Java 21 no tiene una API para eso, pero ejecutar cmd sobre la misma consola la deja activada.
     */
    private static boolean activarEnWindows() {
        try {
            return new ProcessBuilder("cmd", "/c", "").inheritIO().start().waitFor() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
