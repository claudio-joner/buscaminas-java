package com.buscaminas;

import com.buscaminas.persistencia.AlmacenBD;
import com.buscaminas.persistencia.GestorPartidas;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Cada test empieza con un almacén en memoria vacío, para no tocar las partidas de la base. */
public class AlmacenDePrueba implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext contexto) {
        GestorPartidas.usarAlmacen(new AlmacenEnMemoria());
    }

    @Override
    public void afterEach(ExtensionContext contexto) {
        GestorPartidas.usarAlmacen(new AlmacenBD());
    }
}