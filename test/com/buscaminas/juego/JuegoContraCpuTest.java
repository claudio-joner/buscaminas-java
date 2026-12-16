package com.buscaminas.juego;

import com.buscaminas.Guardadas;
import com.buscaminas.AlmacenDePrueba;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorCPU;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.persistencia.GestorPartidas;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.buscaminas.juego.ConsolaSimulada.teclear;
import static org.junit.jupiter.api.Assertions.*;

/** T-012: partidas Jugador vs CPU. */
@ExtendWith(AlmacenDePrueba.class)
class JuegoContraCpuTest {

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;

    private final Jugador humano = new JugadorHumano("Jugador 1");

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
    void laCpuJuegaSinPasarPorElMenu() {
        Juego juego = partida(cpuQueElige(1, 4));

        // El humano abre (1,3), la CPU (1,4) y el humano sale.
        teclear("1", "1", "3", "3", "2");
        juego.iniciar();

        assertTrue(texto().contains("La CPU elige fila 1, columna 4."));
        assertEquals(2, texto().lines().filter("===== MENU PARTIDA ====="::equals).count());
        assertEquals(1, juego.getJugadores().get(1).getCeldasDescubiertas());
        assertEquals(0, juego.getIndiceTurnoActual());
    }

    @Test
    void siLaCpuPisaUnaMinaGanaElHumano() {
        teclear("1", "1", "3");
        partida(cpuQueElige(0, 0)).iniciar();

        assertTrue(texto().contains("la CPU pisó una mina. GANASTE"));
    }

    @Test
    void siElHumanoPisaUnaMinaGanaLaCpu() {
        teclear("1", "0", "0");
        partida(cpuQueElige(1, 4)).iniciar();

        assertTrue(texto().contains("PERDISTE. Gana la CPU."));
    }

    @Test
    void conElTableroDespejadoGanaQuienAbrioMas() {
        // El humano abre 1 celda y la cadena de la CPU las otras 53.
        teclear("1", "1", "3");
        partida(cpuQueElige(4, 4)).iniciar();

        assertTrue(texto().contains("Celdas abiertas: tú 1, CPU 53."));
        assertTrue(texto().contains("PERDISTE. Gana la CPU."));
    }

    @Test
    void conElTableroDespejadoPuedeGanarElHumano() {
        teclear("1", "4", "4");
        partida(cpuQueElige(1, 4)).iniciar();

        assertTrue(texto().contains("Celdas abiertas: tú 54, CPU 0."));
        assertTrue(texto().contains("Mensaje: GANASTE"));
    }

    @Test
    void puedeHaberEmpate() {
        Jugador cpu = cpuQueElige(1, 4);
        cpu.setCeldasDescubiertas(54);

        teclear("1", "4", "4");
        partida(cpu).iniciar();

        assertTrue(texto().contains("Mensaje: EMPATE"));
    }

    @Test
    void seGuardaYRecuperaUnaPartidaContraLaCpu() {
        new GestorPartidas().guardar(partida(new JugadorCPU("CPU")));

        Juego recuperado = Guardadas.manual();

        assertInstanceOf(JugadorCPU.class, recuperado.getJugadores().get(1));
    }

    @Test
    void laVistaNoPermiteMirarCeldasTapadas() {
        VistaTablero vista = new Tablero().vista();

        assertThrows(IllegalStateException.class, () -> vista.minasCercanas(0, 0));
    }

    @RepeatedTest(100)
    void dosCpuSiempreTerminanLaPartida() {
        Juego juego = new Juego(List.of(new JugadorCPU("A"), new JugadorCPU("B")));

        juego.iniciar();

        assertFalse(juego.getJugando());
        assertFalse(texto().contains("ya fue descubierta"));
    }

    @RepeatedTest(10)
    void lasCpuTerminanLaPartidaEnElTableroMasGrandeYEnElMasChico() {
        for (int tamano : new int[]{Tablero.TAMANO_MINIMO, Tablero.TAMANO_MAXIMO}) {
            Juego juego = new Juego(new Tablero(tamano), List.of(new JugadorCPU("A"), new JugadorCPU("B")));

            juego.iniciar();

            assertFalse(juego.getJugando());
        }
    }

    /** Partida del humano contra la CPU con 10 minas conocidas: toda la fila 0, más (7,0) y (7,1). */
    private Juego partida(Jugador cpu) {
        Tablero tablero = TableroTestUtil.conMinas(
                new int[]{0, 0}, new int[]{0, 1}, new int[]{0, 2}, new int[]{0, 3}, new int[]{0, 4},
                new int[]{0, 5}, new int[]{0, 6}, new int[]{0, 7}, new int[]{7, 0}, new int[]{7, 1});
        return new Juego(tablero, List.of(humano, cpu));
    }

    /** CPU que siempre elige la misma celda, para armar jugadas conocidas. */
    private static Jugador cpuQueElige(int fila, int columna) {
        return new JugadorCPU("CPU") {
            @Override
            public int[] elegirCelda(VistaTablero tablero) {
                return new int[]{fila, columna};
            }
        };
    }

    private String texto() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
