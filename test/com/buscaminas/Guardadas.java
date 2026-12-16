package com.buscaminas;

import com.buscaminas.juego.Juego;
import com.buscaminas.persistencia.GestorPartidas;
import com.buscaminas.persistencia.PartidaGuardada;
import com.buscaminas.persistencia.TipoPartida;

/** Atajos para que los tests consulten lo último que se guardó de cada tipo. */
public final class Guardadas {

    private Guardadas() {
    }

    public static Juego manual() {
        return recuperar(TipoPartida.MANUAL);
    }

    public static Juego autoguardado() {
        return recuperar(TipoPartida.AUTO);
    }

    public static boolean hayManual() {
        return cantidad(TipoPartida.MANUAL) > 0;
    }

    public static boolean hayAutoguardado() {
        return cantidad(TipoPartida.AUTO) > 0;
    }

    public static long cantidad(TipoPartida tipo) {
        return new GestorPartidas().listar().stream().filter(p -> p.tipo() == tipo).count();
    }

    private static Juego recuperar(TipoPartida tipo) {
        GestorPartidas gestor = new GestorPartidas();
        return gestor.listar().stream()
                .filter(p -> p.tipo() == tipo)
                .map(PartidaGuardada::id)
                .findFirst()
                .map(gestor::recuperar)
                .orElse(null);
    }
}
