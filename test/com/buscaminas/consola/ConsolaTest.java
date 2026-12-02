package com.buscaminas.consola;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/** T-005 y T-006: lectura de números por consola. */
class ConsolaTest {

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;

    @BeforeEach
    void preparar() {
        entradaOriginal = System.in;
        salidaOriginal = System.out;
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurar() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    @Test
    void leeNumerosEnLineasSeparadasOEnLaMisma() {
        teclear("1\n2 3\n-4\n");

        assertEquals(1, Consola.leerEntero());
        assertEquals(2, Consola.leerEntero());
        assertEquals(3, Consola.leerEntero());
        assertEquals(-4, Consola.leerEntero());
        assertEquals(0, avisos());
    }

    @Test
    void elTextoSeRechazaYSeVuelveALeer() {
        teclear("abc\n5\n");

        assertEquals(5, Consola.leerEntero());
        assertEquals(1, avisos());
    }

    @Test
    void unaLineaInvalidaSeDescartaEnteraConUnSoloAviso() {
        teclear("1\nuno dos 3\n2.5\n99999999999\n\n7\n");

        assertEquals(1, Consola.leerEntero());
        assertEquals(7, Consola.leerEntero());
        assertEquals(3, avisos());
    }

    @Test
    void despuesDeUnNumeroSeLeeLaLineaSiguiente() {
        teclear("2\n  Ana María  \n\n3\n");

        assertEquals(2, Consola.leerEntero());
        assertEquals("Ana María", Consola.leerLinea());
        assertEquals("", Consola.leerLinea());
        assertEquals(3, Consola.leerEntero());
    }

    @Test
    void siLaEntradaSeTerminaLanzaExcepcion() {
        teclear("abc");

        assertThrows(NoSuchElementException.class, Consola::leerEntero);
    }

    private static void teclear(String texto) {
        System.setIn(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }

    private long avisos() {
        return salida.toString(StandardCharsets.UTF_8).lines()
                .filter(l -> l.startsWith("Entrada inválida"))
                .count();
    }
}
