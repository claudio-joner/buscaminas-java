package com.buscaminas.juego;


import com.buscaminas.jugadores.ColorJugador;

import java.io.Serializable;
import java.util.Random;

public class Tablero implements Serializable {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = 1134790075867591306L;

    private Celda[][] tablero;
    /** Tamaño por defecto. El tablero siempre es cuadrado. */
    public static final int FILAS = 8;
    public static final int COLUMNAS = 8;
    public static final int TAMANO_MINIMO = 5;
    public static final int TAMANO_MAXIMO = 20;
    private static final int PORCENTAJE_MINAS = 15;
    private final int CANT_MINAS;
    /** Las minas se colocan en la primera jugada. En las partidas guardadas antes queda en false: ya las tienen. */
    private boolean minasPendientes;

    public Tablero(){
        this(FILAS);
    }

    /**
     * @param tamano cantidad de filas y de columnas, entre {@link #TAMANO_MINIMO} y {@link #TAMANO_MAXIMO}.
     */
    public Tablero(int tamano){
        if (tamano < TAMANO_MINIMO || tamano > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("Tamaño de tablero fuera de rango: " + tamano);
        }
        tablero = new Celda[tamano][tamano];
        // Al menos el 15 % de las celdas, redondeando hacia arriba.
        CANT_MINAS = (tamano * tamano * PORCENTAJE_MINAS + 99) / 100;
        inicializar();
        minasPendientes = true;
    }

    /** Arma un tablero con celdas ya guardadas; la matriz tiene que ser cuadrada. */
    public static Tablero restaurar(Celda[][] celdas, boolean minasPendientes){
        Tablero restaurado = new Tablero(celdas.length);
        for (int fila = 0; fila < celdas.length; fila++) {
            System.arraycopy(celdas[fila], 0, restaurado.tablero[fila], 0, celdas.length);
        }
        restaurado.minasPendientes = minasPendientes;
        return restaurado;
    }

    public Celda getCelda(int fila, int columna){
        return tablero[fila][columna];
    }

    /** true si todavía no se hizo la primera jugada y no hay minas colocadas. */
    public boolean tieneMinasPendientes(){
        return minasPendientes;
    }

    /** Cantidad de filas, igual a la de columnas. */
    public int getTamano(){
        return tablero.length;
    }

    private void calcularMinasCercanas() {
        for (int fila = 0; fila < getTamano(); fila++) {
            for (int columna = 0; columna < getTamano(); columna++) {
                int cantidad = contarMinasAlrededor(fila,columna);
                tablero[fila][columna].setMinasCercanas(cantidad);
            }
        }
    }

    private int contarMinasAlrededor(int fila, int columna) {
        int cantidad = 0;

        for (int i = fila-1; i <= fila + 1 ; i++) {
            for (int j = columna-1; j <= columna + 1 ; j++) {
                if(i>= 0 && i < getTamano() && j >= 0  && j < getTamano()){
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
            int fila = random.nextInt(getTamano());
            int columna = random.nextInt(getTamano());

            boolean esLaLibre = fila == filaLibre && columna == columnaLibre;

            if(!esLaLibre && !tablero[fila][columna].tieneMina()){
                tablero[fila][columna].colocarMina();
                minasColocadas++;
            }
        }

    }

    private void inicializar() {
        for (int fila = 0; fila < getTamano() ; fila++) {
            for (int columna = 0; columna < getTamano() ; columna++) {
                tablero[fila][columna] = new Celda();
            }

        }
    }

    public void mostrar(){

        StringBuilder encabezado = new StringBuilder("\n     ");
        for (int columna = 0; columna < getTamano(); columna++) {
            encabezado.append(String.format("%2d ", columna));
        }
        System.out.println(encabezado);
        System.out.println("    " + "-".repeat(getTamano() * 3 + 1));

        for(int fila = 0; fila < getTamano(); fila++){

            System.out.print(String.format("%2d | ", fila));

            for(int columna = 0; columna < getTamano(); columna++){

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
                return getTamano();
            }

            @Override
            public int columnas() {
                return getTamano();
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
        return fila >= 0 && fila < getTamano() && columna >= 0 && columna < getTamano();
    }

    public boolean ganoJugador(){
        return contarCeldasDescubiertas() == (getTamano() * getTamano() - CANT_MINAS);
    }

    /** Cantidad de celdas sin mina que están descubiertas. */
    public int contarCeldasDescubiertas(){
        int descubiertas = 0;
        for (int fila = 0; fila < getTamano(); fila++) {
            for (int columna = 0; columna < getTamano(); columna++) {
                Celda celda = tablero[fila][columna];
                        if(celda.estaDescubierta() && !celda.tieneMina()){
                            descubiertas++;
                        }
            }

        }
        return descubiertas;
    }

    public void revelarMinas(){
        for (int fila = 0; fila < getTamano(); fila++) {
            for (int columna = 0; columna < getTamano(); columna++) {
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
