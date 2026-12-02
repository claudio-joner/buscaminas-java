package com.buscaminas.juego;


import com.buscaminas.jugadores.ColorJugador;

import java.io.Serializable;
import java.util.Random;

public class Tablero implements Serializable {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = 1134790075867591306L;

    private Celda[][] tablero;
    public static final int FILAS = 8;
    public static final int COLUMNAS = 8;
    private final int CANT_MINAS = 10;
    /** Las minas se colocan en la primera jugada. En las partidas guardadas antes queda en false: ya las tienen. */
    private boolean minasPendientes;

    public Tablero(){
        tablero = new Celda[FILAS][COLUMNAS];
        inicializar();
        minasPendientes = true;
    }

    private void calcularMinasCercanas() {
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                int cantidad = contarMinasAlrededor(fila,columna);
                tablero[fila][columna].setMinasCercanas(cantidad);
            }
        }
    }

    private int contarMinasAlrededor(int fila, int columna) {
        int cantidad = 0;

        for (int i = fila-1; i <= fila + 1 ; i++) {
            for (int j = columna-1; j <= columna + 1 ; j++) {
                if(i>= 0 && i < FILAS && j >= 0  && j < COLUMNAS){
                    if (!(i == fila && j == columna)) {

                        if(tablero[i][j].tieneMina()){
                            cantidad ++;
                        }
                    }
                }
            }
        }
        return  cantidad;
    }

    /** Coloca las minas al azar, dejando libre la celda de la primera jugada. */
    private void colocarMinas(int filaLibre, int columnaLibre) {
        Random random = new Random();
        int minasColocadas = 0;

        while(minasColocadas < CANT_MINAS){
            int fila = random.nextInt(FILAS);
            int columna = random.nextInt(COLUMNAS);

            boolean esLaLibre = fila == filaLibre && columna == columnaLibre;

            if(!esLaLibre && !tablero[fila][columna].tieneMina()){
                tablero[fila][columna].colocarMina();
                minasColocadas++;
            }
        }

    }

    private void inicializar() {
        for (int fila = 0; fila < FILAS ; fila++) {
            for (int columna = 0; columna < COLUMNAS ; columna++) {
                tablero[fila][columna] = new Celda();
            }

        }
    }

    public void mostrar(){

        System.out.println("\n     0  1  2  3  4  5  6  7");
        System.out.println("   -------------------------");

        for(int fila = 0; fila < FILAS; fila++){

            System.out.print(fila + " | ");

            for(int columna = 0; columna < COLUMNAS; columna++){

                Celda celda = tablero[fila][columna];

                if(celda.estaDescubierta()){
                    String contenido = celda.tieneMina() ? " * " : " " + celda.getMinasCercanas() + " ";
                    ColorJugador color = celda.getColor();
                    System.out.print(color == null ? contenido : color.pintar(contenido));
                }else{
                    System.out.print(" - ");
                }

            }

            System.out.println();

        }

    }

    public ResultadoJugada descubrirCelda(int fila,int columna){
        return descubrirCelda(fila, columna, null);
    }

    /** Igual que {@link #descubrirCelda(int, int)}, pintando lo que se abre con el color indicado. */
    public ResultadoJugada descubrirCelda(int fila,int columna,ColorJugador color){
        if(!posicionValida(fila,columna)){
            System.out.println("Posicion invalida");
            return ResultadoJugada.INVALIDA;
        }

        if(minasPendientes){
            colocarMinas(fila,columna);
            calcularMinasCercanas();
            minasPendientes = false;
        }

        Celda celda = tablero[fila][columna];

        if(celda.estaDescubierta()){
            System.out.println("Esta celda ya fue descubierta.");
            return ResultadoJugada.INVALIDA;
        }

        if(!celda.tieneMina() && celda.getMinasCercanas()==0){

            abrirCeros(fila,columna,color);

        }else{

            celda.descubrir(color);


        }

        return celda.tieneMina() ? ResultadoJugada.MINA : ResultadoJugada.SEGURA;
    }

    /** Vista de solo lectura que no permite saber dónde están las minas tapadas. */
    public VistaTablero vista(){
        return new VistaTablero() {
            @Override
            public int filas() {
                return FILAS;
            }

            @Override
            public int columnas() {
                return COLUMNAS;
            }

            @Override
            public boolean estaDescubierta(int fila, int columna) {
                return tablero[fila][columna].estaDescubierta();
            }

            @Override
            public int minasCercanas(int fila, int columna) {
                if (!estaDescubierta(fila, columna)) {
                    throw new IllegalStateException("Celda tapada");
                }
                return tablero[fila][columna].getMinasCercanas();
            }
        };
    }

    public boolean posicionValida(int fila, int columna){
        return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
    }

    public boolean ganoJugador(){
        return contarCeldasDescubiertas() == (FILAS * COLUMNAS - CANT_MINAS);
    }

    /** Cantidad de celdas sin mina que están descubiertas. */
    public int contarCeldasDescubiertas(){
        int descubiertas = 0;
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                Celda celda = tablero[fila][columna];
                        if(celda.estaDescubierta() && !celda.tieneMina()){
                            descubiertas++;
                        }
            }

        }
        return descubiertas;
    }

    public void revelarMinas(){
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                if(tablero[fila][columna].tieneMina()){
                    tablero[fila][columna].descubrir();
                }
            }
        }
    }

    public void abrirCeros(int fila,int columna){
        abrirCeros(fila, columna, null);
    }

    private void abrirCeros(int fila,int columna,ColorJugador color){
        if(!posicionValida(fila,columna)){
            return;
        }

        Celda celda = tablero[fila][columna];

        if (celda.estaDescubierta()){
            return;
        }

        celda.descubrir(color);

        if (celda.getMinasCercanas()!= 0){
            return;
        }

        for (int i = fila - 1; i <= fila + 1 ; i++) {
            for (int j = columna - 1 ; j <= columna + 1; j++) {
                if(!(i == fila && j == columna)){
                    abrirCeros(i,j,color);
                }
            }

        }

    }


}
