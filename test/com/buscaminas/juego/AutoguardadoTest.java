package com.buscaminas.juego;

import com.buscaminas.RespaldoDePartidas;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.menu.MenuPrincipal;
import com.buscaminas.persistencia.GestorPartidas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static com.buscaminas.juego.ConsolaSimulada.teclear;
import static org.junit.jupiter.api.Assertions.*;

/** T-026: autoguardado después de cada jugada válida, con la entrada de consola simulada. */
@ExtendWith(RespaldoDePartidas.class)
class AutoguardadoTest {

    private final GestorPartidas gestor = new GestorPartidas();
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
    void siSeCortaElProgramaLasJugadasQuedanAutoguardadas() {
        // Dos jugadas y la entrada se termina sin guardar ni salir, como al cerrar la consola.
        teclear("1", "1", "3", "1", "1", "4");
        Juego juego = nuevaPartida();
        assertThrows(NoSuchElementException.class, juego::iniciar);

        Juego recuperado = gestor.recuperarAutoguardado();

        assertNotNull(recuperado);
        assertTrue(celda(recuperado, 1, 3).estaDescubierta());
        assertTrue(celda(recuperado, 1, 4).estaDescubierta());
        assertEquals(0, recuperado.getIndiceTurnoActual());
        assertEquals(1, recuperado.getJugadores().get(0).getCeldasDescubiertas());
        assertEquals(1, recuperado.getJugadores().get(1).getCeldasDescubiertas());
        assertFalse(Files.exists(Path.of("autoguardado.dat.tmp")));
    }

    @Test
    void elAutoguardadoDejaElTurnoDelSiguienteJugador() {
        teclear("1", "1", "3", "3", "2");
        nuevaPartida().iniciar();

        assertEquals(1, gestor.recuperarAutoguardado().getIndiceTurnoActual());
    }

    @Test
    void sinUnaJugadaValidaNoSeAutoguarda() {
        // Posición fuera del tablero y salir.
        teclear("1", "8", "0", "3", "2");
        nuevaPartida().iniciar();

        assertFalse(gestor.existeAutoguardado());
    }

    @Test
    void elAutoguardadoNoPisaLaPartidaGuardada() {
        // Una jugada, guardar, otra jugada y salir.
        teclear("1", "1", "3", "2", "1", "1", "4", "3", "2");
        nuevaPartida().iniciar();

        assertFalse(celda(gestor.recuperar(), 1, 4).estaDescubierta());
        assertTrue(celda(gestor.recuperarAutoguardado(), 1, 4).estaDescubierta());
    }

    @Test
    void alPerderSeBorraElAutoguardado() {
        teclear("1", "1", "3", "1", "0", "0");
        nuevaPartida().iniciar();

        assertTrue(texto().contains("PERDISTE"));
        assertFalse(gestor.existeAutoguardado());
    }

    @Test
    void alGanarSeBorraElAutoguardado() {
        // (1,3) abre una celda y (4,4) abre en cadena todas las demás.
        teclear("1", "1", "3", "1", "4", "4");
        nuevaPartida().iniciar();

        assertTrue(texto().contains("GANASTE"));
        assertFalse(gestor.existeAutoguardado());
    }

    @Test
    void perderUnaPartidaRecuperadaDelAutoguardadoLoBorra() {
        gestor.autoguardar(nuevaPartida());

        teclear("1", "0", "0");
        gestor.recuperarAutoguardado().iniciar();

        assertFalse(gestor.existeAutoguardado());
    }

    @Test
    void perderEnLaPrimeraJugadaNoBorraElAutoguardadoDeOtraPartida() {
        gestor.autoguardar(nuevaPartida());

        teclear("1", "0", "0");
        nuevaPartida().iniciar();

        assertTrue(gestor.existeAutoguardado());
    }

    @Test
    void elMenuRecuperaElAutoguardadoSiNoHayPartidaGuardada() {
        teclear("1", "1", "3", "3", "2");
        nuevaPartida().iniciar();
        salida.reset();

        // Recuperar, salir de la partida y del programa.
        teclear("2", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Turno del jugador 2"));
        assertFalse(texto().contains("RECUPERAR PARTIDA"));
    }

    @Test
    void elMenuPermiteElegirElAutoguardado() {
        guardarYSeguirJugando();

        // Recuperar el autoguardado: ya van dos jugadas, así que sigue el jugador 1.
        teclear("2", "2", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("RECUPERAR PARTIDA"));
        assertTrue(texto().contains("Turno del jugador 1"));
        assertFalse(texto().contains("Turno del jugador 2"));
    }

    @Test
    void elMenuPermiteElegirLaPartidaGuardada() {
        guardarYSeguirJugando();

        // Recuperar la partida guardada: solo tiene la primera jugada, así que sigue el jugador 2.
        teclear("2", "1", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Turno del jugador 2"));
        assertFalse(texto().contains("Turno del jugador 1"));
    }

    @Test
    void sePuedeVolverSinRecuperarNada() {
        guardarYSeguirJugando();

        // Recuperar, opción inexistente, volver y salir del programa.
        teclear("2", "9", "3", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Opción inválida"));
        assertFalse(texto().contains("MENU PARTIDA"));
        assertTrue(texto().contains("Adios"));
    }

    /** Deja una partida guardada tras la primera jugada y un autoguardado con dos. */
    private void guardarYSeguirJugando() {
        teclear("1", "1", "3", "2", "1", "1", "4", "3", "2");
        nuevaPartida().iniciar();
        salida.reset();
    }

    /** Partida de Ana y Luis con 10 minas conocidas: toda la fila 0, más (7,0) y (7,1). */
    private static Juego nuevaPartida() {
        Tablero tablero = TableroTestUtil.conMinas(
                new int[]{0, 0}, new int[]{0, 1}, new int[]{0, 2}, new int[]{0, 3}, new int[]{0, 4},
                new int[]{0, 5}, new int[]{0, 6}, new int[]{0, 7}, new int[]{7, 0}, new int[]{7, 1});
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(new JugadorHumano("Ana"));
        jugadores.add(new JugadorHumano("Luis"));
        return new Juego(tablero, jugadores);
    }

    private static Celda celda(Juego juego, int fila, int columna) {
        return TableroTestUtil.celdas(juego.getTablero())[fila][columna];
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
