package com.buscaminas.menu;

import com.buscaminas.consola.Consola;
import com.buscaminas.juego.Juego;
import com.buscaminas.juego.Tablero;
import com.buscaminas.jugadores.ColorJugador;
import com.buscaminas.jugadores.Jugador;
import com.buscaminas.jugadores.JugadorCPU;
import com.buscaminas.jugadores.JugadorHumano;
import com.buscaminas.persistencia.GestorPartidas;

import java.util.ArrayList;
import java.util.List;

public class MenuPrincipal {
    private static final int LARGO_MAXIMO_NOMBRE = 15;
    private static final String NOMBRE_CPU = "CPU";

    public void iniciar(){
        int opcion;

        String mensajeMenuPrincipal = "======BUSCAMINAS======" +
                "\n1. Nueva Partida" +
                "\n2. Recuperar Partida" +
                "\n3. Salir" +
                "\nSelecione una opción";

        do {


            System.out.println(mensajeMenuPrincipal);

            opcion = Consola.leerEntero();
            switch (opcion){
                case 1:
                    menuNuevaPartida();
                    break;
                case 2:
                    recuperarPartida();
                    break;
                case 3:
                    System.out.println("Adios...");
                    break;
                default:
                    System.out.println("Opción invalida.");
            }
        }while (opcion != 3);

    }

    /** Carga la partida guardada o el autoguardado; si están los dos, pregunta cuál. */
    private void recuperarPartida() {
        GestorPartidas gestor = new GestorPartidas();

        if (!gestor.existeAutoguardado()) {
            continuar(gestor.recuperar());
        } else if (!gestor.existePartidaGuardada()) {
            continuar(gestor.recuperarAutoguardado());
        } else {
            menuRecuperarPartida(gestor);
        }
    }

    private void menuRecuperarPartida(GestorPartidas gestor) {
        String mensajeRecuperarPartida = "\n--- RECUPERAR PARTIDA ---" +
                "\n1. Partida guardada" +
                "\n2. Autoguardado (última jugada)" +
                "\n3. Volver" +
                "\nSelecione una opción";
        int opcion;

        do {
            System.out.println(mensajeRecuperarPartida);

            opcion = Consola.leerEntero();

            switch (opcion){
                case 1:
                    continuar(gestor.recuperar());
                    return;
                case 2:
                    continuar(gestor.recuperarAutoguardado());
                    return;

                case 3:
                    return;

                default:
                    System.out.println("Opción inválida");
            }

        }while (opcion != 3);
    }

    private void continuar(Juego juego) {
        if (juego != null) {
            juego.iniciar();
        } else {
            System.out.println("No se pudo recuperar la partida.");
        }
    }

    private void menuNuevaPartida() {
        String mensajeNuevaPartida = "\n--- NUEVA PARTIDA ---" +
                "\n1. SinglePlayer" +
                "\n2. Multijugador" +
                "\n3. Volver" +
                "\nSelecione una opción";
        int opcion;

        do {
            System.out.println(mensajeNuevaPartida);

            opcion = Consola.leerEntero();

            switch (opcion){
                case 1:
                    iniciarSinglePlayer();
                    break;
                case 2:
                    menuMultijugador();
                    break;

                case 3:
                    return;

                default:
                    System.out.println("Opción inválida");
            };

        }while (opcion != 3);

    }

    private void menuMultijugador() {
        String mensajeNuevaPartida = "\n--- Multijugador ---" +
                "\n1. Jugador vs Jugador" +
                "\n2. Jugador vs CPU" +
                "\n3. Volver" +
                "\nSelecione una opción";
        int opcion;

        do {
            System.out.println(mensajeNuevaPartida);

            opcion = Consola.leerEntero();

            switch (opcion){
                case 1:
                    iniciarPersonaVsPersona();
                    break;
                case 2:
                    iniciarContraCPU();
                    break;

                case 3:
                    return;

                default:
                    System.out.println("Opción inválida");
            };

        }while (opcion != 3);

    }

