package com.buscaminas.persistencia;

import com.buscaminas.juego.Juego;

/**
 * Lo que el juego usa para guardar y recuperar partidas. Ningún error sale de acá:
 * se informa al jugador y el juego sigue.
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
            System.out.println("Error al guardar: " + e.getMessage());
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
            System.out.println("Error al autoguardar: " + e.getMessage());
            return false;
        }
    }

    /**
     * Recupera la partida guardada a mano.
     *
     * @return juego recuperado, o null si no hay o si ocurre un error.
     */
    public Juego recuperar(){
        return leer(TipoPartida.MANUAL);
    }

    /**
     * Recupera el autoguardado.
     *
     * @return juego recuperado, o null si no hay o si ocurre un error.
     */
    public Juego recuperarAutoguardado(){
        Juego juego = leer(TipoPartida.AUTO);
        if (juego != null) {
            juego.setAutoguardada(true);
        }
        return juego;
    }

    public boolean existePartidaGuardada(){
        return existe(TipoPartida.MANUAL);
    }

    public boolean existeAutoguardado(){
        return existe(TipoPartida.AUTO);
    }

    public void borrarAutoguardado(){
        try {
            almacen.borrar(TipoPartida.AUTO);
        } catch (Exception e) {
            System.out.println("Error al borrar el autoguardado: " + e.getMessage());
        }
    }

    /** Si no se puede consultar devuelve false; el error se informa al intentar recuperar. */
    private boolean existe(TipoPartida tipo){
        try {
            return almacen.existe(tipo);
        } catch (Exception e) {
            return false;
        }
    }

    private Juego leer(TipoPartida tipo){
        try {
            Juego juego = almacen.recuperar(tipo);
            System.out.println(juego == null ? "No hay una partida guardada." : "Partida RECUPERADA...");
            return juego;
        } catch (Exception e) {
            System.out.println("Error al recuperar partida." +
                    "\nError: " + e.getMessage());
            return null;
        }
    }
}