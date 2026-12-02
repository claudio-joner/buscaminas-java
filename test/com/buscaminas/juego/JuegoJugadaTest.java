package com.buscaminas.juego;

import com.buscaminas.RespaldoDePartidas;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.buscaminas.juego.ConsolaSimulada.teclear;
import static org.junit.jupiter.api.Assertions.*;

/** Efecto de cada jugada sobre el turno, con la entrada de consola simulada. */
@ExtendWith(RespaldoDePartidas.class)
class JuegoJugadaTest {

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;
    private Juego juego;

    @BeforeEach
    void preparar() {
        entradaOriginal = System.in;
        salidaOriginal = System.out;
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));

        // 10 minas conocidas: toda la fila 0, más (7,0) y (7,1).
        Tablero tablero = TableroTestUtil.conMinas(
                new int[]{0, 0}, new int[]{0, 1}, new int[]{0, 2}, new int[]{0, 3}, new int[]{0, 4},
                new int[]{0, 5}, new int[]{0, 6}, new int[]{0, 7}, new int[]{7, 0}, new int[]{7, 1});
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(new JugadorHumano("Ana"));
        jugadores.add(new JugadorHumano("Luis"));
        juego = new Juego(tablero, jugadores);
    }

    @AfterEach
    void restaurar() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    @Test
    void unaCeldaYaDescubiertaNoConsumeElTurno() {
        // El jugador 1 abre (1,3); el 2 repite esa celda y después abre (1,4).
        teclear("1", "1", "3", "1", "1", "3", "1", "1", "4", "3", "2");
        juego.iniciar();

        assertTrue(texto().contains("Esta celda ya fue descubierta."));
        assertEquals(List.of("1", "2", "2", "1"), turnosMostrados());
        assertEquals(0, juego.getIndiceTurnoActual());
    }

    @Test
    void unaPosicionFueraDelTableroNoConsumeElTurno() {
        teclear("1", "8", "0", "3", "2");
        juego.iniciar();

        assertTrue(texto().contains("Fila o columna invalida"));
        assertEquals(List.of("1", "1"), turnosMostrados());
        assertEquals(0, juego.getIndiceTurnoActual());
    }

    @Test
    void descubrirUnaMinaTerminaLaPartidaSinCambiarElTurno() {
        teclear("1", "0", "0");
        juego.iniciar();

        assertTrue(texto().contains("PERDISTE"));
        assertFalse(juego.getJugando());
        assertEquals(0, juego.getIndiceTurnoActual());
    }

    // ---- T-004: celdas descubiertas por jugador ----

    @Test
    void cadaJugadorSumaLasCeldasQueAbre() {
        // (1,3) y (1,4) tienen número: cada una abre solo esa celda.
        teclear("1", "1", "3", "1", "1", "4", "1", "1", "5", "3", "2");
        juego.iniciar();

        assertEquals(2, celdasDe(0));
        assertEquals(1, celdasDe(1));
    }

    @Test
    void lasCeldasAbiertasEnCadenaSeSumanAlJugadorQueJugo() {
        // (4,4) vale 0 y abre en cadena las 54 celdas sin mina, con lo que gana.
        teclear("1", "4", "4");
        juego.iniciar();

        assertTrue(texto().contains("GANASTE"));
        assertEquals(54, celdasDe(0));
        assertEquals(0, celdasDe(1));
    }

    @Test
    void unaCadenaNoVuelveAContarCeldasYaAbiertas() {
        // El jugador 1 abre (1,3); la cadena del 2 abre las 53 restantes.
        teclear("1", "1", "3", "1", "4", "4");
        juego.iniciar();

        assertEquals(1, celdasDe(0));
        assertEquals(53, celdasDe(1));
    }

    @Test
    void unaJugadaInvalidaNoSumaCeldas() {
        // El jugador 2 repite la celda del 1 y después elige una fuera del tablero.
        teclear("1", "1", "3", "1", "1", "3", "1", "8", "0", "3", "2");
        juego.iniciar();

        assertEquals(1, celdasDe(0));
        assertEquals(0, celdasDe(1));
    }

    @Test
    void descubrirUnaMinaNoSumaCeldas() {
        teclear("1", "0", "0");
        juego.iniciar();

        assertEquals(0, celdasDe(0));
        assertEquals(0, celdasDe(1));
    }

    private int celdasDe(int indice) {
        return juego.getJugadores().get(indice).getCeldasDescubiertas();
    }

    /** Números de jugador de cada mensaje "Turno del jugador N", en orden de aparición. */
    private List<String> turnosMostrados() {
        return Pattern.compile("Turno del jugador (\\d+)").matcher(texto())
                .results()
                .map(r -> r.group(1))
                .toList();
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
