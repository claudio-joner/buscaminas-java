package com.buscaminas;

import com.buscaminas.juego.Juego;
import com.buscaminas.persistencia.Almacen;
import com.buscaminas.persistencia.TipoPartida;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.EnumMap;
import java.util.Map;

/** Almacén para tests: guarda una copia del juego en memoria, sin necesitar la base. */
public class AlmacenEnMemoria implements Almacen {

    private final Map<TipoPartida, byte[]> partidas = new EnumMap<>(TipoPartida.class);
    private boolean fallando;

    /** A partir de acá todas las operaciones fallan, como con la base apagada. */
    public void fallar() {
        fallando = true;
    }

    @Override
    public void guardar(Juego juego, TipoPartida tipo) throws IOException {
        comprobar();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(juego);
        }
        partidas.put(tipo, bytes.toByteArray());
    }

    @Override
    public Juego recuperar(TipoPartida tipo) throws IOException, ClassNotFoundException {
        comprobar();
        byte[] bytes = partidas.get(tipo);
        if (bytes == null) {
            return null;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return (Juego) entrada.readObject();
        }
    }

    @Override
    public boolean existe(TipoPartida tipo) throws IOException {
        comprobar();
        return partidas.containsKey(tipo);
    }

    @Override
    public void borrar(TipoPartida tipo) throws IOException {
        comprobar();
        partidas.remove(tipo);
    }

    private void comprobar() throws IOException {
        if (fallando) {
            throw new IOException("almacén no disponible");
        }
    }
}