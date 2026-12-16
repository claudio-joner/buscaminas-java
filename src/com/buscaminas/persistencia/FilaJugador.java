package com.buscaminas.persistencia;

import com.buscaminas.jugadores.ColorJugador;

/**
 * Una fila de la tabla {@code jugador}.
 *
 * @param id    lo genera la base; antes de insertar se ignora
 * @param color puede ser null
 */
public record FilaJugador(int id, int partidaId, int orden, String nombre,
                          ColorJugador color, boolean esCpu, int celdasDescubiertas) {
}
