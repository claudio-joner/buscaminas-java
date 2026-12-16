package com.buscaminas.persistencia;

import com.buscaminas.juego.Celda;
import com.buscaminas.juego.Juego;
import com.buscaminas.juego.Tablero;
import com.buscaminas.jugadores.ColorJugador;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorCPU;
import com.buscaminas.jugadores.JugadorHumano;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Guarda y recupera una partida completa en la base, cada operación en una sola transacción. */
public class GestorPartidasBD {

    private final CrudPartida partidas = new CrudPartida();
    private final CrudJugador jugadores = new CrudJugador();
    private final CrudCelda celdas = new CrudCelda();

    /** Guarda el juego como una partida nueva. @return su id. */
    public int guardar(Juego juego, TipoPartida tipo) throws IOException, SQLException {
        return guardar(juego, tipo, 0);
    }

    /**
     * Guarda el juego sobre la partida indicada; si ya no existe, crea una nueva.
     *
     * @return el id de la partida donde quedó guardado.
     */
    public int guardar(Juego juego, TipoPartida tipo, int partidaId) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            conexion.setAutoCommit(false);
            try {
                int id = guardarPartida(conexion, juego, tipo, partidaId);
                Map<ColorJugador, Integer> idPorColor = guardarJugadores(conexion, juego, id);
                guardarCeldas(conexion, juego.getTablero(), id, idPorColor);
                conexion.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    /** @return el juego guardado con ese id, o null si no existe. */
    public Juego recuperar(int partidaId) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            // Las tres lecturas ven la misma versión de los datos.
            conexion.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            conexion.setAutoCommit(false);

            FilaPartida partida = partidas.leer(conexion, partidaId);
            if (partida == null) {
                return null;
            }

            List<Jugador> lista = new ArrayList<>();
            Map<Integer, ColorJugador> colorPorId = new HashMap<>();
            for (FilaJugador fila : jugadores.listarPorPartida(conexion, partidaId)) {
                lista.add(armarJugador(fila));
                colorPorId.put(fila.id(), fila.color());
            }
            Tablero tablero = armarTablero(partida, celdas.listarPorPartida(conexion, partidaId), colorPorId);
            conexion.commit();

            // Datos cargados o cambiados a mano: mejor rechazarlos que fallar en medio de la partida.
            if (partida.turnoActual() >= lista.size()) {
                throw new SQLException("La partida " + partidaId + " no tiene al jugador del turno.");
            }

            Juego juego = new Juego(tablero, lista);
            juego.setIndiceTurnoActual(partida.turnoActual());
            return juego;
        }
    }

    private int guardarPartida(Connection conexion, Juego juego, TipoPartida tipo, int partidaId)
            throws SQLException {
        Tablero tablero = juego.getTablero();
        FilaPartida fila = new FilaPartida(partidaId, tablero.getTamano(), juego.getIndiceTurnoActual(),
                tablero.tieneMinasPendientes(), tipo, null);

        if (partidaId > 0 && partidas.actualizar(conexion, fila)) {
            // Se reemplazan los jugadores y las celdas anteriores.
            celdas.borrarPorPartida(conexion, partidaId);
            jugadores.borrarPorPartida(conexion, partidaId);
            return partidaId;
        }
        return partidas.crear(conexion, fila);
    }

    private Map<ColorJugador, Integer> guardarJugadores(Connection conexion, Juego juego, int partidaId)
            throws SQLException {
        Map<ColorJugador, Integer> idPorColor = new HashMap<>();
        List<Jugador> lista = juego.getJugadores();
        for (int orden = 0; orden < lista.size(); orden++) {
            Jugador jugador = lista.get(orden);
            int id = jugadores.crear(conexion, new FilaJugador(0, partidaId, orden, jugador.getNombre(),
                    jugador.getColor(), jugador instanceof JugadorCPU, jugador.getCeldasDescubiertas()));
            if (jugador.getColor() != null) {
                idPorColor.put(jugador.getColor(), id);
            }
        }
        return idPorColor;
    }

    private void guardarCeldas(Connection conexion, Tablero tablero, int partidaId,
                               Map<ColorJugador, Integer> idPorColor) throws SQLException {
        List<FilaCelda> filas = new ArrayList<>();
        for (int f = 0; f < tablero.getTamano(); f++) {
            for (int c = 0; c < tablero.getTamano(); c++) {
                Celda celda = tablero.getCelda(f, c);
                // La celda recuerda un color; como no se repiten, identifica al jugador.
                Integer jugadorId = celda.getColor() == null ? null : idPorColor.get(celda.getColor());
                filas.add(new FilaCelda(partidaId, f, c, celda.tieneMina(), celda.getMinasCercanas(),
                        celda.estaDescubierta(), jugadorId));
            }
        }
        celdas.crearTodas(conexion, filas);
    }

    private Jugador armarJugador(FilaJugador fila) {
        Jugador jugador = fila.esCpu() ? new JugadorCPU(fila.nombre()) : new JugadorHumano(fila.nombre());
        jugador.setColor(fila.color());
        jugador.setCeldasDescubiertas(fila.celdasDescubiertas());
        return jugador;
    }

    private Tablero armarTablero(FilaPartida partida, List<FilaCelda> filas,
                                 Map<Integer, ColorJugador> colorPorId) throws SQLException {
        int tamano = partida.tamano();
        if (filas.size() != tamano * tamano) {
            throw new SQLException("La partida " + partida.id() + " está incompleta: faltan celdas.");
        }
        Celda[][] matriz = new Celda[tamano][tamano];
        for (FilaCelda fila : filas) {
            Celda celda = new Celda();
            if (fila.mina()) {
                celda.colocarMina();
            }
            celda.setMinasCercanas(fila.minasCercanas());
            if (fila.descubierta()) {
                celda.descubrir(fila.jugadorId() == null ? null : colorPorId.get(fila.jugadorId()));
            }
            matriz[fila.fila()][fila.columna()] = celda;
        }
        return Tablero.restaurar(matriz, partida.minasPendientes());
    }
}
