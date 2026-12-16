package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

import java.util.List;

/**
 * Lo que el juego usa para guardar y recuperar partidas. Ningún error sale de acá:
 * se informa al jugador, sin detalles técnicos, y el juego sigue.
 * El detalle se ve ejecutando con {@code -Dbuscaminas.detalle=true}.
 */
public class GestorPartidas {

    private static Almacen almacen = new AlmacenBD();

    /** Cambia dónde se guarda. Lo usan los tests para no tocar la base. */
    public static void usarAlmacen(Almacen nuevo) {
        almacen = nuevo;
    }

    /**
     * Guarda la partida completa (tablero, jugadores y turno).
     *
     * @return true si se pudo guardar.
     */
    public boolean guardar(Juego juego){
        try {
            almacen.guardar(juego, TipoPartida.MANUAL);
            System.out.println("Partida GUARDADA....");
            return true;
        } catch (Exception e) {
            detallar(e);
            return false;
        }
    }

    /**
     * Guarda la partida como autoguardado, sin tocar la guardada a mano. Solo muestra un mensaje si falla.
     *
     * @return true si se pudo guardar.
     */
    public boolean autoguardar(Juego juego){
        try {
            almacen.guardar(juego, TipoPartida.AUTO);
            return true;
        } catch (Exception e) {
            System.out.println("No se pudo autoguardar la partida.");
            detallar(e);
            return false;
        }
    }

    /** @return las partidas guardadas, de la más reciente a la más antigua; vacía si no hay o si falla. */
    public List<PartidaGuardada> listar(){
        try {
            return almacen.listar();
        } catch (Exception e) {
            detallar(e);
            return List.of();
        }
    }

    /** @return el juego guardado con ese id, o null si ya no existe o si ocurre un error. */
    public Juego recuperar(int id){
        try {
            Juego juego = almacen.recuperar(id);
            if (juego != null) {
                System.out.println("Partida RECUPERADA...");
            }
            return juego;
        } catch (Exception e) {
            detallar(e);
            return null;
        }
    }

    /** Borra una partida de la lista y avisa cómo resultó. */
    public void borrar(int id){
        try {
            System.out.println(almacen.borrar(id) ? "Partida borrada." : "No se pudo borrar la partida.");
        } catch (Exception e) {
            System.out.println("No se pudo borrar la partida.");
            detallar(e);
        }
    }

    /** Borra el autoguardado de esa partida, sin tocar el de las demás. */
    public void borrarAutoguardado(Juego juego){
        try {
            almacen.borrar(juego.getCodigo(), TipoPartida.AUTO);
        } catch (Exception e) {
            System.out.println("No se pudo borrar el autoguardado.");
            detallar(e);
        }
    }

    private void detallar(Exception e){
        if (Boolean.getBoolean("buscaminas.detalle")) {
            System.out.println("Detalle: " + e);
        }
    }
}