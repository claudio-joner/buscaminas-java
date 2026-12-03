package com.buscaminas.juego;

import com.buscaminas.jugadores.ColorJugador;

import java.io.Serializable;

public class Celda implements Serializable {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = -3096605101059616202L;

    //Atributos de la clase
    private boolean mina;
    private int minasCercanas;
    private boolean descubierta;
    /** Color del jugador que la descubrió; null si no tiene. */
    private ColorJugador color;


    public boolean tieneMina(){
        return mina;
    }

    public void colocarMina(){
        this.mina = true;
    }

    public boolean estaDescubierta(){
        return descubierta;
    }

    public void descubrir(){
        descubierta = true;
    }

    /** Descubre la celda y la deja con el color de quien la abrió. */
    public void descubrir(ColorJugador color){
        descubierta = true;
        this.color = color;
    }

    public ColorJugador getColor(){
        return color;
    }

    public int getMinasCercanas(){
        return minasCercanas;
    }

    public void setMinasCercanas(int minasCercanas){
        this.minasCercanas = minasCercanas;
    }


}
