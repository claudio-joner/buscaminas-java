package com.buscaminas.jugadores;

import com.buscaminas.juego.VistaTablero;

import java.io.Serializable;

public abstract class Jugador implements Serializable {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = -7234579447014124766L;

    private String nombre;
    private int celdasDescubiertas;
    /** null en las partidas guardadas antes de que hubiera colores. */
    private ColorJugador color;

    public ColorJugador getColor() {
        return color;
    }

    public void setColor(ColorJugador color) {
        this.color = color;
    }

    /** El nombre pintado con el color del jugador, si tiene uno. */
    public String nombrePintado() {
        return color == null ? nombre : color.pintar(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public int getCeldasDescubiertas() {
        return celdasDescubiertas;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCeldasDescubiertas(int celdasDescubiertas) {
        this.celdasDescubiertas = celdasDescubiertas;
    }

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.celdasDescubiertas = 0;
    }

    public void sumarCeldaDescubiertas(){
        setCeldasDescubiertas(getCeldasDescubiertas() + 1);
    }

    /** @return la posición elegida, como {fila, columna}. */
    public abstract int[] elegirCelda(VistaTablero tablero);
}
