import com.buscaminas.consola.Terminal;
import com.buscaminas.jugadores.ColorJugador;
import com.buscaminas.menu.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        ColorJugador.activar(Terminal.prepararColores());
        System.out.println("Buscaminas iniciado");

        MenuPrincipal nuevo = new MenuPrincipal();
        nuevo.iniciar();
    }
}