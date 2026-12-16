package com.buscaminas.persistencia;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Prepara una base de pruebas: un esquema temporal con las tablas de {@code sql/crear_tablas.sql},
 * que se borra al terminar. Cada test empieza con las tablas vacías.
 * Sin {@code db-test.properties} los tests se saltan.
 */
class BaseDePrueba implements BeforeAllCallback, BeforeEachCallback, AfterAllCallback {

    private static final Path CONFIGURACION = Path.of("db-test.properties");

    private Properties datos;
    private String esquema;
    private Path temporal;

    @Override
    public void beforeAll(ExtensionContext contexto) throws Exception {
        assumeTrue(Files.exists(CONFIGURACION), "Sin db-test.properties: se saltan los tests de base");
        datos = new Properties();
        try (Reader lector = Files.newBufferedReader(CONFIGURACION, StandardCharsets.UTF_8)) {
            datos.load(lector);
        }
        esquema = "prueba_" + System.nanoTime();
        ejecutar("CREATE SCHEMA " + esquema);

        Properties propios = new Properties();
        propios.putAll(datos);
        String url = datos.getProperty("db.url");
        propios.setProperty("db.url", url + (url.contains("?") ? "&" : "?") + "currentSchema=" + esquema);
        temporal = Files.createTempFile("db-prueba", ".properties");
        try (Writer salida = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            propios.store(salida, null);
        }
        System.setProperty(Conexion.PROPIEDAD_ARCHIVO, temporal.toString());
        crearTablas();
    }

    @Override
    public void beforeEach(ExtensionContext contexto) throws Exception {
        try (Connection conexion = Conexion.abrir(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute("TRUNCATE partida CASCADE");
        }
    }

    @Override
    public void afterAll(ExtensionContext contexto) throws Exception {
        System.clearProperty(Conexion.PROPIEDAD_ARCHIVO);
        if (temporal != null) {
            Files.deleteIfExists(temporal);
        }
        if (esquema != null) {
            ejecutar("DROP SCHEMA IF EXISTS " + esquema + " CASCADE");
        }
    }

    private void crearTablas() throws IOException, SQLException {
        String script = Files.readAllLines(Path.of("sql", "crear_tablas.sql"), StandardCharsets.UTF_8).stream()
                .filter(linea -> !linea.strip().startsWith("--"))
                .collect(Collectors.joining("\n"));
        try (Connection conexion = Conexion.abrir(); Statement sentencia = conexion.createStatement()) {
            for (String orden : script.split(";")) {
                if (!orden.isBlank()) {
                    sentencia.execute(orden);
                }
            }
        }
    }

    private void ejecutar(String sql) throws SQLException {
        try (Connection conexion = DriverManager.getConnection(datos.getProperty("db.url"),
                datos.getProperty("db.user"), datos.getProperty("db.password"));
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute(sql);
        }
    }
}
