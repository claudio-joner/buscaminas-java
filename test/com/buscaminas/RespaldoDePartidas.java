package com.buscaminas;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * GestorPartidas usa archivos del directorio actual: cada test empieza sin ellos y al terminar se restauran,
 * para no pisar una partida real.
 */
public class RespaldoDePartidas implements BeforeEachCallback, AfterEachCallback {

    private static final List<Path> ARCHIVOS = List.of(Path.of("partida.dat"), Path.of("autoguardado.dat"));

    @Override
    public void beforeEach(ExtensionContext contexto) throws IOException {
        for (Path archivo : ARCHIVOS) {
            if (Files.exists(archivo)) {
                Files.move(archivo, respaldo(archivo), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    @Override
    public void afterEach(ExtensionContext contexto) throws IOException {
        for (Path archivo : ARCHIVOS) {
            Files.deleteIfExists(archivo);
            if (Files.exists(respaldo(archivo))) {
                Files.move(respaldo(archivo), archivo);
            }
        }
    }

    private static Path respaldo(Path archivo) {
        return Path.of(archivo + ".test-bak");
    }
}
