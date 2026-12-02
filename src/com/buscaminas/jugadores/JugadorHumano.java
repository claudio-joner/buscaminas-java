package com.buscaminas.jugadores;

import com.buscaminas.consola.Consola;

public class JugadorHumano extends Jugador {
    public JugadorHumano(String nombre){
        super(nombre);
    }

    @Override
    public int[] elegirCelda() {
        System.out.println("Fila: ");
        int fila = Consola.leerEntero();
        System.out.println("Columna: ");
        int columna = Consola.leerEntero();

        return new int[]{fila,columna};
    }
}
