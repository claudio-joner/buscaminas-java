package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

import java.io.IOException;
import java.sql.SQLException;

/** Guarda las partidas en la base: una fila de tipo MANUAL y otra de tipo AUTO. */
public class AlmacenBD implements Almacen {

    private final GestorPartidasBD gestor = new GestorPartidasBD();
    private final CrudPartida partidas = new CrudPartida();

    @Override
    public void guardar(Juego juego, TipoPartida tipo) throws IOException, SQLException {
        gestor.guardar(juego, tipo, buscarId(tipo));
    }

    @Override
    public Juego recuperar(TipoPartida tipo) throws IOException, SQLException {
        int id = buscarId(tipo);
        return id == 0 ? null : gestor.recuperar(id);
    }

    @Override
    public boolean existe(TipoPartida tipo) throws IOException, SQLException {
        return buscarId(tipo) != 0;
    }

    @Override
    public void borrar(TipoPartida tipo) throws IOException, SQLException {
        int id = buscarId(tipo);
        if (id != 0) {
            partidas.borrar(id);
        }
    }

    /** @return el id de la partida más reciente de ese tipo, o 0 si no hay. */
    private int buscarId(TipoPartida tipo) throws IOException, SQLException {
        return partidas.listar().stream()
                .filter(p -> p.tipo() == tipo)
                .mapToInt(FilaPartida::id)
                .findFirst()
                .orElse(0);
    }
}