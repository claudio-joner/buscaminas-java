package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

import java.util.List;

/**
 * Dónde se guardan las partidas. Cada partida tiene como máximo una guardada a mano y un autoguardado,
 * y puede haber muchas partidas. En el juego es la base de datos; en los tests, la memoria.
 */
public interface Almacen {

    /** Guarda el juego, reemplazando lo que esa misma partida tuviera de ese tipo. */
    void guardar(Juego juego, TipoPartida tipo) throws Exception;

    /** @return las partidas guardadas, de la más reciente a la más antigua. */
    List<PartidaGuardada> listar() throws Exception;

    /** @return el juego guardado con ese id, o null si ya no existe. */
    Juego recuperar(int id) throws Exception;

    /** @return false si ya no existe. */
    boolean borrar(int id) throws Exception;

    /** Borra lo guardado de ese tipo para esa partida, si hay. */
    void borrar(String codigo, TipoPartida tipo) throws Exception;
}
