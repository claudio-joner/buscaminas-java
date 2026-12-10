# Buscaminas

Juego de Buscaminas por consola, escrito en Java.

## Características

- Tablero cuadrado de 5x5 a 20x20, con al menos un 15 % de minas (8x8 tiene 10).
- Las minas se colocan al azar en la primera jugada, que por eso nunca es una mina.
- Modo un jugador y modo multijugador por turnos (Jugador vs Jugador o Jugador vs CPU).
- Cada jugador elige su nombre y su color (hasta 6 jugadores).
- Apertura automática de celdas vacías (cuando una celda no tiene minas cerca, se abren las vecinas).
- Guardar y recuperar partida (tablero, jugadores y turno) en el archivo `partida.dat`.
- Autoguardado después de cada jugada válida en `autoguardado.dat`, para no perder jugadas si se cierra el programa.

## Requisitos

- JDK 15 o superior (el código usa bloques de texto `"""`).

## Compilar y ejecutar

Desde la raíz del proyecto:

```bash
javac -encoding UTF-8 -d out/production/Buscaminas $(find src -name '*.java')
java -cp out/production/Buscaminas Main
```

En PowerShell:

```powershell
javac -encoding UTF-8 -d out/production/Buscaminas (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp out/production/Buscaminas Main
```

También se puede abrir como proyecto de IntelliJ IDEA y ejecutar `Main`.

## Cómo se juega

1. En el menú principal elige **Nueva Partida** o **Recuperar Partida**.
2. En cada turno elige **Realizar jugada** e ingresa fila y columna (empiezan en 0).
3. El tablero muestra:
   - `-` celda sin descubrir
   - un número: cantidad de minas en las 8 celdas vecinas
   - `*` mina
   - las celdas descubiertas se pintan con el color del jugador que las abrió (usa colores ANSI; si la terminal no puede mostrarlos, el tablero sale sin colores y quedan los puntajes)
4. Ganas al descubrir todas las celdas sin mina. Pierdes si descubres una mina.
   - Contra la CPU: quien pisa una mina hace ganar al rival; con el tablero despejado gana quien abrió más celdas (puede haber empate).
   - Debajo del tablero se muestran los puntajes: las celdas que lleva abiertas cada jugador.
5. Desde el menú de partida puedes **Guardar partida** o **Salir**. Al salir pregunta si quieres guardar.
6. La partida se autoguarda después de cada jugada válida, sin pisar la que guardaste. Si existen las dos, **Recuperar Partida** pregunta cuál cargar. El autoguardado se borra cuando la partida termina.

## Estructura del proyecto

```
src/
├── Main.java
└── com/buscaminas/
    ├── consola/       Consola (entrada por teclado), Terminal (soporte de colores)
    ├── menu/          MenuPrincipal
    ├── juego/         Juego, Tablero, VistaTablero, Celda
    ├── jugadores/     Jugador, JugadorHumano, JugadorCPU, ColorJugador
    └── persistencia/  GestorPartidas
```

## Documentación: diagramas

Los diagramas están en [Mermaid](https://mermaid.js.org/): GitHub y IntelliJ los dibujan solos.

### Diagrama de clases (versión 1.0)

```mermaid
classDiagram
    direction LR

    class MenuPrincipal
    class GestorPartidas {
        +guardar(Juego) boolean
        +autoguardar(Juego) boolean
        +recuperar() Juego
        +recuperarAutoguardado() Juego
        +borrarAutoguardado()
    }
    class Juego {
        -boolean jugando
        -int indiceTurnoActual
        +iniciar()
    }
    class Tablero {
        -int tamano
        -int CANT_MINAS
        -boolean minasPendientes
        +descubrirCelda(fila, columna, color) ResultadoJugada
        +posicionValida(fila, columna) boolean
        +ganoJugador() boolean
        +contarCeldasDescubiertas() int
        +revelarMinas()
        +vista() VistaTablero
    }
    class Celda {
        -boolean mina
        -int minasCercanas
        -boolean descubierta
        +tieneMina() boolean
        +descubrir(color)
    }
    class VistaTablero {
        <<interface>>
        +filas() int
        +columnas() int
        +estaDescubierta(fila, columna) boolean
        +minasCercanas(fila, columna) int
    }
    class Jugador {
        <<abstract>>
        -String nombre
        -int celdasDescubiertas
        +elegirCelda(VistaTablero)* int[]
        +sumarCeldaDescubiertas()
    }
    class JugadorHumano
    class JugadorCPU
    class ColorJugador {
        <<enumeration>>
        ROJO
        VERDE
        AMARILLO
        AZUL
        MAGENTA
        CIAN
    }
    class ResultadoJugada {
        <<enumeration>>
        INVALIDA
        SEGURA
        MINA
    }
    class Consola {
        +leerEntero() int
    }

    MenuPrincipal --> Juego : crea y ejecuta
    MenuPrincipal --> GestorPartidas : recupera
    Juego --> GestorPartidas : guarda
    Juego "1" *-- "1" Tablero
    Juego "1" *-- "2..6" Jugador
    Tablero "1" *-- "n x n" Celda
    Tablero ..> VistaTablero : ofrece
    Tablero ..> ResultadoJugada : devuelve
    Jugador <|-- JugadorHumano
    Jugador <|-- JugadorCPU
    Jugador "1" --> "1" ColorJugador
    Celda "0..*" --> "0..1" ColorJugador : descubierta con
    Jugador ..> VistaTablero : elige con
    MenuPrincipal ..> Consola
    JugadorHumano ..> Consola
```

Notas:
- `Juego`, `Tablero`, `Celda` y `Jugador` son `Serializable`: así se guardan hoy en `partida.dat` y `autoguardado.dat`.
- `JugadorCPU` solo recibe `VistaTablero`, que no expone las minas ocultas.
- En la versión 2 `Celda` y `Jugador` pasan a ser tablas (T-039).

## Flujo de ramas

El proyecto sigue Git Flow:

| Rama | Sale de | Se integra en | Uso |
|---|---|---|---|
| `main` | | | Versiones estables, con etiqueta (`vX.Y`) |
| `dev` | `main` | | Integración (la rama `develop` de Git Flow) |
| `feature/T-NNN-...` | `dev` | `dev` | Una funcionalidad, junto con sus tests |
| `test/T-NNN-...` | `dev` | `dev` | Tareas que son solo tests |
| `release/vX.Y` | `dev` | `main` y `dev` | Probar una versión antes de publicarla |
| `hotfix/T-NNN-...` | `main` | `main` y `dev` | Arreglos urgentes |

- Los cambios se integran con una pull request.
- Antes de integrar, `mvn test` tiene que pasar.

## Tareas

El listado de tareas está en [TAREAS.md](TAREAS.md).
