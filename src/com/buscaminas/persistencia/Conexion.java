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

/** Abre conexiones a la base con los datos de {@code db.properties}. */
public class Conexion {

    private static final String ARCHIVO = "db.properties";

    /** Devuelve una conexión nueva. Quien la pide tiene que cerrarla. */
    public static Connection abrir() throws IOException, SQLException {
        Properties datos = leerConfiguracion();
        return DriverManager.getConnection(
                obtener(datos, "db.url"),
                obtener(datos, "db.user"),
                obtener(datos, "db.password"));
    }

    private static Properties leerConfiguracion() throws IOException {
        Properties datos = new Properties();
        try (Reader lector = Files.newBufferedReader(Path.of(ARCHIVO), StandardCharsets.UTF_8)) {
            datos.load(lector);
        } catch (NoSuchFileException e) {
            throw new IOException("Falta el archivo " + ARCHIVO
                    + ". Copiá db.properties.example y completá tus datos.", e);
        }
        return datos;
    }

    private static String obtener(Properties datos, String clave) throws IOException {
        String valor = datos.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IOException("Falta la clave " + clave + " en " + ARCHIVO);
        }
        return valor;
    }
}
