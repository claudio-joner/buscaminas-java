package com.buscaminas.jugadores;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorJugadorTest {

    @AfterEach
    void restaurar() {
        ColorJugador.activar(true);
    }

    @Test
    void pintaConCodigosAnsi() {
        assertEquals("\u001B[97;41m 1 \u001B[0m", ColorJugador.ROJO.pintar(" 1 "));
    }

    @Test
    void sinColoresDevuelveElTextoSinCambios() {
        ColorJugador.activar(false);

        assertEquals(" 1 ", ColorJugador.ROJO.pintar(" 1 "));
    }
}
