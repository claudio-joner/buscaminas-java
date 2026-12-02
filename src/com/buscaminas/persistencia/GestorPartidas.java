package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class GestorPartidas {
    private static final String ARCHIVO = "partida.dat";
    private static final String ARCHIVO_AUTOGUARDADO = "autoguardado.dat";

    /**
     * Metodo encargado de guardar el estado completo de la partida (tablero, jugadores y turno)
     * en un archivo usando serializacion.
     *
     * Convierte el objeto Tablero en bytes y lo almacena
     * en el archivo "partida.dat" para poder recuperarlo luego.
     *
     * @return true si se pudo guardar.
     */
    public boolean guardar(Juego juego){
        try {
            escribir(juego, ARCHIVO);
            System.out.println("Partida GUARDADA....");
            return true;
        } catch (Exception e) {
            System.out.println("Error al guardar: " + e);
            return false;
        }
    }

    /**
     * Guarda la partida en "autoguardado.dat", sin tocar "partida.dat". Solo muestra un mensaje si falla.
     *
     * Escribe primero en un archivo temporal y despues lo renombra, para que cerrar el programa
     * en medio de la escritura no deje el autoguardado a medias.
     *
     * @return true si se pudo guardar.
     */
    public boolean autoguardar(Juego juego){
        String temporal = ARCHIVO_AUTOGUARDADO + ".tmp";
        try {
            escribir(juego, temporal);
            Files.move(Path.of(temporal), Path.of(ARCHIVO_AUTOGUARDADO),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e) {
            System.out.println("Error al autoguardar: " + e);
            return false;
        }
    }

    /**
     * Recupera una partida guardada desde el archivo partida.dat.
     *
     * @return juego recuperado o null si ocurre un error.
     */
    public Juego recuperar(){
        return leer(ARCHIVO);
    }

    /**
     * Recupera la partida del archivo autoguardado.dat.
     *
     * @return juego recuperado o null si ocurre un error.
     */
    public Juego recuperarAutoguardado(){
        Juego juego = leer(ARCHIVO_AUTOGUARDADO);
        if (juego != null) {
            juego.setAutoguardada(true);
        }
        return juego;
    }

    public boolean existePartidaGuardada(){
        return Files.exists(Path.of(ARCHIVO));
    }

    public boolean existeAutoguardado(){
        return Files.exists(Path.of(ARCHIVO_AUTOGUARDADO));
    }

    public void borrarAutoguardado(){
        try {
            Files.deleteIfExists(Path.of(ARCHIVO_AUTOGUARDADO));
        } catch (Exception e) {
            System.out.println("Error al borrar el autoguardado: " + e);
        }
    }

    private void escribir(Juego juego, String archivo) throws Exception {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(juego);
        }
    }

    private Juego leer(String archivo){
        try (ObjectInputStream partidaGuardada = new ObjectInputStream(new FileInputStream(archivo))) {
            Juego juegoGuardado = (Juego) partidaGuardada.readObject();
            System.out.println("Partida RECUPERADA...");
            return juegoGuardado;

        } catch (Exception e) {
            System.out.println("Error al recuperar partida."+
                    "\nError: " + e.toString());
            return null;
        }
    }
}