    private Tablero pedirTablero() {
        while (true) {
            System.out.println("Tamaño del tablero (de " + Tablero.TAMANO_MINIMO
                    + " a " + Tablero.TAMANO_MAXIMO + "): ");
            int tamano = Consola.leerEntero();
            if (tamano >= Tablero.TAMANO_MINIMO && tamano <= Tablero.TAMANO_MAXIMO) {
                return new Tablero(tamano);
            }
            System.out.println("Tamaño inválido.");
        }
    }

    private Jugador crearJugador(int numero, List<Jugador> anteriores) {
        Jugador jugador = new JugadorHumano(pedirNombre(numero, anteriores));
        jugador.setColor(pedirColor(jugador.getNombre(), anteriores));
        return jugador;
    }

    private List<ColorJugador> coloresLibres(List<Jugador> anteriores) {
        List<ColorJugador> libres = new ArrayList<>(List.of(ColorJugador.values()));
        anteriores.forEach(j -> libres.remove(j.getColor()));
        return libres;
    }

    /** Pide uno de los colores que no eligió otro jugador. */
    private ColorJugador pedirColor(String nombre, List<Jugador> anteriores) {
        List<ColorJugador> libres = coloresLibres(anteriores);

        while (true) {
            System.out.println("Color de " + nombre + ":");
            for (int i = 0; i < libres.size(); i++) {
                ColorJugador color = libres.get(i);
                System.out.println((i + 1) + ". " + color.pintar(color.getNombre()));
            }

            int opcion = Consola.leerEntero();
            if (opcion >= 1 && opcion <= libres.size()) {
                return libres.get(opcion - 1);
            }
            System.out.println("Opción inválida");
        }
    }

    /** Pide un nombre que no esté repetido. Si se deja vacío queda "Jugador N". */
    private String pedirNombre(int numero, List<Jugador> anteriores) {
        while (true) {
            System.out.println("Nombre del jugador " + numero + " (Enter para \"Jugador " + numero + "\"): ");
            String nombre = Consola.leerLinea();
            if (nombre.isEmpty()) {
                nombre = "Jugador " + numero;
            }
            if (nombre.length() > LARGO_MAXIMO_NOMBRE) {
                nombre = nombre.substring(0, LARGO_MAXIMO_NOMBRE).trim();
            }

            String elegido = nombre;
            boolean repetido = anteriores.stream().anyMatch(j -> j.getNombre().equalsIgnoreCase(elegido));
            if (!repetido && !elegido.equalsIgnoreCase(NOMBRE_CPU)) {
                return elegido;
            }
            System.out.println("Ese nombre ya está en uso.");
        }
    }

    private void iniciarSinglePlayer() {
        Tablero tablero = pedirTablero();
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(crearJugador(1, jugadores));
        new Juego(tablero, jugadores).iniciar();
    }

    private void iniciarContraCPU() {
        Tablero tablero = pedirTablero();
        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(crearJugador(1, jugadores));
        Jugador cpu = new JugadorCPU(NOMBRE_CPU);
        cpu.setColor(coloresLibres(jugadores).get(0));
        jugadores.add(cpu);
        new Juego(tablero, jugadores).iniciar();
    }

    private void iniciarPersonaVsPersona() {
        System.out.println("Cantidad de jugadores: ");
        int cantidad = Consola.leerEntero();

        if(cantidad < 2 ){
            System.out.println("Debe haber al menos 2 jugadores.");
            return;
        }

        int maximo = ColorJugador.values().length;
        if (cantidad > maximo) {
            System.out.println("Puede haber como máximo " + maximo + " jugadores, uno por color.");
            return;
        }

        Tablero tablero = pedirTablero();
        List<Jugador> jugadores = new ArrayList<>();

        for (int i = 1 ; i <= cantidad ; i++) {
            jugadores.add(crearJugador(i, jugadores));
        }
        new Juego(tablero, jugadores).iniciar();
    }
}
