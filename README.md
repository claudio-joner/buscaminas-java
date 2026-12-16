# Buscaminas

Juego de Buscaminas por consola, escrito en Java.

## Características

- Tablero cuadrado de 5x5 a 20x20, con al menos un 15 % de minas (8x8 tiene 10).
- Las minas se colocan al azar en la primera jugada, que por eso nunca es una mina.
- Modo un jugador y modo multijugador por turnos (Jugador vs Jugador o Jugador vs CPU).
- Cada jugador elige su nombre y su color (hasta 6 jugadores).
- Apertura automática de celdas vacías (cuando una celda no tiene minas cerca, se abren las vecinas).
- Partidas guardadas en una base de datos PostgreSQL (tablero, jugadores y turno).
- Varias partidas a la vez: se listan, se recuperan y se borran desde el menú.
- Autoguardado después de cada jugada válida, para no perder jugadas si se cierra el programa.

## Requisitos

- JDK 21.
- PostgreSQL (probado con 18). Sin la base se puede jugar, pero no guardar ni recuperar.
- Maven (el que trae IntelliJ sirve).

## Instalar la base de datos

1. Con un usuario administrador (`postgres`), en pgAdmin o `psql`, crea un usuario y una base que sea suya:

   ```sql
   CREATE USER buscaminas_app WITH PASSWORD 'elige_una_contraseña';
   CREATE DATABASE buscaminas OWNER buscaminas_app;
   REVOKE CONNECT ON DATABASE buscaminas FROM PUBLIC;
   ```

2. Crea las tablas **conectado como ese usuario**, para que quede como dueño:

   ```bash
   psql -h localhost -U buscaminas_app -d buscaminas -f sql/crear_tablas.sql
   ```

   En Windows, si `psql` no está en el `PATH`: `"C:\Program Files\PostgreSQL\18\bin\psql.exe"`.

3. Copia `db.properties.example` como `db.properties` y completa la dirección, el usuario y la contraseña. Git ignora ese archivo.

### Base creada antes de la versión 2.0

Si las tablas ya existían sin la columna `codigo`, ejecuta una sola vez, como el dueño de las tablas:

```bash
psql -h localhost -U buscaminas_app -d buscaminas -f sql/migrar_v2_codigo.sql
```

No borra las partidas guardadas. Las partidas en `.dat` de la versión 1 no se importan.

## Compilar y ejecutar

Desde la raíz del proyecto:

```bash
mvn clean package
java -jar target/buscaminas-2.0.jar
```

El `.jar` incluye el driver de PostgreSQL. El programa busca `db.properties` en la carpeta **desde donde se ejecuta**: para llevar el juego a otro lugar, copia juntos el `.jar` y `db.properties`.

También se puede abrir en IntelliJ como proyecto Maven (para que cargue el driver) y ejecutar `Main`.

Si algo falla al guardar o recuperar, `java -Dbuscaminas.detalle=true -jar target/buscaminas-2.0.jar` muestra el detalle del error.

## Tests

```bash
mvn test
```

Los tests de la base (conexión y CRUD) usan `db-test.properties` (ver `db-test.properties.example`). Crean un esquema temporal y lo borran al terminar; el usuario necesita permiso `CREATE` en esa base. Sin ese archivo se saltan.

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
6. La partida se autoguarda después de cada jugada válida, sin pisar la que guardaste. El autoguardado se borra cuando la partida termina.
7. **Recuperar Partida** muestra la lista de partidas guardadas (guardadas a mano y autoguardados), de la más reciente a la más antigua. Al elegir una puedes recuperarla o borrarla.

## Estructura del proyecto

```
src/
├── Main.java
└── com/buscaminas/
    ├── consola/       Consola (entrada por teclado), Terminal (soporte de colores)
    ├── menu/          MenuPrincipal
    ├── juego/         Juego, Tablero, VistaTablero, Celda
    ├── jugadores/     Jugador, JugadorHumano, JugadorCPU, ColorJugador
    └── persistencia/  Conexion, CRUD (Partida, Jugador, Celda), GestorPartidas, Almacen
sql/                   crear_tablas.sql, migrar_v2_codigo.sql
test/                  tests con JUnit 5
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
- El diagrama es el de la versión 1.0. En la 2.0 las partidas se guardan en la base, con las tablas del diagrama entidad-relación.
- `JugadorCPU` solo recibe `VistaTablero`, que no expone las minas ocultas.

### Base de datos (versión 2.0)

![Diagrama entidad-relación](docs/der.png)

La versión 2.0 agrega a `partida` la columna `codigo`, con `UNIQUE (codigo, tipo)`: identifica una partida entre su guardada a mano y su autoguardado. La imagen todavía no la muestra.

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
