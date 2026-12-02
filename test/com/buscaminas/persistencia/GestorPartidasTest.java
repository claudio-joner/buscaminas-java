package com.buscaminas.persistencia;

import com.buscaminas.RespaldoDePartidas;
import com.buscaminas.juego.Celda;
import com.buscaminas.juego.Juego;
import com.buscaminas.juego.Tablero;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorHumano;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(RespaldoDePartidas.class)
class GestorPartidasTest {

    private final GestorPartidas gestor = new GestorPartidas();

    @Test
    void recuperarDevuelveNullSiNoExisteElArchivo() {
        assertNull(gestor.recuperar());
    }

    @Test
    void guardarInformaSiPudoONo() throws Exception {
        Juego juego = new Juego(new ArrayList<>());
        assertTrue(gestor.guardar(juego));

        // Un directorio con el nombre del archivo impide escribirlo.
        Files.delete(Path.of("partida.dat"));
        Files.createDirectory(Path.of("partida.dat"));

        assertFalse(gestor.guardar(juego));
    }

    @Test
    void guardarYRecuperarDevuelveUnJuegoEquivalente() throws Exception {
        Jugador ana = new JugadorHumano("Ana");
        ana.setCeldasDescubiertas(3);
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(ana);
        jugadores.add(new JugadorHumano("Luis"));
        Juego original = new Juego(jugadores);
        original.setIndiceTurnoActual(1);
        original.getTablero().descubrirCelda(0, 0);

        gestor.guardar(original);
        Juego recuperado = gestor.recuperar();

        assertNotNull(recuperado);
        assertEquals(1, recuperado.getIndiceTurnoActual());
        assertEquals(2, recuperado.getJugadores().size());
        assertEquals("Ana", recuperado.getJugadores().get(0).getNombre());
        assertEquals(3, recuperado.getJugadores().get(0).getCeldasDescubiertas());
        assertEquals("Luis", recuperado.getJugadores().get(1).getNombre());
        assertTablerosIguales(original.getTablero(), recuperado.getTablero());
    }

    private static void assertTablerosIguales(Tablero esperado, Tablero actual) throws Exception {
        Celda[][] a = celdas(esperado);
        Celda[][] b = celdas(actual);
        for (int f = 0; f < a.length; f++) {
            for (int c = 0; c < a[f].length; c++) {
                String pos = "(" + f + "," + c + ")";
                assertEquals(a[f][c].tieneMina(), b[f][c].tieneMina(), "mina " + pos);
                assertEquals(a[f][c].estaDescubierta(), b[f][c].estaDescubierta(), "descubierta " + pos);
                assertEquals(a[f][c].getMinasCercanas(), b[f][c].getMinasCercanas(), "cercanas " + pos);
            }
        }
    }

    private static Celda[][] celdas(Tablero tablero) throws Exception {
        Field campo = Tablero.class.getDeclaredField("tablero");
        campo.setAccessible(true);
        return (Celda[][]) campo.get(tablero);
    }
}
