package com.buscaminas.juego;

import com.buscaminas.RespaldoDePartidas;
import com.buscaminas.jugadores.ColorJugador;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.persistencia.GestorPartidas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.buscaminas.juego.ConsolaSimulada.teclear;
import static org.junit.jupiter.api.Assertions.*;

/** T-021: estado de Juego, rotación de turnos y fin de partida. */
@ExtendWith(RespaldoDePartidas.class)
class JuegoTest {

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;

    private final List<Jugador> jugadores =
            List.of(new JugadorHumano("Ana"), new JugadorHumano("Luis"), new JugadorHumano("Eva"));
    // Mina única en (0,0).
    private final Tablero tablero = TableroTestUtil.conMinas(new int[]{0, 0});
    private final Juego juego = new Juego(tablero, jugadores);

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
    void unaPartidaNuevaEmpiezaConElPrimerJugador() {
        Juego nuevo = new Juego(jugadores);

        assertNotNull(nuevo.getTablero());
        assertSame(jugadores, nuevo.getJugadores());
        assertEquals(0, nuevo.getIndiceTurnoActual());
        assertTrue(nuevo.getJugando());
    }

    @Test
    void losSettersActualizanElEstado() {
        Tablero otro = new Tablero();
        List<Jugador> otros = List.of(new JugadorHumano("Sol"));

        juego.setTablero(otro);
        juego.setJugadores(otros);
        juego.setIndiceTurnoActual(2);
        juego.setJugando(false);

        assertSame(otro, juego.getTablero());
        assertSame(otros, juego.getJugadores());
        assertEquals(2, juego.getIndiceTurnoActual());
        assertFalse(juego.getJugando());
    }

    @Test
    void getTableroSinTableroLanzaExcepcion() {
        juego.setTablero(null);

        assertThrows(RuntimeException.class, juego::getTablero);
    }

    @Test
    void elTurnoRotaEntreLosJugadoresYVuelveAlPrimero() {
        // Tres celdas con número, una por jugador, y salir.
        teclear("1", "0", "1", "1", "1", "0", "1", "1", "1", "3", "2");
        juego.iniciar();

        assertEquals(0, juego.getIndiceTurnoActual());
        assertTrue(texto().contains("Turno del jugador 3"));
        for (Jugador jugador : jugadores) {
            assertEquals(1, jugador.getCeldasDescubiertas(), jugador.getNombre());
        }
    }

    @Test
    void pisarUnaMinaTerminaEnDerrota() {
        teclear("1", "0", "0");
        juego.iniciar();

        assertTrue(texto().contains("PERDISTE"));
        assertFalse(juego.getJugando());
    }

    @Test
    void abrirTodasLasCeldasSinMinaTerminaEnVictoria() {
        // La victoria necesita las 10 minas: toda la fila 0, más (7,0) y (7,1). (4,4) abre todo lo demás.
        Tablero completo = TableroTestUtil.conMinas(
                new int[]{0, 0}, new int[]{0, 1}, new int[]{0, 2}, new int[]{0, 3}, new int[]{0, 4},
                new int[]{0, 5}, new int[]{0, 6}, new int[]{0, 7}, new int[]{7, 0}, new int[]{7, 1});
        juego.setTablero(completo);

        teclear("1", "4", "4");
        juego.iniciar();

        assertTrue(texto().contains("GANASTE"));
        assertFalse(juego.getJugando());
        assertTrue(completo.ganoJugador());
    }

    // ---- T-007: preguntar si guardar al salir ----

    @Test
    void alSalirSePuedeGuardar() {
        teclear("3", "1");
        juego.iniciar();

        assertTrue(new GestorPartidas().existePartidaGuardada());
        assertFalse(juego.getJugando());
    }

    @Test
    void alSalirSePuedeNoGuardar() {
        teclear("3", "2");
        juego.iniciar();

        assertFalse(new GestorPartidas().existePartidaGuardada());
        assertFalse(juego.getJugando());
    }

    @Test
    void cancelarLaSalidaVuelveALaPartida() {
        // Salir, opción inexistente, cancelar, y volver a salir sin guardar.
        teclear("3", "9", "3", "3", "2");
        juego.iniciar();

        assertTrue(texto().contains("Opción inválida"));
        assertEquals(2, texto().lines().filter("===== MENU PARTIDA ====="::equals).count());
    }

    @Test
    void siFallaElGuardadoNoSeSaleDeLaPartida() throws IOException {
        // Un directorio con el nombre del archivo impide escribirlo.
        Files.createDirectory(Path.of("partida.dat"));

        teclear("3", "1", "3", "2");
        juego.iniciar();

        assertTrue(texto().contains("La partida NO se guardó."));
        assertEquals(2, texto().lines().filter("===== MENU PARTIDA ====="::equals).count());
    }

    // ---- T-032: puntajes ----

    @Test
    void losPuntajesSeMuestranEnCadaTurnoYSeActualizan() {
        teclear("1", "0", "1", "3", "2");
        juego.iniciar();

        assertEquals(List.of("Puntajes: Ana 0 | Luis 0 | Eva 0", "Puntajes: Ana 1 | Luis 0 | Eva 0"),
                texto().lines().filter(l -> l.startsWith("Puntajes:")).toList());
    }

    @Test
    void alTerminarLaPartidaSeMuestranLosPuntajesFinales() {
        teclear("1", "0", "1", "1", "0", "0");
        juego.iniciar();

        assertEquals("Puntajes: Ana 1 | Luis 0 | Eva 0",
                texto().lines().filter(l -> l.startsWith("Puntajes:")).reduce((a, b) -> b).orElseThrow());
    }

    // ---- T-031: celdas pintadas ----

    @Test
    void cadaCeldaQuedaConElColorDeQuienLaDescubrio() {
        jugadores.get(0).setColor(ColorJugador.ROJO);
        jugadores.get(1).setColor(ColorJugador.AZUL);

        // Ana abre (0,1) y Luis (1,0), las dos con un 1.
        teclear("1", "0", "1", "1", "1", "0", "3", "2");
        juego.iniciar();

        Celda[][] celdas = TableroTestUtil.celdas(tablero);
        assertEquals(ColorJugador.ROJO, celdas[0][1].getColor());
        assertEquals(ColorJugador.AZUL, celdas[1][0].getColor());
        assertNull(celdas[1][1].getColor());
        assertTrue(texto().contains(ColorJugador.ROJO.pintar(" 1 ")));
        assertTrue(texto().contains(ColorJugador.AZUL.pintar(" 1 ")));
    }

    @Test
    void lasCeldasAbiertasEnCadenaTambienSePintan() {
        jugadores.get(0).setColor(ColorJugador.VERDE);

        teclear("1", "7", "7", "3", "2");
        juego.iniciar();

        Celda[][] celdas = TableroTestUtil.celdas(tablero);
        assertEquals(ColorJugador.VERDE, celdas[7][7].getColor());
        assertEquals(ColorJugador.VERDE, celdas[3][3].getColor());
        assertNull(celdas[0][0].getColor());
    }

    @Test
    void losColoresSeConservanAlGuardarYRecuperar() {
        tablero.descubrirCelda(0, 1, ColorJugador.CIAN);
        new GestorPartidas().guardar(juego);

        Juego recuperado = new GestorPartidas().recuperar();

        assertEquals(ColorJugador.CIAN, TableroTestUtil.celdas(recuperado.getTablero())[0][1].getColor());
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
