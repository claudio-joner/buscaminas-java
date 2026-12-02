package com.buscaminas.menu;

import com.buscaminas.RespaldoDePartidas;
import com.buscaminas.jugadores.ColorJugador;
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
        ejecutar("1", "1", "8", "Ana", "1", "3", "2", "3", "3");

        assertTrue(texto().contains("MENU PARTIDA"));
        assertTrue(texto().contains("Saliendo de partida"));
        assertTrue(texto().contains("Adios"));
    }

    @Test
    void multijugadorPideLaCantidadYAbreElTablero() {
        // Nueva partida, multijugador, jugador vs jugador, 2 jugadores, salir de la partida y volver.
        ejecutar("1", "2", "1", "2", "8", "Ana", "1", "Luis", "1", "3", "2", "3", "3", "3");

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
        ejecutar("1", "2", "2", "8", "Ana", "1", "3", "2", "3", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (Ana)"));
        assertTrue(texto().contains("Saliendo de partida"));
        assertTrue(texto().contains("Adios"));
    }

    // ---- T-028: nombres ----

    @Test
    void elTurnoMuestraElNombreElegido() {
        ejecutar("1", "1", "8", "María José", "1", "3", "2", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (María José)"));
    }

    @Test
    void unNombreVacioQuedaComoJugadorN() {
        ejecutar("1", "1", "8", "", "1", "3", "2", "3", "3");

        assertTrue(texto().contains("Turno del jugador 1 (Jugador 1)"));
    }

    @Test
    void losNombresRepetidosOReservadosSeRechazan() {
        // El segundo jugador intenta repetir el nombre del primero y usar el de la CPU.
        ejecutar("1", "2", "1", "2", "8", "Ana", "1", "ana", "cpu", "Luis", "1", "3", "2", "3", "3", "3");

        assertEquals(2, texto().lines().filter("Ese nombre ya está en uso."::equals).count());
        assertTrue(texto().contains("Turno del jugador 1 (Ana)"));
    }

    @Test
    void unNombreLargoSeRecorta() {
        ejecutar("1", "1", "8", "abcdefghijklmnopqrst", "1", "3", "2", "3", "3");

        assertTrue(texto().contains("(abcdefghijklmno)"));
    }

    // ---- T-029: colores ----

    @Test
    void cadaJugadorQuedaConElColorQueElige() {
        // Ana elige el segundo color (verde).
        ejecutar("1", "1", "8", "Ana", "2", "3", "2", "3", "3");

        assertTrue(salidaConColores().contains("(" + ColorJugador.VERDE.pintar("Ana") + ")"));
    }

    @Test
    void unColorElegidoYaNoSeOfreceAlSiguiente() {
        // Los dos eligen la primera opción: para Luis ya es el segundo color.
        ejecutar("1", "2", "1", "2", "8", "Ana", "1", "Luis", "1", "3", "2", "3", "3", "3");

        assertTrue(salidaConColores().contains(ColorJugador.ROJO.pintar("Ana")));
        assertTrue(salidaConColores().contains(ColorJugador.VERDE.pintar("Luis")));
    }

    @Test
    void unColorInexistenteSeVuelveAPedir() {
        ejecutar("1", "1", "8", "Ana", "9", "1", "3", "2", "3", "3");

        assertEquals(2, texto().lines().filter("Color de Ana:"::equals).count());
    }

    @Test
    void laCpuRecibeUnColorQueNoElegisteVos() {
        ejecutar("1", "2", "2", "8", "Ana", "1", "3", "2", "3", "3", "3");

        assertTrue(salidaConColores().contains(ColorJugador.VERDE.pintar("CPU")));
    }

    @Test
    void noPuedeHaberMasJugadoresQueColores() {
        ejecutar("1", "2", "1", "7", "3", "3", "3");

        assertTrue(texto().contains("como máximo 6 jugadores"));
        assertFalse(texto().contains("MENU PARTIDA"));
    }

    // ---- T-030: tamaño del tablero ----

    @Test
    void sePuedeElegirElTamanoDelTablero() {
        // Tablero de 12: columnas hasta la 11.
        ejecutar("1", "1", "12", "Ana", "1", "3", "2", "3", "3");

        assertTrue(texto().contains(" 9 10 11"));
        assertTrue(texto().contains("11 |  - "));
    }

    @Test
    void unTamanoFueraDeRangoSeVuelveAPedir() {
        ejecutar("1", "1", "4", "21", "5", "Ana", "1", "3", "2", "3", "3");

        assertEquals(2, texto().lines().filter("Tamaño inválido."::equals).count());
        assertTrue(texto().contains(" 4 |  - "));
        assertFalse(texto().contains(" 5 |  - "));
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

    /** La salida sin las secuencias de color. */
    private String texto() {
        return salidaConColores().replaceAll("\u001B\\[[0-9;]*m", "");
    }

    private String salidaConColores() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
