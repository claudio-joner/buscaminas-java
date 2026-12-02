package com.buscaminas.juego;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/** Entrada de consola simulada: todas las líneas llegan en un mismo flujo, como al redirigir un archivo. */
final class ConsolaSimulada {

    private ConsolaSimulada() {
    }

    /** Reemplaza System.in por las líneas indicadas. Quien la usa debe restaurar System.in. */
    static void teclear(String... lineas) {
        String texto = String.join("\n", lineas) + "\n";
        System.setIn(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }
}
