package com.buscaminas;

import com.buscaminas.juego.Juego;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.persistencia.Almacen;
import com.buscaminas.persistencia.PartidaGuardada;
import com.buscaminas.persistencia.TipoPartida;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Almacén para tests: guarda una copia del juego en memoria, sin necesitar la base. */
public class AlmacenEnMemoria implements Almacen {

    private record Entrada(String codigo, PartidaGuardada datos, byte[] juego) {
    }

    /** De la guardada más recientemente a la más antigua. */
    private final List<Entrada> entradas = new ArrayList<>();
    private int ultimoId;
    private boolean fallando;

    /** A partir de acá todas las operaciones fallan, como con la base apagada. */
    public void fallar() {
        fallando = true;
    }

    @Override
    public void guardar(Juego juego, TipoPartida tipo) throws IOException {
        comprobar();
        String codigo = juego.getCodigo();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(juego);
        }
        int id = entradas.stream()
                .filter(e -> e.codigo().equals(codigo) && e.datos().tipo() == tipo)
                .mapToInt(e -> e.datos().id())
                .findFirst()
                .orElseGet(() -> ++ultimoId);
        entradas.removeIf(e -> e.datos().id() == id);
        PartidaGuardada datos = new PartidaGuardada(id, tipo, LocalDateTime.now(),
                juego.getTablero().getTamano(), juego.getJugadores().stream().map(Jugador::getNombre).toList());
        entradas.add(0, new Entrada(codigo, datos, bytes.toByteArray()));
    }

    @Override
    public List<PartidaGuardada> listar() throws IOException {
        comprobar();
        return entradas.stream().map(Entrada::datos).toList();
    }

    @Override
    public Juego recuperar(int id) throws IOException, ClassNotFoundException {
        comprobar();
        for (Entrada entrada : entradas) {
            if (entrada.datos().id() == id) {
                try (ObjectInputStream lector = new ObjectInputStream(new ByteArrayInputStream(entrada.juego()))) {
                    return (Juego) lector.readObject();
                }
            }
        }
        return null;
    }

    @Override
    public boolean borrar(int id) throws IOException {
        comprobar();
        return entradas.removeIf(e -> e.datos().id() == id);
    }

    @Override
    public void borrar(String codigo, TipoPartida tipo) throws IOException {
        comprobar();
        entradas.removeIf(e -> e.codigo().equals(codigo) && e.datos().tipo() == tipo);
    }

    private void comprobar() throws IOException {
        if (fallando) {
            throw new IOException("almacén no disponible");
        }
    }
}
