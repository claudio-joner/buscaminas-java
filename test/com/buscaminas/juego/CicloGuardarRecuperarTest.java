package com.buscaminas.juego;

import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.menu.MenuPrincipal;
import com.buscaminas.persistencia.GestorPartidas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ciclo completo jugar - guardar - salir - recuperar - seguir jugando, con la entrada de consola simulada.
 * GestorPartidas usa "partida.dat" en el directorio actual: se respalda y restaura para no pisar una partida real.
 */
class CicloGuardarRecuperarTest {

    private static final Path ARCHIVO = Path.of("partida.dat");
    private static final Path RESPALDO = Path.of("partida.dat.ciclo-bak");

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;

    @BeforeEach
    void preparar() throws Exception {
        if (Files.exists(ARCHIVO)) {
            Files.move(ARCHIVO, RESPALDO, StandardCopyOption.REPLACE_EXISTING);
        }
        entradaOriginal = System.in;
        salidaOriginal = System.out;
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurar() throws Exception {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
        Files.deleteIfExists(ARCHIVO);
        if (Files.exists(RESPALDO)) {
            Files.move(RESPALDO, ARCHIVO);
        }
    }

    @Test
    void laPartidaRecuperadaContinuaDondeSeGuardo() {
        Juego original = nuevaPartida();

        // Ana descubre (1,3), guarda y sale.
        teclear("1", "1", "3", "2", "3");
        original.iniciar();
        salida.reset();

        // Menu: recuperar. Luis descubre (1,4), guarda, sale de la partida y del programa.
        teclear("2", "1", "1", "4", "2", "3", "3");
        new MenuPrincipal().iniciar();

        String texto = texto();
        assertTrue(texto.contains("Partida RECUPERADA"));
        // Sigue el jugador 2 (Luis); tras su jugada pasa al 1, que se mantiene al guardar.
        assertEquals(List.of("2", "1", "1"), turnosMostrados(texto));
        assertTrue(texto.indexOf("Turno del jugador 2") < texto.indexOf("MENU PARTIDA"),
                "el turno se muestra antes del menú de partida");

        Juego recuperado = new GestorPartidas().recuperar();
        assertNotNull(recuperado);
        assertTrue(celda(recuperado, 1, 3).estaDescubierta(), "jugada anterior al primer guardado");
        assertTrue(celda(recuperado, 1, 4).estaDescubierta(), "jugada posterior a recuperar");
        assertFalse(celda(recuperado, 1, 5).estaDescubierta());
        assertEquals(0, recuperado.getIndiceTurnoActual());
        assertEquals("Ana", recuperado.getJugadores().get(0).getNombre());
        assertEquals("Luis", recuperado.getJugadores().get(1).getNombre());
    }

    @Test
    void lasJugadasSinGuardarNoSeRecuperan() {
        Juego original = nuevaPartida();

        // Ana juega y guarda; Luis juega y sale sin guardar.
        teclear("1", "1", "3", "2", "1", "1", "4", "3");
        original.iniciar();

        Juego recuperado = new GestorPartidas().recuperar();
        assertNotNull(recuperado);
        assertTrue(celda(recuperado, 1, 3).estaDescubierta());
        assertFalse(celda(recuperado, 1, 4).estaDescubierta());
        assertEquals(1, recuperado.getIndiceTurnoActual());
    }

    @Test
    void sePuedePerderEnUnaPartidaRecuperada() {
        new GestorPartidas().guardar(nuevaPartida());

        // Recuperar, descubrir la mina (0,0) y salir del programa.
        teclear("2", "1", "0", "0", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("PERDISTE"));
        assertTrue(texto().contains("Adios"), "al terminar la partida se vuelve al menú principal");
    }

    @Test
    void sePuedeGanarEnUnaPartidaRecuperada() {
        Juego casiGanado = nuevaPartida();
        // Se descubren todas las celdas sin mina salvo (1,3).
        for (int f = 0; f < Tablero.FILAS; f++) {
            for (int c = 0; c < Tablero.COLUMNAS; c++) {
                Celda celda = celda(casiGanado, f, c);
                if (!celda.tieneMina() && !(f == 1 && c == 3)) {
                    celda.descubrir();
                }
            }
        }
        new GestorPartidas().guardar(casiGanado);

        teclear("2", "1", "1", "3", "3");
        new MenuPrincipal().iniciar();

        assertTrue(texto().contains("GANASTE"));
        assertTrue(texto().contains("Adios"), "al terminar la partida se vuelve al menú principal");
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

    /** Números de jugador de cada mensaje "Turno del jugador N", en orden de aparición. */
    private static List<String> turnosMostrados(String texto) {
        return Pattern.compile("Turno del jugador (\\d+)").matcher(texto)
                .results()
                .map(r -> r.group(1))
                .toList();
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }

    /** Reemplaza System.in por las líneas indicadas. */
    private static void teclear(String... lineas) {
        System.setIn(new ConsolaSimulada(String.join("\n", lineas) + "\n"));
    }

    /**
     * Entrega una sola línea por lectura, como una consola interactiva. Es necesario porque el juego usa
     * varios Scanner sobre System.in (T-006): con un flujo común, el primero se quedaría con toda la entrada.
     */
    private static final class ConsolaSimulada extends InputStream {
        private final ByteArrayInputStream datos;

        ConsolaSimulada(String texto) {
            datos = new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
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
}
