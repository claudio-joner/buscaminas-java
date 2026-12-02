package com.buscaminas.jugadores;

import com.buscaminas.consola.Consola;
import com.buscaminas.juego.VistaTablero;

public class JugadorHumano extends Jugador {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = 6683292797662688211L;

    public JugadorHumano(String nombre){
        super(nombre);
    }

    @Override
    public int[] elegirCelda(VistaTablero tablero) {
        System.out.println("Fila: ");
        int fila = Consola.leerEntero();
        System.out.println("Columna: ");
        int columna = Consola.leerEntero();

        return new int[]{fila,columna};
    }
}
