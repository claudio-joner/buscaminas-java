package com.buscaminas.persistencia;

import com.buscaminas.jugadores.ColorJugador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** T-051: la conexión y los CRUD contra la base de pruebas. */
class CrudTest {

    @RegisterExtension
    static final BaseDePrueba BASE = new BaseDePrueba();

    private final CrudPartida partidas = new CrudPartida();
    private final CrudJugador jugadores = new CrudJugador();
    private final CrudCelda celdas = new CrudCelda();

    @Test
    void seAbreUnaConexionValida() throws Exception {
        try (Connection conexion = Conexion.abrir()) {
            assertTrue(conexion.isValid(2));
            assertTrue(conexion.getSchema().startsWith("prueba_"));
        }
    }

    @Test
    void crudDePartidas() throws Exception {
        int id = partidas.crear(partida("uno", TipoPartida.MANUAL));
        FilaPartida leida = partidas.leer(id);
        assertEquals(8, leida.tamano());
        assertEquals("uno", leida.codigo());
        assertNotNull(leida.fechaGuardado());

        assertTrue(partidas.actualizar(new FilaPartida(id, 10, 1, false, TipoPartida.AUTO, null, "uno")));
        assertEquals(10, partidas.leer(id).tamano());
        assertEquals(TipoPartida.AUTO, partidas.leer(id).tipo());

        assertEquals(1, partidas.listar().size());
        assertTrue(partidas.borrar(id));
        assertFalse(partidas.borrar(id));
        assertNull(partidas.leer(id));
    }

    @Test
    void unCodigoSoloAdmiteUnaPartidaDeCadaTipo() throws Exception {
        partidas.crear(partida("uno", TipoPartida.MANUAL));
        partidas.crear(partida("uno", TipoPartida.AUTO));

        assertThrows(SQLException.class, () -> partidas.crear(partida("uno", TipoPartida.MANUAL)));
        assertTrue(partidas.borrar("uno", TipoPartida.AUTO));
        assertEquals(TipoPartida.MANUAL, partidas.listar().get(0).tipo());
    }

    @Test
    void crudDeJugadores() throws Exception {
        int partida = partidas.crear(partida("uno", TipoPartida.MANUAL));
        int id = jugadores.crear(new FilaJugador(0, partida, 0, "Ana", ColorJugador.ROJO, false, 3));

        assertEquals("Ana", jugadores.leer(id).nombre());
        assertTrue(jugadores.actualizar(new FilaJugador(id, partida, 0, "Luisa", null, true, 5)));
        assertNull(jugadores.leer(id).color());
        assertEquals(1, jugadores.listarPorPartida(partida).size());
        assertTrue(jugadores.borrar(id));
        assertNull(jugadores.leer(id));
    }

    @Test
    void noSeRepiteElNombreEnUnaPartida() throws Exception {
        int partida = partidas.crear(partida("uno", TipoPartida.MANUAL));
        jugadores.crear(new FilaJugador(0, partida, 0, "Ana", ColorJugador.ROJO, false, 0));

        assertThrows(SQLException.class,
                () -> jugadores.crear(new FilaJugador(0, partida, 1, "Ana", ColorJugador.AZUL, false, 0)));
    }

    @Test
    void crudDeCeldas() throws Exception {
        int partida = partidas.crear(partida("uno", TipoPartida.MANUAL));
        celdas.crear(new FilaCelda(partida, 0, 0, true, 0, false, null));

        assertTrue(celdas.leer(partida, 0, 0).mina());
        assertNull(celdas.leer(partida, 0, 0).jugadorId());
        assertTrue(celdas.actualizar(new FilaCelda(partida, 0, 0, false, 2, true, null)));
        assertEquals(2, celdas.leer(partida, 0, 0).minasCercanas());
        assertTrue(celdas.borrar(partida, 0, 0));
        assertNull(celdas.leer(partida, 0, 0));
    }

    @Test
    void elLoteDeCeldasEsTodoONada() throws Exception {
        int partida = partidas.crear(partida("uno", TipoPartida.MANUAL));
        FilaCelda celda = new FilaCelda(partida, 1, 1, false, 0, false, null);

        assertThrows(SQLException.class, () -> celdas.crearTodas(List.of(celda, celda)));
        assertTrue(celdas.listarPorPartida(partida).isEmpty());
    }

    @Test
    void borrarUnaPartidaBorraSusJugadoresYCeldas() throws Exception {
        int partida = partidas.crear(partida("uno", TipoPartida.MANUAL));
        int jugador = jugadores.crear(new FilaJugador(0, partida, 0, "Ana", ColorJugador.ROJO, false, 1));
        celdas.crear(new FilaCelda(partida, 0, 0, false, 0, true, jugador));

        partidas.borrar(partida);

        assertNull(jugadores.leer(jugador));
        assertTrue(celdas.listarPorPartida(partida).isEmpty());
    }

    private static FilaPartida partida(String codigo, TipoPartida tipo) {
        return new FilaPartida(0, 8, 0, true, tipo, null, codigo);
    }
}
