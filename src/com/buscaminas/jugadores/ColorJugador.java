package com.buscaminas.jugadores;

/** Colores que puede elegir un jugador. Se pintan como fondo con secuencias ANSI. */
public enum ColorJugador {
    ROJO("Rojo", "97;41"),
    VERDE("Verde", "30;42"),
    AMARILLO("Amarillo", "30;43"),
    AZUL("Azul", "97;44"),
    MAGENTA("Magenta", "97;45"),
    CIAN("Cian", "30;46");

    private final String nombre;
    private final String codigo;

    ColorJugador(String nombre, String codigo) {
        this.nombre = nombre;
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    /** Devuelve el texto con este color de fondo. */
    public String pintar(String texto) {
        return "\u001B[" + codigo + "m" + texto + "\u001B[0m";
    }
}
