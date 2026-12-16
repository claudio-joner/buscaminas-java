package com.buscaminas.persistencia;

import java.time.LocalDateTime;

/**
 * Una fila de la tabla {@code partida}.
 *
 * @param id            lo genera la base; antes de insertar se ignora
 * @param fechaGuardado la pone la base; al insertar o actualizar se ignora
 * @param codigo        identifica a la partida; lo comparten su guardada a mano y su autoguardado
 */
public record FilaPartida(int id, int tamano, int turnoActual, boolean minasPendientes,
                          TipoPartida tipo, LocalDateTime fechaGuardado, String codigo) {
}
