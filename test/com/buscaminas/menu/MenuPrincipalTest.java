package com.buscaminas.menu;

import com.buscaminas.RespaldoDePartidas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** T-023: opciones de los menús. */
@ExtendWith(RespaldoDePartidas.class)
class MenuPrincipalTest {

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
    void salirTerminaElPrograma() {
        ejecutar("3");

        assertTrue(texto().contains("Adios"));
    }

    @Test
    void unaOpcionInexistenteSeRechazaYElMenuSigue() {
        ejecutar("9", "3");

        assertTrue(texto().contains("Opción invalida."));
        assertTrue(texto().contains("Adios"));
    }

    @Test
    void sinArchivosNoSePuedeRecuperar() {
        ejecutar("2", "3");

        assertTrue(texto().contains("No se pudo recuperar la partida."));
    }

    @Test
    void nuevaPartidaDeUnJugadorAbreElTablero() {
        // Nueva partida, un jugador, salir de la partida, volver y salir.
        ejecutar("1", "1", "Ana", "3", "2", "3", "3");

        assertTrue(texto().contains("MENU PARTIDA"));
        assertTrue(texto().contains("Saliendo de partida"));
        assertTrue(texto().contains("Adios"));
    }

    @Test
    void multijugadorPideLaCantidadYAbreElTablero() {
        // Nueva partida, multijugador, jugador vs jugador, 2 jugadores, salir de la partida y volver.
        ejecutar("1", "2", "1", "2", "Ana", "Luis", "3", "2", "3", "3", "3");

        assertTrue(texto().contains("Cantidad de jugadores"));
        assertTrue(texto().contains("Turno del jugador 1"));
        assertTrue(texto().contains("Adios"));
    }

    @Test
    void multijugadorExigeAlMenosDosJugadores() {
        ejecutar("1", "2", "1", "1", "3", "3", "3");

        assertTrue(texto().contains("Debe haber al menos 2 jugadores."));
        assertFalse(texto().contains("MENU PARTIDA"));
    }

    @Test
    void jugadorContraCpuAbreElTablero() {
        // Nueva partida, multijugador, contra la CPU, salir sin guardar y volver.
        ejecutar("1", "2", "2", "Ana", "3", "2", "3", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (Ana)"));
        assertTrue(texto().contains("Saliendo de partida"));
        assertTrue(texto().contains("Adios"));
    }

    // ---- T-028: nombres ----

    @Test
    void elTurnoMuestraElNombreElegido() {
        ejecutar("1", "1", "María José", "3", "2", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (María José)"));
    }

    @Test
    void unNombreVacioQuedaComoJugadorN() {
        ejecutar("1", "1", "", "3", "2", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (Jugador 1)"));
    }

    @Test
    void losNombresRepetidosOReservadosSeRechazan() {
        // El segundo jugador intenta repetir el nombre del primero y usar el de la CPU.
        ejecutar("1", "2", "1", "2", "Ana", "ana", "cpu", "Luis", "3", "2", "3", "3", "3");

        assertEquals(2, texto().lines().filter("Ese nombre ya está en uso."::equals).count());
        assertTrue(texto().contains("Turno del jugador 1 (Ana)"));
    }

    @Test
    void unNombreLargoSeRecorta() {
        ejecutar("1", "1", "abcdefghijklmnopqrst", "3", "2", "3", "3");

        assertTrue(texto().contains("(abcdefghijklmno)"));
    }

    @Test
    void losSubmenusRechazanOpcionesInexistentes() {
        ejecutar("1", "9", "2", "9", "3", "3", "3");

        assertEquals(2, texto().lines().filter("Opción inválida"::equals).count());
        assertTrue(texto().contains("Adios"));
    }

    private static void ejecutar(String... lineas) {
        String entrada = String.join("\n", lineas) + "\n";
        System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
        new MenuPrincipal().iniciar();
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
