package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Guarda las partidas en la base: una fila por partida y tipo (MANUAL o AUTO). */
public class AlmacenBD implements Almacen {

    private final GestorPartidasBD gestor = new GestorPartidasBD();
    private final CrudPartida partidas = new CrudPartida();
    private final CrudJugador jugadores = new CrudJugador();

    @Override
    public void guardar(Juego juego, TipoPartida tipo) throws IOException, SQLException {
        gestor.guardar(juego, tipo);
    }

    @Override
    public List<PartidaGuardada> listar() throws IOException, SQLException {
        List<PartidaGuardada> lista = new ArrayList<>();
        for (FilaPartida partida : partidas.listar()) {
            List<String> nombres = jugadores.listarPorPartida(partida.id()).stream()
                    .map(FilaJugador::nombre)
                    .toList();
            lista.add(new PartidaGuardada(partida.id(), partida.tipo(), partida.fechaGuardado(),
                    partida.tamano(), nombres));
        }
        return lista;
    }

    @Override
    public Juego recuperar(int id) throws IOException, SQLException {
        return gestor.recuperar(id);
    }

    @Override
    public boolean borrar(int id) throws IOException, SQLException {
        return partidas.borrar(id);
    }

    @Override
    public void borrar(String codigo, TipoPartida tipo) throws IOException, SQLException {
        partidas.borrar(codigo, tipo);
    }
}
