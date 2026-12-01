package com.buscaminas.juego;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Entrada que entrega una sola línea por lectura, como una consola interactiva. Es necesaria porque el juego usa
 * varios Scanner sobre System.in (T-006): con un flujo común, el primero se quedaría con toda la entrada.
 */
final class ConsolaSimulada extends InputStream {
    private final ByteArrayInputStream datos;

    private ConsolaSimulada(String texto) {
        datos = new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

    /** Reemplaza System.in por las líneas indicadas. Quien la usa debe restaurar System.in. */
    static void teclear(String... lineas) {
        System.setIn(new ConsolaSimulada(String.join("\n", lineas) + "\n"));
    }

    @Override
    public int read() {
        return datos.read();
    }

    @Override
    public int read(byte[] destino, int desde, int largo) {
        if (largo == 0) {
            return 0;
        }
        int leidos = 0;
        int b;
        while (leidos < largo && (b = datos.read()) != -1) {
            destino[desde + leidos++] = (byte) b;
            if (b == '\n') {
                break;
            }
        }
        return leidos == 0 ? -1 : leidos;
    }
}
