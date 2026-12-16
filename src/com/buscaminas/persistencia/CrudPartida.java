package com.buscaminas.persistencia;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Alta, lectura, modificación y baja de la tabla {@code partida}. */
public class CrudPartida {

    private static final String COLUMNAS =
            "id, tamano, turno_actual, minas_pendientes, tipo, fecha_guardado, codigo";

    /** Inserta la partida y devuelve el id que le asignó la base. */
    public int crear(FilaPartida partida) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return crear(conexion, partida);
        }
    }

    /** Igual que {@link #crear(FilaPartida)}, dentro de una conexión que maneja quien llama. */
    int crear(Connection conexion, FilaPartida partida) throws SQLException {
        String sql = "INSERT INTO partida (tamano, turno_actual, minas_pendientes, tipo, codigo) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarDatos(consulta, partida);
            consulta.executeUpdate();
            try (ResultSet claves = consulta.getGeneratedKeys()) {
                claves.next();
                return claves.getInt("id");
            }
        }
    }

    /** @return la partida con ese id, o null si no existe. */
    public FilaPartida leer(int id) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return leer(conexion, id);
        }
    }

    FilaPartida leer(Connection conexion, int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM partida WHERE id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? armar(filas) : null;
            }
        }
    }

    /** @return el id de la partida con ese código y tipo, o 0 si no hay. */
    int buscarId(Connection conexion, String codigo, TipoPartida tipo) throws SQLException {
        String sql = "SELECT id FROM partida WHERE codigo = ? AND tipo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, codigo);
            consulta.setString(2, tipo.name());
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? filas.getInt("id") : 0;
            }
        }
    }

    /** @return todas las partidas, de la guardada más recientemente a la más antigua. */
    public List<FilaPartida> listar() throws IOException, SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM partida ORDER BY fecha_guardado DESC, id DESC";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<FilaPartida> partidas = new ArrayList<>();
            while (filas.next()) {
                partidas.add(armar(filas));
            }
            return partidas;
        }
    }

    /** Modifica la fila y renueva su fecha de guardado. @return false si no existe. */
    public boolean actualizar(FilaPartida partida) throws IOException, SQLException {
        try (Connection conexion = Conexion.abrir()) {
            return actualizar(conexion, partida);
        }
    }

    boolean actualizar(Connection conexion, FilaPartida partida) throws SQLException {
        String sql = "UPDATE partida SET tamano = ?, turno_actual = ?, minas_pendientes = ?, tipo = ?, "
                + "codigo = ?, fecha_guardado = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            cargarDatos(consulta, partida);
            consulta.setInt(6, partida.id());
            return consulta.executeUpdate() == 1;
        }
    }

    /** Borra la partida con sus jugadores y celdas. @return false si no existe. */
    public boolean borrar(int id) throws IOException, SQLException {
        String sql = "DELETE FROM partida WHERE id = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            return consulta.executeUpdate() == 1;
        }
    }

    /** Borra la partida de ese código y tipo. @return false si no existe. */
    public boolean borrar(String codigo, TipoPartida tipo) throws IOException, SQLException {
        String sql = "DELETE FROM partida WHERE codigo = ? AND tipo = ?";
        try (Connection conexion = Conexion.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, codigo);
            consulta.setString(2, tipo.name());
            return consulta.executeUpdate() == 1;
        }
    }

    /** Completa los parámetros 1 a 5, comunes a insertar y actualizar. */
    private void cargarDatos(PreparedStatement consulta, FilaPartida partida) throws SQLException {
        consulta.setInt(1, partida.tamano());
        consulta.setInt(2, partida.turnoActual());
        consulta.setBoolean(3, partida.minasPendientes());
        consulta.setString(4, partida.tipo().name());
        consulta.setString(5, partida.codigo());
    }

    private FilaPartida armar(ResultSet fila) throws SQLException {
        return new FilaPartida(
                fila.getInt("id"),
                fila.getInt("tamano"),
                fila.getInt("turno_actual"),
                fila.getBoolean("minas_pendientes"),
                TipoPartida.valueOf(fila.getString("tipo")),
                fila.getObject("fecha_guardado", LocalDateTime.class),
                fila.getString("codigo"));
    }
}
