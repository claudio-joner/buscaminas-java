package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

/**
 * Dónde se guardan las partidas. Hay un lugar para la guardada a mano y otro para el autoguardado.
 * En el juego es la base de datos; en los tests, la memoria.
 */
public interface Almacen {

    /** Guarda el juego en el lugar de ese tipo, reemplazando lo que hubiera. */
    void guardar(Juego juego, TipoPartida tipo) throws Exception;

    /** @return el juego guardado, o null si no hay ninguno. */
    Juego recuperar(TipoPartida tipo) throws Exception;

    boolean existe(TipoPartida tipo) throws Exception;

    void borrar(TipoPartida tipo) throws Exception;
}