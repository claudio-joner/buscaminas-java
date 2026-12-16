package com.buscaminas.persistencia;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Alta, lectura, modificación y baja de la tabla {@code celda}. */
public class CrudCelda {

    private static final String COLUMNAS =
            "partida_id, fila, columna, mina, minas_cercanas, descubierta, jugador_id";

    private static final String INSERTAR =
            "INSERT INTO celda (" + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";

    /** Inserta una celda. La partida tiene que existir. */
    public void crear(FilaCelda celda) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(INSERTAR)) {
            cargarParaInsertar(consulta, celda);
            consulta.executeUpdate();
        }
    }

    /** Inserta todas las celdas de una vez: o quedan todas o ninguna. */
    public void crearTodas(List<FilaCelda> celdas) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            conexion.setAutoCommit(false);
            crearTodas(conexion, celdas);
            conexion.commit(); // si algo falla antes, al cerrar no se guarda nada
        }
    }

    /** Envía el lote dentro de la transacción de quien llama, sin confirmarla. */
    void crearTodas(Connection conexion, List<FilaCelda> celdas) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(INSERTAR)) {
            for (FilaCelda celda : celdas) {
                cargarParaInsertar(consulta, celda);
                consulta.addBatch();
            }
            consulta.executeBatch();
        }
    }

    /** @return la celda de esa posición, o null si no existe. */
    public FilaCelda leer(int partidaId, int fila, int columna) throws IOException, SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM celda WHERE partida_id = ? AND fila = ? AND columna = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, partidaId);
            consulta.setInt(2, fila);
            consulta.setInt(3, columna);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? armar(filas) : null;
            }
        }
    }

    /** @return las celdas de la partida ordenadas por fila y columna. */
    public List<FilaCelda> listarPorPartida(int partidaId) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return listarPorPartida(conexion, partidaId);
        }
    }

    List<FilaCelda> listarPorPartida(Connection conexion, int partidaId) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM celda WHERE partida_id = ? ORDER BY fila, columna";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, partidaId);
            try (ResultSet filas = consulta.executeQuery()) {
                List<FilaCelda> celdas = new ArrayList<>();
                while (filas.next()) {
                    celdas.add(armar(filas));
                }
                return celdas;
            }
        }
    }

    /** Modifica el contenido de la celda de esa posición. @return false si no existe. */
    public boolean actualizar(FilaCelda celda) throws IOException, SQLException {
        String sql = "UPDATE celda SET mina = ?, minas_cercanas = ?, descubierta = ?, jugador_id = ? "
                + "WHERE partida_id = ? AND fila = ? AND columna = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setBoolean(1, celda.mina());
            consulta.setInt(2, celda.minasCercanas());
            consulta.setBoolean(3, celda.descubierta());
            cargarJugador(consulta, 4, celda.jugadorId());
            consulta.setInt(5, celda.partidaId());
            consulta.setInt(6, celda.fila());
            consulta.setInt(7, celda.columna());
            return consulta.executeUpdate() == 1;
        }
    }

    /** @return false si no existe. */
    public boolean borrar(int partidaId, int fila, int columna) throws IOException, SQLException {
        String sql = "DELETE FROM celda WHERE partida_id = ? AND fila = ? AND columna = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, partidaId);
            consulta.setInt(2, fila);
            consulta.setInt(3, columna);
            return consulta.executeUpdate() == 1;
        }
    }

    void borrarPorPartida(Connection conexion, int partidaId) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("DELETE FROM celda WHERE partida_id = ?")) {
            consulta.setInt(1, partidaId);
            consulta.executeUpdate();
        }
    }

    /** Completa los parámetros de {@link #INSERTAR}, en el orden de {@link #COLUMNAS}. */
    private void cargarParaInsertar(PreparedStatement consulta, FilaCelda celda) throws SQLException {
        consulta.setInt(1, celda.partidaId());
        consulta.setInt(2, celda.fila());
        consulta.setInt(3, celda.columna());
        consulta.setBoolean(4, celda.mina());
        consulta.setInt(5, celda.minasCercanas());
        consulta.setBoolean(6, celda.descubierta());
        cargarJugador(consulta, 7, celda.jugadorId());
    }

    private void cargarJugador(PreparedStatement consulta, int posicion, Integer jugadorId) throws SQLException {
        if (jugadorId == null) {
            consulta.setNull(posicion, Types.INTEGER);
        } else {
            consulta.setInt(posicion, jugadorId);
        }
    }

    private FilaCelda armar(ResultSet fila) throws SQLException {
        return new FilaCelda(
                fila.getInt("partida_id"),
                fila.getInt("fila"),
                fila.getInt("columna"),
                fila.getBoolean("mina"),
                fila.getInt("minas_cercanas"),
                fila.getBoolean("descubierta"),
                fila.getObject("jugador_id", Integer.class));
    }
}
