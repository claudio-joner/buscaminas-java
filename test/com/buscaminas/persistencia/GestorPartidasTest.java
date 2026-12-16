package com.buscaminas.persistencia;

import com.buscaminas.AlmacenDePrueba;
import com.buscaminas.AlmacenEnMemoria;
import com.buscaminas.juego.Juego;
import com.buscaminas.jugadores.JugadorHumano;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(AlmacenDePrueba.class)
class GestorPartidasTest {

    private final GestorPartidas gestor = new GestorPartidas();

    @Test
    void recuperarDevuelveNullSiNoHayPartida() {
        assertFalse(gestor.existePartidaGuardada());
        assertNull(gestor.recuperar());
        assertNull(gestor.recuperarAutoguardado());
    }

    @Test
    void laGuardadaYElAutoguardadoSonIndependientes() {
        Juego juego = new Juego(new ArrayList<>(List.of(new JugadorHumano("Ana"), new JugadorHumano("Luis"))));
        assertTrue(gestor.guardar(juego));
        juego.setIndiceTurnoActual(1);
        assertTrue(gestor.autoguardar(juego));

        assertEquals(0, gestor.recuperar().getIndiceTurnoActual());
        assertEquals(1, gestor.recuperarAutoguardado().getIndiceTurnoActual());

        gestor.borrarAutoguardado();
        assertFalse(gestor.existeAutoguardado());
        assertTrue(gestor.existePartidaGuardada());
    }

    @Test
    void siElAlmacenFallaNoSeLanzaNingunaExcepcion() {
        AlmacenEnMemoria almacen = new AlmacenEnMemoria();
        almacen.fallar();
        GestorPartidas.usarAlmacen(almacen);
        Juego juego = new Juego(new ArrayList<>());

        assertFalse(gestor.guardar(juego));
        assertFalse(gestor.autoguardar(juego));
        assertFalse(gestor.existePartidaGuardada());
        assertNull(gestor.recuperar());
        assertDoesNotThrow(gestor::borrarAutoguardado);
    }

    @Test
    void losErroresNoMuestranDetalleTecnico() {
        AlmacenEnMemoria almacen = new AlmacenEnMemoria();
        almacen.fallar();
        GestorPartidas.usarAlmacen(almacen);
        Juego juego = new Juego(new ArrayList<>());
        PrintStream original = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
        try {
            gestor.guardar(juego);
            gestor.autoguardar(juego);
            gestor.recuperar();
        } finally {
            System.setOut(original);
        }

        assertFalse(salida.toString(StandardCharsets.UTF_8).contains("almacén no disponible"));
    }
}