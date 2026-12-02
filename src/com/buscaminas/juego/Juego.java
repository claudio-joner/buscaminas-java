package com.buscaminas.juego;


import com.buscaminas.consola.Consola;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorCPU;
import com.buscaminas.persistencia.GestorPartidas;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class Juego implements Serializable {
    // Valor fijado para que se sigan pudiendo recuperar las partidas guardadas.
    private static final long serialVersionUID = -8831331546147812356L;

    private Tablero tablero;
    private boolean jugando ;
    private List<Jugador> jugadores;
    private int indiceTurnoActual;
    /** Indica que el autoguardado que hay en disco es de esta partida. */
    private transient boolean autoguardada;


    //SETTERS and GETTERS

    public void setTablero(Tablero tablero) {
        this.tablero = tablero;
    }

    public void setJugando(boolean jugando) {
        this.jugando = jugando;
    }

    public void setJugadores(List<Jugador> jugadores) {
        this.jugadores = jugadores;
    }

    public void setIndiceTurnoActual(int indiceTurnoActual) {
        this.indiceTurnoActual = indiceTurnoActual;
    }

    public void setAutoguardada(boolean autoguardada) {
        this.autoguardada = autoguardada;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public Tablero getTablero() {
        if(tablero == null){

            throw new RuntimeException(
                    "Tablero inexistente"
            );

        }

        return tablero;
    }

    public int getIndiceTurnoActual() {
        return indiceTurnoActual;
    }

    public boolean getJugando() {
        return jugando;
    }



    //CONSTRUCTORES

    public Juego(List<Jugador> jugadores){
        setTablero(new Tablero());
        setJugando(true);
        setJugadores(jugadores);
        setIndiceTurnoActual(0);
    }

    public Juego(Tablero tablero,List<Jugador> jugadores){
        setTablero(tablero);
        setJugando(true);
        setJugadores(jugadores);
        setIndiceTurnoActual(0);
    }

    /** Ejecuta el bucle de la partida (nueva o recuperada). */
    public void iniciar() {
        setJugando(true);

        String menu = """

        ===== MENU PARTIDA =====

        1. Realizar jugada
        2. Guardar partida
        3. Salir

        Seleccione:
        """;

        while(getJugando()){

            mostrarEstado();

            // La CPU juega sin pasar por el menú de partida.
            if (jugadorActual() instanceof JugadorCPU) {
                System.out.println("\nTurno de la CPU");
                realizarJugada();
                continue;
            }

            System.out.println("\nTurno del jugador " + (getIndiceTurnoActual() + 1)
                    + " (" + jugadorActual().nombrePintado() + ")");

            System.out.print(menu);

            int opcion = Consola.leerEntero();

            switch(opcion){

                case 1:
                    realizarJugada();
                    break;

                case 2:
                    guardar();
                    break;

                case 3:
                    salir();
                    break;

                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    /** Muestra el tablero y, debajo, las celdas que lleva abiertas cada jugador. */
    private void mostrarEstado(){
        getTablero().mostrar();
        System.out.println("\nPuntajes: " + getJugadores().stream()
                .map(j -> j.nombrePintado() + " " + j.getCeldasDescubiertas())
                .collect(Collectors.joining(" | ")));
    }

    private void realizarJugada(){

        Tablero tablero = getTablero();

        Jugador jugador = jugadorActual();


        int [] posicion = jugador.elegirCelda(tablero.vista());
        int fila = posicion[0];
        int columna = posicion[1];

        if (jugador instanceof JugadorCPU){
            System.out.println("La CPU elige fila " + fila + ", columna " + columna + ".");
        }


        if (!tablero.posicionValida(fila,columna)){
            System.out.println("Fila o columna invalida, use valores de 0 a " + (tablero.getTamano() - 1) + ".");
            return;
        }

        int descubiertasAntes = tablero.contarCeldasDescubiertas();

        ResultadoJugada resultado = tablero.descubrirCelda(fila,columna,jugador.getColor());

        if (resultado == ResultadoJugada.INVALIDA){
            return;
        }

        if (resultado == ResultadoJugada.MINA){
            tablero.revelarMinas();
            mostrarEstado();
            anunciarMina(jugador);
            setJugando(false);
            descartarAutoguardado();
            return;
        }

        sumarCeldas(jugador, tablero.contarCeldasDescubiertas() - descubiertasAntes);

        if(tablero.ganoJugador()){
            mostrarEstado();
            anunciarTableroDespejado();
            setJugando(false);
            descartarAutoguardado();
        }

        if(getJugando()){
            cambiarTurno();
            // Después de cambiar el turno, para que al recuperar siga el jugador que corresponde.
            autoguardar();
        }
    }

    /** Pregunta si guardar antes de salir. Si se cancela o falla el guardado, la partida sigue. */
    private void salir(){
        String pregunta = """

        ¿Guardar la partida antes de salir?
        1. Sí
        2. No
        3. Cancelar
        """;

        while(true){
            System.out.print(pregunta);

            switch(Consola.leerEntero()){
                case 1:
                    if (!guardar()) {
                        return;
                    }
                    break;

                case 2:
                    break;

                case 3:
                    return;

                default:
                    System.out.println("Opción inválida");
                    continue;
            }

            setJugando(false);
            System.out.println("Saliendo de partida...");
            return;
        }
    }

    /** Guarda la partida en "partida.dat" y avisa si no se pudo. */
    private boolean guardar(){
        boolean guardada = new GestorPartidas().guardar(this);
        if (!guardada) {
            System.out.println("La partida NO se guardó.");
        }
        return guardada;
    }

    private boolean contraCPU(){
        return getJugadores().stream().anyMatch(j -> j instanceof JugadorCPU);
    }

    /** Contra la CPU, quien pisa la mina hace ganar al rival. */
    private void anunciarMina(Jugador jugador){
        if (!contraCPU()) {
            System.out.println("\nMensaje: BOOM... PERDISTE.");
        } else if (jugador instanceof JugadorCPU) {
            System.out.println("\nMensaje: BOOM... la CPU pisó una mina. GANASTE");
        } else {
            System.out.println("\nMensaje: BOOM... PERDISTE. Gana la CPU.");
        }
    }

    /** Contra la CPU, con el tablero despejado gana quien abrió más celdas. */
    private void anunciarTableroDespejado(){
        if (!contraCPU()) {
            System.out.println("\nMensaje: GANASTE");
            return;
        }
        int propias = 0;
        int rivales = 0;
        for (Jugador jugador : getJugadores()) {
            if (jugador instanceof JugadorCPU) {
                rivales += jugador.getCeldasDescubiertas();
            } else {
                propias += jugador.getCeldasDescubiertas();
            }
        }
        System.out.println("\nCeldas abiertas: tú " + propias + ", CPU " + rivales + ".");
        if (propias > rivales) {
            System.out.println("Mensaje: GANASTE");
        } else if (propias < rivales) {
            System.out.println("Mensaje: PERDISTE. Gana la CPU.");
        } else {
            System.out.println("Mensaje: EMPATE");
        }
    }

    private void autoguardar(){
        if (new GestorPartidas().autoguardar(this)) {
            autoguardada = true;
        }
    }

    /** Borra el autoguardado de una partida terminada, sin tocar el de otra partida. */
    private void descartarAutoguardado(){
        if (autoguardada) {
            new GestorPartidas().borrarAutoguardado();
            autoguardada = false;
        }
    }

    /** Anota al jugador las celdas que abrió, incluidas las abiertas en cadena. */
    private void sumarCeldas(Jugador jugador, int cantidad){
        for (int i = 0; i < cantidad; i++) {
            jugador.sumarCeldaDescubiertas();
        }
    }

    private Jugador jugadorActual(){
        return getJugadores().get(getIndiceTurnoActual());
    }

    private void cambiarTurno(){
        setIndiceTurnoActual( (getIndiceTurnoActual() + 1) % getJugadores().size());
    }
}
