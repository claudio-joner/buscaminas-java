package com.buscaminas.persistencia;

import java.time.LocalDateTime;
import java.util.List;

/** Lo que se muestra de cada partida guardada al elegir cuál recuperar o borrar. */
public record PartidaGuardada(int id, TipoPartida tipo, LocalDateTime fecha, int tamano, List<String> jugadores) {
}
