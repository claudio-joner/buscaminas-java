package com.buscaminas.juego;

import com.buscaminas.Guardadas;
import com.buscaminas.AlmacenDePrueba;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.menu.MenuPrincipal;
import com.buscaminas.persistencia.GestorPartidas;
import com.buscaminas.persistencia.TipoPartida;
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
import java.util.NoSuchElementException;

import static com.buscaminas.juego.ConsolaSimulada.teclear;
import static org.junit.jupiter.api.Assertions.*;

/** T-026: autoguardado después de cada jugada válida, con la entrada de consola simulada. */
@ExtendWith(AlmacenDePrueba.class)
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

        Juego recuperado = Guardadas.autoguardado();

        assertNotNull(recuperado);
        assertTrue(celda(recuperado, 1, 3).estaDescubierta());
        assertTrue(celda(recuperado, 1, 4).estaDescubierta());
        assertEquals(0, recuperado.getIndiceTurnoActual());
        assertEquals(1, recuperado.getJugadores().get(0).getCeldasDescubiertas());
        assertEquals(1, recuperado.getJugadores().get(1).getCeldasDescubiertas());
    }

    @Test
    void elAutoguardadoDejaElTurnoDelSiguienteJugador() {
        teclear("1", "1", "3", "3", "2");
        nuevaPartida().iniciar();

        assertEquals(1, Guardadas.autoguardado().getIndiceTurnoActual());
    }

    @Test
    void sinUnaJugadaValidaNoSeAutoguarda() {
        // Posición fuera del tablero y salir.
        teclear("1", "8", "0", "3", "2");
        nuevaPartida().iniciar();

        assertFalse(Guardadas.hayAutoguardado());
    }

    @Test
    void elAutoguardadoNoPisaLaPartidaGuardada() {
        // Una jugada, guardar, otra jugada y salir.
        teclear("1", "1", "3", "2", "1", "1", "4", "3", "2");
        nuevaPartida().iniciar();

        assertFalse(celda(Guardadas.manual(), 1, 4).estaDescubierta());
        assertTrue(celda(Guardadas.autoguardado(), 1, 4).estaDescubierta());
    }

    @Test
    void alPerderSeBorraElAutoguardado() {
        teclear("1", "1", "3", "1", "0", "0");
        nuevaPartida().iniciar();

        assertTrue(texto().contains("PERDISTE"));
        assertFalse(Guardadas.hayAutoguardado());
    }

    @Test
    void alGanarSeBorraElAutoguardado() {
        // (1,3) abre una celda y (4,4) abre en cadena todas las demás.
        teclear("1", "1", "3", "1", "4", "4");
        nuevaPartida().iniciar();

        assertTrue(texto().contains("GANASTE"));
        assertFalse(Guardadas.hayAutoguardado());
    }

    @Test
    void perderUnaPartidaRecuperadaDelAutoguardadoLoBorra() {
        gestor.autoguardar(nuevaPartida());

        teclear("1", "0", "0");
        Guardadas.autoguardado().iniciar();

        assertFalse(Guardadas.hayAutoguardado());
    }

    @Test
    void perderEnLaPrimeraJugadaNoBorraElAutoguardadoDeOtraPartida() {
        gestor.autoguardar(nuevaPartida());

        teclear("1", "0", "0");
        nuevaPartida().iniciar();

        assertTrue(Guardadas.hayAutoguardado());
    }

    @Test
    void elMenuListaElAutoguardadoYLoRecupera() {
        teclear("1", "1", "3", "3", "2");
        nuevaPartida().iniciar();
        salida.reset();

        // Recuperar la primera de la lista, salir de la partida y del programa.
        teclear("2", "1", "1", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("1. Autoguardado | "));
        assertTrue(texto().contains(" | 8x8 | Ana, Luis"));
        assertTrue(texto().contains("Turno del jugador 2"));
    }

    @Test
    void elMenuPermiteElegirElAutoguardado() {
        guardarYSeguirJugando();

        // Recuperar el autoguardado: ya van dos jugadas, así que sigue el jugador 1.
        teclear("2", "1", "1", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("2. Guardada | "));
        assertTrue(texto().contains("Turno del jugador 1"));
        assertFalse(texto().contains("Turno del jugador 2"));
    }

    @Test
    void elMenuPermiteElegirLaPartidaGuardada() {
        guardarYSeguirJugando();

        // Recuperar la partida guardada: solo tiene la primera jugada, así que sigue el jugador 2.
        teclear("2", "2", "1", "3", "2", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Turno del jugador 2"));
        assertFalse(texto().contains("Turno del jugador 1"));
    }

    @Test
    void sePuedeVolverSinRecuperarNada() {
        guardarYSeguirJugando();

        // Recuperar, número inexistente, volver y salir del programa.
        teclear("2", "9", "0", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Opción inválida"));
        assertFalse(texto().contains("MENU PARTIDA"));
        assertTrue(texto().contains("Adios"));
    }

    // ---- T-081 y T-049: varias partidas ----

    @Test
    void cadaPartidaConservaSuGuardadaYSuAutoguardado() {
        guardarYSeguirJugando();
        guardarYSeguirJugando();

        assertEquals(2, Guardadas.cantidad(TipoPartida.MANUAL));
        assertEquals(2, Guardadas.cantidad(TipoPartida.AUTO));
    }

    @Test
    void volverAGuardarLaMismaPartidaLaReemplaza() {
        // Guardar, jugar, guardar otra vez y salir.
        teclear("2", "1", "1", "3", "2", "3", "2");
        nuevaPartida().iniciar();

        assertEquals(1, Guardadas.cantidad(TipoPartida.MANUAL));
        assertTrue(celda(Guardadas.manual(), 1, 3).estaDescubierta());
    }

    @Test
    void terminarUnaPartidaGuardadaBorraSoloSuAutoguardado() {
        guardarYSeguirJugando();
        guardarYSeguirJugando();

        // Perder en la partida guardada más reciente.
        teclear("1", "0", "0");
        Guardadas.manual().iniciar();

        assertEquals(1, Guardadas.cantidad(TipoPartida.AUTO));
        assertEquals(2, Guardadas.cantidad(TipoPartida.MANUAL));
    }

    @Test
    void sePuedeBorrarUnaPartidaDesdeElMenu() {
        guardarYSeguirJugando();

        // Elegir la segunda (la guardada), borrarla y confirmar; volver y salir.
        teclear("2", "2", "2", "1", "0", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("Partida borrada."));
        assertFalse(Guardadas.hayManual());
        assertTrue(Guardadas.hayAutoguardado());
    }

    @Test
    void sinConfirmacionNoSeBorra() {
        guardarYSeguirJugando();

        teclear("2", "2", "2", "2", "0", "3");
        new MenuPrincipal().iniciar();

        assertTrue(Guardadas.hayManual());
    }

    @Test
    void alBorrarLaUltimaPartidaVuelveAlMenuPrincipal() {
        teclear("1", "1", "3", "3", "2");
        nuevaPartida().iniciar();

        teclear("2", "1", "2", "1", "3");
        new MenuPrincipal().iniciar();

        assertFalse(Guardadas.hayAutoguardado());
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
