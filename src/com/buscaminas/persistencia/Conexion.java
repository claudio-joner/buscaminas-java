package com.buscaminas.persistencia;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexiones a la base con los datos de {@code db.properties}. Con {@code -Dbuscaminas.db=otro.properties}
 * se usa otro archivo; así los tests apuntan a la base de pruebas.
 */
public class Conexion {

    static final String PROPIEDAD_ARCHIVO = "buscaminas.db";
    /** Para que un servidor que no responde no deje el juego esperando. */
    private static final String SEGUNDOS_PARA_CONECTAR = "5";

    /** Devuelve una conexión nueva. Quien la pide tiene que cerrarla. */
    public static Connection abrir() throws IOException, SQLException {
        Properties datos = leerConfiguracion();
        Properties acceso = new Properties();
        acceso.setProperty("user", obtener(datos, "db.user"));
        acceso.setProperty("password", obtener(datos, "db.password"));
        acceso.setProperty("connectTimeout", SEGUNDOS_PARA_CONECTAR);
        acceso.setProperty("loginTimeout", SEGUNDOS_PARA_CONECTAR);
        return DriverManager.getConnection(obtener(datos, "db.url"), acceso);
    }

    private static String archivo() {
        return System.getProperty(PROPIEDAD_ARCHIVO, "db.properties");
    }

    private static Properties leerConfiguracion() throws IOException {
        Properties datos = new Properties();
        try (Reader lector = Files.newBufferedReader(Path.of(archivo()), StandardCharsets.UTF_8)) {
            datos.load(lector);
        } catch (NoSuchFileException e) {
            throw new IOException("Falta el archivo " + archivo()
                    + ". Copiá db.properties.example y completá tus datos.", e);
        }
        return datos;
    }

    private static String obtener(Properties datos, String clave) throws IOException {
        String valor = datos.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IOException("Falta la clave " + clave + " en " + archivo());
        }
        return valor;
    }
}
