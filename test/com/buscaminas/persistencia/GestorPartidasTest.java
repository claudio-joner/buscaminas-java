package com.buscaminas.persistencia;

import com.buscaminas.AlmacenDePrueba;
import com.buscaminas.AlmacenEnMemoria;
import com.buscaminas.Guardadas;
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
        assertTrue(gestor.listar().isEmpty());
        assertNull(gestor.recuperar(1));
    }

    @Test
    void laGuardadaYElAutoguardadoSonIndependientes() {
        Juego juego = new Juego(new ArrayList<>(List.of(new JugadorHumano("Ana"), new JugadorHumano("Luis"))));
        assertTrue(gestor.guardar(juego));
        juego.setIndiceTurnoActual(1);
        assertTrue(gestor.autoguardar(juego));

        assertEquals(0, Guardadas.manual().getIndiceTurnoActual());
        assertEquals(1, Guardadas.autoguardado().getIndiceTurnoActual());

        gestor.borrarAutoguardado(juego);
        assertFalse(Guardadas.hayAutoguardado());
        assertTrue(Guardadas.hayManual());
    }

    @Test
    void siElAlmacenFallaNoSeLanzaNingunaExcepcion() {
        AlmacenEnMemoria almacen = new AlmacenEnMemoria();
        almacen.fallar();
        GestorPartidas.usarAlmacen(almacen);
        Juego juego = new Juego(new ArrayList<>());

        assertFalse(gestor.guardar(juego));
        assertFalse(gestor.autoguardar(juego));
        assertNull(gestor.recuperar(1));
        assertTrue(gestor.listar().isEmpty());
        assertDoesNotThrow(() -> gestor.borrarAutoguardado(juego));
        assertDoesNotThrow(() -> gestor.borrar(1));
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
            gestor.recuperar(1);
            gestor.listar();
        } finally {
            System.setOut(original);
        }

        assertFalse(salida.toString(StandardCharsets.UTF_8).contains("almacén no disponible"));
    }
}