package com.buscaminas.persistencia;

import com.buscaminas.jugadores.ColorJugador;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Alta, lectura, modificación y baja de la tabla {@code jugador}. */
public class CrudJugador {

    private static final String COLUMNAS =
            "id, partida_id, orden, nombre, color, es_cpu, celdas_descubiertas";

    /** Inserta el jugador y devuelve el id que le asignó la base. La partida tiene que existir. */
    public int crear(FilaJugador jugador) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return crear(conexion, jugador);
        }
    }

    /** Igual que {@link #crear(FilaJugador)}, dentro de una conexión que maneja quien llama. */
    int crear(Connection conexion, FilaJugador jugador) throws SQLException {
        String sql = "INSERT INTO jugador (partida_id, orden, nombre, color, es_cpu, celdas_descubiertas) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarDatos(consulta, jugador);
            consulta.executeUpdate();
            try (ResultSet claves = consulta.getGeneratedKeys()) {
                claves.next();
                return claves.getInt("id");
            }
        }
    }

    /** @return el jugador con ese id, o null si no existe. */
    public FilaJugador leer(int id) throws IOException, SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM jugador WHERE id = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? armar(filas) : null;
            }
        }
    }

    /** @return los jugadores de la partida en orden de turno; vacía si no hay ninguno. */
    public List<FilaJugador> listarPorPartida(int partidaId) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return listarPorPartida(conexion, partidaId);
        }
    }

    List<FilaJugador> listarPorPartida(Connection conexion, int partidaId) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM jugador WHERE partida_id = ? ORDER BY orden";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, partidaId);
            try (ResultSet filas = consulta.executeQuery()) {
                List<FilaJugador> jugadores = new ArrayList<>();
                while (filas.next()) {
                    jugadores.add(armar(filas));
                }
                return jugadores;
            }
        }
    }

    /** Modifica la fila que tiene el id del jugador. @return false si no existe. */
    public boolean actualizar(FilaJugador jugador) throws IOException, SQLException {
        String sql = "UPDATE jugador SET partida_id = ?, orden = ?, nombre = ?, color = ?, "
                + "es_cpu = ?, celdas_descubiertas = ? WHERE id = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            cargarDatos(consulta, jugador);
            consulta.setInt(7, jugador.id());
            return consulta.executeUpdate() == 1;
        }
    }

    /** @return false si no existe. */
    public boolean borrar(int id) throws IOException, SQLException {
        String sql = "DELETE FROM jugador WHERE id = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            return consulta.executeUpdate() == 1;
        }
    }

    void borrarPorPartida(Connection conexion, int partidaId) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("DELETE FROM jugador WHERE partida_id = ?")) {
            consulta.setInt(1, partidaId);
            consulta.executeUpdate();
        }
    }

    /** Completa los parámetros 1 a 6, comunes a insertar y actualizar. */
    private void cargarDatos(PreparedStatement consulta, FilaJugador jugador) throws SQLException {
        consulta.setInt(1, jugador.partidaId());
        consulta.setInt(2, jugador.orden());
        consulta.setString(3, jugador.nombre());
        if (jugador.color() == null) {
            consulta.setNull(4, Types.VARCHAR);
        } else {
            consulta.setString(4, jugador.color().name());
        }
        consulta.setBoolean(5, jugador.esCpu());
        consulta.setInt(6, jugador.celdasDescubiertas());
    }

    private FilaJugador armar(ResultSet fila) throws SQLException {
        String color = fila.getString("color");
        return new FilaJugador(
                fila.getInt("id"),
                fila.getInt("partida_id"),
                fila.getInt("orden"),
                fila.getString("nombre"),
                color == null ? null : ColorJugador.valueOf(color),
                fila.getBoolean("es_cpu"),
                fila.getInt("celdas_descubiertas"));
    }
}
