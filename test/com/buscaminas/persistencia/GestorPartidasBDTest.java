package com.buscaminas.persistencia;

import com.buscaminas.juego.Celda;
import com.buscaminas.juego.Juego;
import com.buscaminas.juego.Tablero;
import com.buscaminas.jugadores.ColorJugador;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorCPU;
import com.buscaminas.jugadores.JugadorHumano;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** T-051: guardar y recuperar partidas completas contra la base de pruebas. */
class GestorPartidasBDTest {

    @RegisterExtension
    static final BaseDePrueba BASE = new BaseDePrueba();

    private final GestorPartidasBD gestor = new GestorPartidasBD();
    private final AlmacenBD almacen = new AlmacenBD();

    @Test
    void laPartidaRecuperadaEsIgualALaGuardada() throws Exception {
        Juego juego = juego("Ana", "CPU");
        juego.getTablero().descubrirCelda(2, 3, ColorJugador.ROJO);
        juego.getJugadores().get(0).setCeldasDescubiertas(4);
        juego.setIndiceTurnoActual(1);

        Juego recuperado = gestor.recuperar(gestor.guardar(juego, TipoPartida.MANUAL));

        assertEquals(juego.getCodigo(), recuperado.getCodigo());
        assertEquals(1, recuperado.getIndiceTurnoActual());
        assertEquals(4, recuperado.getJugadores().get(0).getCeldasDescubiertas());
        assertInstanceOf(JugadorCPU.class, recuperado.getJugadores().get(1));
        for (int f = 0; f < 6; f++) {
            for (int c = 0; c < 6; c++) {
                Celda antes = juego.getTablero().getCelda(f, c);
                Celda despues = recuperado.getTablero().getCelda(f, c);
                assertEquals(antes.tieneMina(), despues.tieneMina());
                assertEquals(antes.getMinasCercanas(), despues.getMinasCercanas());
                assertEquals(antes.estaDescubierta(), despues.estaDescubierta());
                assertEquals(antes.getColor(), despues.getColor());
            }
        }
    }

    @Test
    void volverAGuardarReemplazaSoloLaMismaPartida() throws Exception {
        Juego primera = juego("Ana", "Luis");
        int id = gestor.guardar(primera, TipoPartida.MANUAL);
        gestor.guardar(juego("Eva", "Juan"), TipoPartida.MANUAL);
        primera.setIndiceTurnoActual(1);

        assertEquals(id, gestor.guardar(primera, TipoPartida.MANUAL));
        assertEquals(1, gestor.recuperar(id).getIndiceTurnoActual());
        assertEquals(2, almacen.listar().size());
        assertEquals(List.of("Ana", "Luis"), almacen.listar().get(0).jugadores());
    }

    @Test
    void siFallaElGuardadoNoQuedaNadaAMedias() throws Exception {
        Juego juego = juego("Ana", "Luis");
        int id = gestor.guardar(juego, TipoPartida.MANUAL);
        juego.getJugadores().get(1).setNombre("Ana");

        assertThrows(SQLException.class, () -> gestor.guardar(juego, TipoPartida.MANUAL));
        assertEquals("Luis", gestor.recuperar(id).getJugadores().get(1).getNombre());
    }

    @Test
    void seRechazaUnTurnoSinJugador() throws Exception {
        Juego juego = juego("Ana", "Luis");
        juego.setIndiceTurnoActual(5);
        int id = gestor.guardar(juego, TipoPartida.MANUAL);

        assertThrows(SQLException.class, () -> gestor.recuperar(id));
    }

    @Test
    void elAlmacenBorraPorIdYPorCodigo() throws Exception {
        Juego juego = juego("Ana", "Luis");
        almacen.guardar(juego, TipoPartida.MANUAL);
        almacen.guardar(juego, TipoPartida.AUTO);

        almacen.borrar(juego.getCodigo(), TipoPartida.AUTO);
        assertEquals(1, almacen.listar().size());

        int id = almacen.listar().get(0).id();
        assertTrue(almacen.borrar(id));
        assertFalse(almacen.borrar(id));
        assertNull(almacen.recuperar(id));
    }

    private static Juego juego(String primero, String segundo) {
        Jugador uno = new JugadorHumano(primero);
        uno.setColor(ColorJugador.ROJO);
        Jugador dos = segundo.equals("CPU") ? new JugadorCPU(segundo) : new JugadorHumano(segundo);
        dos.setColor(ColorJugador.VERDE);
        return new Juego(new Tablero(6), new ArrayList<>(List.of(uno, dos)));
    }
}
