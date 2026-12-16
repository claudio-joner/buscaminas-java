# Bitácora

Registro de lo hablado y realizado en el proyecto.

## Sesión 2026-11-19

### 1. Lectura del proyecto
- Se revisó todo el código (8 clases en `com.buscaminas`) y se hizo un resumen.
- Problemas detectados: recuperar partida incompleto, `break` faltante en `menuMultijugador`, bucle de juego dentro del constructor de `Juego`, `Scanner` no serializable, entrada sin validar, constantes 8 y 64 fijas, campos sin uso.

### 2. Recuperación de partida (T-001)
- `GestorPartidas` guarda y recupera el `Juego` completo (tablero, jugadores y turno) en `partida.dat`.
- `Juego`: el constructor ya no arranca el bucle; nuevo método `iniciar()`.
- `Scanner` de `Juego` y `JugadorHumano` pasan a `transient` y se crean cuando hacen falta.
- `MenuPrincipal`: la opción "Recuperar Partida" carga y ejecuta la partida; se quitó `menuPartidaGuardada`.
- Corregido el `break` faltante en `menuMultijugador`.
- Compila sin errores. No se probó el ciclo guardar y recuperar en ejecución.
- Los `partida.dat` del formato anterior ya no se pueden recuperar.

### 3. Aclaración
- Se explicó qué significa `transient`: el campo se omite al serializar y queda en `null` al recuperar.

### 4. Commits
Rama `feature/jugadores`:
- `e19b70b` GestorPartidas guarda y recupera el Juego completo
- `50d9cbb` Separar iniciar() del constructor de Juego y marcar Scanner como transient
- `6cb7ea5` Conectar la opción Recuperar Partida del menú y corregir break en multijugador
- `9955643` Agregar archivo TAREAS.md con listado de tareas
- `3a49315` Agregar README y marcar T-002 como hecha
- `675a373` Agregar tareas T-003 a T-012 surgidas de la revisión de la PR
- `a27dc77` Agregar bitácora del proyecto

Los commits van sin atribución de Claude Code (pedido del usuario).

### 5. Documentación
- `TAREAS.md`: formato `T-NroTarea | Estado | Descripción`, estados `Pendiente`, `En curso`, `Hecha`.
- `README.md` (T-002): descripción, requisitos (JDK 15+), compilar y ejecutar, cómo se juega, estructura. Los comandos de compilación del README no se probaron tal como están escritos.

### 6. Pull request
- Se redactó la descripción de la PR de `feature/jugadores`.
- Push de la rama a `origin` (`6cb7ea5..3a49315`).
- PR #8 "Feature/jugadores": ya está cerrada y mergeada (2026-11-20), sin comentarios. Se mergeó solo hasta `6cb7ea5`: los commits de documentación (`TAREAS.md`, `README.md`) quedaron fuera y `main` no los tenía. `gh` no está instalado; se consultó por la API pública de GitHub.
- Se escribieron comentarios de revisión del código y se convirtieron en tareas T-003 a T-012.

### 7. Rama de documentación
- Al intentar llevar los commits a una rama nueva desde `main`, el cherry-pick de solo dos commits dio conflicto: `main` no tenía `TAREAS.md`. Se abortó y se rehizo con los cuatro commits de documentación.
- Rama `docs/tareas-bitacora` creada desde `origin/main` y subida al remoto, con hashes nuevos:
  - `62f0252` Agregar archivo TAREAS.md con listado de tareas
  - `46572cc` Agregar README y marcar T-002 como hecha
  - `f27e7d6` Agregar tareas T-003 a T-012 surgidas de la revisión de la PR
  - `4c89280` Agregar bitácora del proyecto
- Los hashes de la sección 4 corresponden a `feature/jugadores`; los de esta sección son los que quedan en la rama nueva.

### 8. PR de documentación y tareas de tests
- Se redactó la descripción de la PR de `docs/tareas-bitacora` y se abrió contra `main` (PR #9, mergeada). `gh` no está instalado, así que la PR se creó desde el navegador.
- Después se mergeó también la PR #10 de `feature/jugadores`. `main` quedó en `b4e5543` con `README.md`, `TAREAS.md` y `BITACORA.md`.
- Se agregaron a `TAREAS.md` las tareas de tests T-013 a T-023: JUnit 5, `Celda`, `Tablero` (construcción, `posicionValida`, `descubrirCelda`, `abrirCeros`, `ganoJugador` y `revelarMinas`), `Jugador` y `JugadorHumano`, `Juego`, `GestorPartidas` y `MenuPrincipal`. Solo se agregaron como tareas; no se escribió ningún test.

### 9. Revisión de ramas
Tras `git fetch --prune`, todas las ramas locales y remotas están completamente incluidas en `main` (no tienen commits propios sin mergear):
- `dev`, `feature/recuperar-partida`, `feature/reorganizar-menu-juego`: antiguas, ya mergeadas.
- `docs/tareas-bitacora`: mergeada con la PR #9.
- `feature/jugadores`: mergeada; la local está 11 commits por detrás de la remota.
- `master`: rama local sin remoto, apunta al mismo commit que `docs/tareas-bitacora` (`4078813`).
- Decisiones del usuario: se borraron, locales y remotas, `feature/recuperar-partida`, `feature/reorganizar-menu-juego`, `docs/tareas-bitacora` y `feature/jugadores` (`git branch -d` confirmó que estaban mergeadas). Se conservaron `dev` y `master`.

### 10. T-013: configuración de JUnit 5
- Rama `feature/junit-setup`, creada desde `main`.
- Se agregó `pom.xml` (Maven) manteniendo la estructura actual: `sourceDirectory` = `src` y `testSourceDirectory` = `test`, sin mover archivos. Java 21, JUnit Jupiter 5.12.2 y surefire 3.5.2.
- Nueva carpeta `test/` con estructura espejo de `src` y un test de prueba, `test/com/buscaminas/juego/CeldaTest.java` (se ampliará en T-014).
- `mvn test` desde la CLI: 1 test, 0 fallos, `BUILD SUCCESS`. Se usó el Maven que descarga IntelliJ en `~/.m2/wrapper`; `mvn` no está en el PATH.
- `.gitignore`: se agregó `target/`. Un primer intento lo pegó a la línea `.DS_Store` (el archivo no terminaba en salto de línea) y se corrigió.
- No se verificó la importación del proyecto en IntelliJ.

### 11. Tareas T-009, T-010, T-014 a T-016, T-018 a T-020 y T-022
- T-009: `Tablero` usa las constantes públicas `FILAS` y `COLUMNAS` (8) y `FILAS * COLUMNAS - CANT_MINAS` en lugar del 8 y el 64 fijos. El encabezado de `mostrar()` sigue escrito a mano.
- T-010: se quitaron los imports sin usar en `Tablero` y el campo `encontrada` en `Celda`. Los `partida.dat` guardados antes de este cambio ya no se pueden recuperar.
- Tests nuevos en `test/` (sin tocar el código del juego): `CeldaTest` (T-014), `TableroTest` (T-015, T-016, T-018, T-019), `JugadorHumanoTest` (T-020) y `GestorPartidasTest` (T-022).
- `TableroTestUtil` arma tableros con minas en posiciones conocidas usando reflexión.
- `GestorPartidasTest` respalda y restaura el `partida.dat` del directorio actual para no pisar una partida real.
- `mvn test`: 67 tests, 0 fallos, `BUILD SUCCESS`.

## Sesión 2026-11-30

### 12. Test del ciclo guardar y recuperar
- Nuevo `test/com/buscaminas/juego/CicloGuardarRecuperarTest.java` con 4 tests, sin tocar el código del juego:
  - La partida recuperada continúa donde se guardó (jugadas, jugadores y turno).
  - Las jugadas sin guardar no se recuperan.
  - Se puede perder en una partida recuperada.
  - Se puede ganar en una partida recuperada.
- La entrada por consola se simula entregando una línea por lectura, porque el juego usa varios `Scanner` sobre `System.in` (T-006).
- Respalda y restaura el `partida.dat` del directorio actual.
- `mvn test`: 71 tests, 0 fallos, `BUILD SUCCESS`.
- No cubre teclear en una terminal real ni cerrar el programa y volver a abrirlo antes de recuperar.

### 13. Pull request #12
- Se actualizó la descripción con el test nuevo y se mergeó en `main` (`959c719`).

### 14. Tareas nuevas y análisis
- Agregadas T-024 (mensaje "Turno del jugador N") y T-025 (análisis y elección del modo Jugador vs CPU).
- T-003, situación actual: una posición fuera de rango no consume turno, pero una celda ya descubierta sí. Propuesta sin decidir: que `descubrirCelda` devuelva un resultado (`INVALIDA`, `SEGURA`, `MINA`) en lugar de un `boolean`.
- T-025, hallazgos para implementar T-012:
  - La opción "Jugador vs CPU" del menú solo imprime un texto.
  - `elegirCelda()` no recibe el tablero: la CPU necesita una vista de solo lectura, sin acceso a las minas ocultas.
  - El turno de la CPU debe jugarse sin mostrar el menú de partida.
  - Los mensajes de fin de partida no dicen quién ganó.
- T-025, propuesta sin decidir: primero una CPU que elige al azar entre las celdas tapadas y después un nivel con deducción, elegible desde el menú. Pisar una mina hace ganar al rival; si se despeja el tablero, gana quien descubrió más celdas (requiere T-004).

### 15. Decisiones del usuario
- T-003: opción A, `descubrirCelda` devuelve `INVALIDA`, `SEGURA` o `MINA`.
- T-012: la CPU se implementa primero en nivel Normal.
- Quién gana contra la CPU: se acepta la regla propuesta (requiere T-004).
- Con esto T-025 queda hecha.

### 16. T-024: mensaje de turno
- Rama `feature/turnos`, creada desde `main`.
- `Juego.iniciar()` muestra "Turno del jugador N" entre el tablero y el menú de partida; se repite cada vez que vuelve el menú.
- Se quitó el mensaje "Turno de: nombre" de `JugadorHumano`.
- `CicloGuardarRecuperarTest` comprueba la secuencia de turnos y que el mensaje salga antes del menú.
- `mvn test`: 71 tests, 0 fallos, `BUILD SUCCESS`.

### 17. Pull request #13
- "Mostrar el turno del jugador antes del menú de partida (T-024)", mergeada en `main` (`4da2a40`).
- Pedido del usuario: los nombres de rama incluyen el número de tarea.

### 18. T-003: jugada inválida
- Rama `feature/T-003-jugada-invalida`, creada desde `main`.
- Nuevo enum `ResultadoJugada` (`INVALIDA`, `SEGURA`, `MINA`); `Tablero.descubrirCelda` lo devuelve en lugar de un `boolean`.
- `Juego` no cambia de turno si la jugada es `INVALIDA`: se vuelve al menú de partida con el mismo jugador.
- Tests nuevos en `JuegoJugadaTest` (celda ya descubierta, posición fuera del tablero y mina). `ConsolaSimulada` se separó a su propio archivo para compartirla.
- `mvn clean test`: 74 tests, 0 fallos, `BUILD SUCCESS`.
- Al cambiar la firma de `descubrirCelda` cambia el `serialVersionUID` de `Tablero`: los `partida.dat` guardados antes de este cambio ya no se pueden recuperar.

## Sesión 2026-12-01

### 19. Pull request #14
- La PR de T-003 está mergeada en `main` (`8dba9ae`).

### 20. T-004: celdas descubiertas por jugador
- Rama `feature/T-004-celdas-por-jugador`.
- Nuevo método `Tablero.contarCeldasDescubiertas()` (celdas sin mina abiertas); `ganoJugador()` lo reutiliza.
- `Juego` suma al jugador, con `sumarCeldaDescubiertas()`, las celdas que abre en cada jugada, incluidas las abiertas en cadena. Una jugada inválida o una mina no suman.
- El conteo todavía no se muestra en pantalla.
- Se fijó el `serialVersionUID` de `Tablero` al valor que ya tenía, comprobado con `serialver`, para que agregar el método no impida recuperar los `partida.dat`. No se probó con un archivo guardado antes del cambio.
- En una partida guardada antes de este cambio, las celdas ya abiertas no se atribuyen a ningún jugador.
- Tests nuevos en `JuegoJugadaTest`. `mvn clean test`: 79 tests, 0 fallos, `BUILD SUCCESS`.

### 21. Pedidos nuevos del usuario
- Tener los tests en una rama para tests y seguir Git Flow y sus buenas prácticas (T-027).
- Autoguardado, porque cerrar el programa sin guardar pierde las jugadas (T-026).
- Se agregaron como tareas; no se cambiaron ramas ni se implementó el autoguardado.

### 22. Decisiones del usuario
- T-027: se usa el esquema de ramas propuesto (`main`, `dev`, `feature/`, `test/`, `release/`, `hotfix/`).
- T-026: se autoguarda después de cada jugada.

### 23. T-027: Git Flow
- La rama local `dev` se adelantó hasta `origin/main` (`8dba9ae`). `origin/dev` todavía no se actualizó.
- El esquema quedó descrito en el README, sección "Flujo de ramas".

### 24. T-026: autoguardado
- Rama `feature/T-026-autoguardado`, creada desde `feature/T-004-celdas-por-jugador` porque T-004 todavía no está integrada en `dev`.
- Después de cada jugada válida se guarda en `autoguardado.dat`, sin tocar `partida.dat`. Se escribe en un archivo temporal y se renombra.
- El autoguardado se borra al ganar o perder, solo si es de esa partida. Caso no cubierto: si se recupera la partida guardada y termina en la primera jugada, el autoguardado anterior queda.
- "Recuperar Partida" carga el archivo que exista; si están los dos, pregunta cuál.
- Se fijó el `serialVersionUID` de `Juego` al valor que ya tenía, para no invalidar las partidas guardadas.
- `.gitignore`: se agregaron los archivos de partidas.
- Tests: nuevo `AutoguardadoTest`; `RespaldoDePartidas` reemplaza el respaldo repetido en cada clase. `mvn clean test`: 91 tests, 0 fallos, `BUILD SUCCESS`.
- Prueba con el programa real: se hizo una jugada, se mató el proceso y al reabrirlo se recuperó el mismo tablero.

### 25. Commits y push
- Se subieron `dev` (`043a69d..8dba9ae`), `feature/T-004-celdas-por-jugador` y `feature/T-026-autoguardado`.
- Commits en `feature/T-026-autoguardado`:
  - `17f3856` Describir el flujo de ramas Git Flow en el README (T-027)
  - `df5b3ac` Autoguardar la partida después de cada jugada válida (T-026)
  - `b053e25` Agregar tests del autoguardado (T-026)
- T-026 y T-027 quedan hechas.

### 26. Pull requests #15 y #16
- #15 (T-004) y #16 (T-026 y T-027) se mergearon en `dev`, en ese orden. `dev` quedó en `669f78f`, con 91 tests y 0 fallos.

### 27. Release v0.3
- Rama `release/v0.3`, creada desde `dev`.
- `pom.xml`: la versión pasa de `1.0-SNAPSHOT` a `0.3`.
- `mvn clean test`: 91 tests, 0 fallos, `BUILD SUCCESS`.
- Los comandos de compilación del README funcionan en bash y PowerShell, y el código compila con `--release 15`.
- Pruebas con el programa real, con entrada automatizada:
  - Se recupera el autoguardado después de matar el proceso.
  - Con partida guardada y autoguardado, el menú pregunta y cada opción carga el archivo que corresponde.
  - Se recupera una partida guardada con `main` (`8dba9ae`).
- Una partida guardada con `v0.2` no se puede recuperar: el programa muestra el error y vuelve al menú.
- No se probó a mano cerrando la ventana de la consola.

### 28. Publicación de v0.3
- La PR #17 (`release/v0.3`) se mergeó en `main` (`c256d9b`).
- Se creó la etiqueta anotada `v0.3` sobre `c256d9b` y se subió a `origin`.

## Sesión 2026-12-02

### 29. Pull request #18
- `release/v0.3` se mergeó en `dev` (`f387239`). Las ramas ya integradas no aparecen en local ni en el remoto.

### 30. T-006 y T-005: entrada por consola
- Rama `feature/T-006-scanner-compartido`, creada desde `dev`; incluye las dos tareas, en commits separados.
- Nueva clase `com.buscaminas.consola.Consola`, con el único `Scanner` sobre `System.in`. La usan `MenuPrincipal`, `Juego` y `JugadorHumano`. Solo crea otro `Scanner` si `System.in` se reemplaza (tests).
- `Consola.leerEntero()` avisa "Entrada inválida, escribe un número.", descarta el resto de la línea y vuelve a leer, sin repetir el menú.
- Los `serialVersionUID` de las clases que se guardan no cambiaron (comprobado con `serialver`).
- `ConsolaSimulada` ahora entrega toda la entrada en un solo flujo. Nuevo `ConsolaTest`.
- `mvn clean test`: 95 tests, 0 fallos, `BUILD SUCCESS`.
- Prueba con el programa real, con entrada redirigida: el texto se rechaza en los menús y en la cantidad de jugadores.
- Sin cambios: si la entrada se termina (fin de archivo), el programa sigue cerrando con `NoSuchElementException`.

### 31. Pull request #19
- La PR de T-006 y T-005 se mergeó en `dev` (`ff5420a`).

### 32. Pedido del usuario
- Hacer la mayor cantidad de tareas sin commit ni push; al terminar, entregar un resumen con los comandos de commit y push y los links de las PR.

### 33. Tests pendientes (T-017, T-021 y T-023)
- Rama `test/T-017-tests-pendientes`.
- Nuevos `TableroDescubrirCeldaTest`, `JuegoTest` y `MenuPrincipalTest`.

### 34. Guardado y primera jugada (T-008, T-007 y T-011)
- Rama `feature/T-008-guardado-y-primera-jugada`, encadenada a la de tests.
- T-008: `GestorPartidas.guardar` devuelve `boolean`; la partida avisa "La partida NO se guardó."
- T-007: al salir se pregunta si guardar (Sí, No, Cancelar). Se pregunta siempre. Si el guardado falla, no se sale.
- T-011: las minas se colocan en la primera jugada, excluyendo la celda elegida (solo esa celda es segura, no sus vecinas). Las partidas guardadas antes conservan sus minas.

### 35. T-012: Jugador vs CPU
- Rama `feature/T-012-cpu`, encadenada a la anterior.
- `JugadorCPU` (nivel Normal) y `VistaTablero`, una vista de solo lectura sin acceso a las minas. `elegirCelda` recibe la vista.
- El turno de la CPU se juega sin menú. Mensajes de fin de partida según las reglas decididas en T-025.
- Se fijaron los `serialVersionUID` de `Jugador` y `JugadorHumano` a los valores que tenían. Una partida guardada con `dev` (`ff5420a`) se recupera.
- `mvn clean test`: 433 tests, 0 fallos (incluye tests repetidos).
- Prueba con el programa real, con entrada redirigida: la CPU juega su turno.

### 36. Pull requests #20, #21 y #22
- Tests, guardado y primera jugada, y CPU se mergearon en `dev`, en ese orden. `dev` quedó en `f4f8a9b`.

### 37. Release v0.4
- Rama `release/v0.4`, creada desde `dev`.
- `pom.xml`: la versión pasa de `0.3` a `0.4`.
- `mvn clean test`: 433 tests, 0 fallos, `BUILD SUCCESS`.
- Los comandos de compilación del README funcionan en bash y PowerShell, y el código compila con `--release 15`.
- Pruebas con el programa real, con entrada automatizada:
  - Se recupera el autoguardado después de matar el proceso.
  - Se guarda al salir, se rechaza el texto y, con los dos archivos, el menú pregunta cuál recuperar.
  - Se recupera una partida guardada con `v0.3`.
  - 15 partidas contra la CPU con jugadas al azar terminaron con un ganador (todas por una mina).
- No se probó tecleando en una terminal ni cerrando la ventana de la consola.

### 38. Publicación de v0.4
- `release/v0.4` se mergeó en `dev` (PR #23, `2c771f7`) y en `main` (PR #24, `7ab930d`).
- La etiqueta `v0.4` está en `origin`, sobre `7ab930d`.
- Revisión posterior: `main` y `dev` tienen el mismo contenido y los tests sobre una copia de `main` dan 433, 0 fallos.

### 39. Tareas nuevas
- El usuario pidió: nombres de los jugadores, color por jugador, ancho del tablero configurable, celdas pintadas según quién las descubrió y resumen de puntajes.
- Se agregaron como T-028 a T-032. No se implementó ninguna.
- Observaciones para implementarlas:
  - T-030: `mostrar()` tiene el encabezado escrito a mano, y la cantidad de minas (10) y el mensaje "use valores de 0 a 7" son fijos. Cambiar `COLUMNAS` de constante a dato de la partida afecta las partidas guardadas.
  - T-031: hoy `Celda` no registra quién la descubrió; hace falta guardarlo sin invalidar las partidas guardadas.
  - T-032: el conteo por jugador ya existe (T-004), pero solo se muestra al despejar el tablero contra la CPU.
- Sin decidir:
  - T-029: si cada jugador elige su color o se asigna automáticamente.
  - T-030: si cambia solo el ancho o también el alto, qué límites tiene y cuántas minas lleva.
  - T-031: si se pintan las celdas de todos los jugadores o solo las del que tiene el turno.
  - T-032: si se muestra siempre en cada turno o como opción del menú de partida.

### 40. Decisiones del usuario
- Cada jugador elige su color.
- El tablero es siempre cuadrado, con un 15 % de minas como mínimo.
- Las celdas se pintan con el color de quien las descubrió, las de todos los jugadores.
- Puntajes debajo del tablero en cada turno (propuesta que el usuario dejó sin cambios).

### 41. T-028 a T-032
- Rama `feature/T-028-jugadores-colores-y-tablero`, creada desde `feature/T-028-registrar-tareas` (`95103f3`).
- T-028: se pide el nombre de cada jugador. Vacío queda "Jugador N", máximo 15 caracteres, sin repetidos y sin "CPU".
- T-032: "Puntajes: ..." debajo del tablero en cada turno y al terminar.
- T-029: enum `ColorJugador` con 6 colores ANSI; no se repiten, así que hay un máximo de 6 jugadores. La CPU toma el primer color libre.
- T-031: `Celda` guarda el color de quien la descubrió. Se fijó su `serialVersionUID`.
- T-030: se pide el tamaño, de 5 a 20 (límites elegidos al implementar). Minas: 15 % redondeado hacia arriba (8x8 sigue con 10).
- `mvn clean test`: 468 tests, 0 fallos (incluye tests repetidos).
- Prueba con el programa real, con entrada redirigida: se recupera una partida guardada con `v0.4` y se juega contra la CPU en un tablero de 12x12.
- No se probó cómo se ven los colores en una consola, ni nombres con acentos tecleados en una terminal.

## Sesión 2026-12-03

### 42. Revisión antes de la V1
- La PR #26 (T-028 a T-032) está mergeada en `dev` (`38b65f3`).
- `mvn clean test`: 468 tests, 0 fallos, `BUILD SUCCESS`.

### 43. Prueba a mano en PowerShell
- El usuario probó el programa: no se ven los colores ni los acentos, y los colores que no se ven afectan también al tablero.
- Se agregó como T-033.

### 44. T-033: colores y acentos en PowerShell
- Rama `feature/T-033-consola-windows`, creada desde `origin/dev`.
- Causas: la consola clásica de Windows no interpreta ANSI hasta activarlo, y lo tecleado llega en la página 850 mientras Java lo leía como UTF-8.
- `Terminal.prepararColores()` activa ANSI ejecutando `cmd /c` sobre la consola. Si falla, o con `TERM=dumb`, el juego sale sin colores y quedan los puntajes (pedido del usuario: no marcar las celdas de otra forma).
- `Consola` usa la codificación de la consola cuando hay una terminal.
- `mvn clean test`: 470 tests, 0 fallos, `BUILD SUCCESS`.
- Probado en una ventana real de PowerShell con teclas inyectadas: se ven los colores y "José Ñandú".
- El usuario lo probó y confirmó que se ve bien.
- Sin probar: Ubuntu.

### 45. Merges de T-033
- La PR #27 se mergeó en `dev` (`82bd011`).
- La PR #28 mergeó la rama de la feature directo en `main` (`00eb88d`), fuera del flujo Git Flow. `main` y `dev` quedaron con el mismo contenido.

### 46. Release v1.0
- Rama `release/v1.0`, creada desde `dev`.
- `pom.xml`: la versión pasa de `0.4` a `1.0`. README: los comandos de compilación llevan `-encoding UTF-8`.
- `mvn clean test`: 470 tests, 0 fallos, `BUILD SUCCESS`.
- El código compila con `--release 15` y con `javac` desde bash y PowerShell.
- Pruebas con el programa real:
  - Se recupera el autoguardado después de matar el proceso, con el mismo tablero.
  - Se recupera una partida guardada con `v0.4`.
  - 20 corridas contra la CPU llegaron a un resultado.
  - En una ventana de PowerShell se ven los colores y "José Ñandú".
- Sin probar: Ubuntu. No se genera un `.jar` ejecutable.

### 47. Merges de la release v1.0
- `release/v1.0` se mergeó en `main` (PR #29, `4eb7c38`) y en `dev` (PR #30, `4c0ba77`). Las dos ramas tienen el mismo contenido.
- La etiqueta `v1.0` todavía no existe.

### 48. T-034: cierre de la V1
- Pedido del usuario: comandos para actualizar las ramas locales y crear la etiqueta `v1.0`, y cómo generar el `.jar`; todo como tarea nueva.
- Rama `feature/T-034-publicar-v1`, creada desde `origin/dev`.
- Prueba del `.jar` con `javac` y la herramienta `jar` del JDK 21, en una carpeta temporal: `java -jar` abre el menú y sale. No se probó una partida ni los colores desde el `.jar`.
- El `pom.xml` no define la clase principal, así que el `.jar` de `mvn package` no se abriría con `java -jar`.

### 49. T-034 hecha
- El usuario actualizó `main` y `dev` (coinciden con `origin`) y creó y subió la etiqueta `v1.0`, sobre `4eb7c38`.
- El usuario generó el `.jar` en `out/jar/Buscaminas.jar` y confirmó que funciona bien. El primer intento falló por ejecutar los comandos en la carpeta de arriba del repositorio.
- El doble clic no sirve por ser un juego de consola. Se propuso un `Buscaminas.bat`; no se probó ni se agregó al proyecto.

### 50. Merge de T-034 en `dev`
- La PR #31 se mergeó en `main` (`8b0431c`) y la #32 llevó los mismos cambios a `dev` (`365a201`). Las dos ramas tienen el mismo contenido.

### 51. Plan de versiones (T-035)
- Pedido del usuario: V2 con base de datos (clase de conexión y CRUD, sin patrones), V3 en capas con Hibernate y después JPA, V4 con front y back, V5 con microservicios.
- Desde ahora el usuario escribe el código; Claude explica qué hace.
- Al terminar cada versión, preguntas teóricas y prácticas.
- Se registraron las tareas T-035 en adelante. En el equipo hay PostgreSQL 18 corriendo.
- Ramas: el usuario pidió dejar solo `main`, `testing`, `dev` y `release/v1.0`, y también dijo que todavía no se borra ninguna. No se borró nada.

## Sesión 2026-12-06

### 52. Cierre de T-035 y carpeta de conceptos
- La PR #33 (T-035) está mergeada en `dev` (`88c16ba`).
- El usuario pidió teoría antes de escribir cada parte del código. Se creó `E:\Proyectos\JAVA\Conceptos`, fuera del repositorio, con un archivo por área: `bd.md` (completo para la V2), `herramientas.md`, y `back.md`, `front.md`, `deploy.md` y `microservicios.md` pendientes.

### 53. T-036 hecha: ramas
- Con la confirmación del usuario se comprobó que ninguna rama a borrar tenía commits sin mergear en `dev` ni en `main`.
- Se borraron, locales y en `origin`: 8 ramas `feature/`, `test/T-017-tests-pendientes` y `release/v0.4`. También la `master` local.
- Se creó `testing` desde `dev` (`88c16ba`) y se subió a `origin`.
- Quedan `main`, `dev`, `testing` y `release/v1.0`.

### 54. T-037 hecha: entorno
- JDK 21.0.10: bien (`java` y `javac`).
- PostgreSQL 18.6: el servicio `postgresql-x64-18` está en ejecución (inicio automático) y el puerto 5432 responde.
- `psql` y pgAdmin 4 están instalados, pero `psql` no está en el `PATH`: queda en `C:\Program Files\PostgreSQL\18\bin`.
- Maven no está en el `PATH`. Hay uno incluido en IntelliJ (`plugins\maven\lib\maven3`).
- Decisión del usuario: no tocar el `PATH`. Se usa Maven desde IntelliJ y `psql` con la ruta completa.

## Sesión 2026-12-08

### 55. PR de T-036 y T-037
- La PR #35 se había mergeado en `main` y no en `dev`. Se corrigió con la PR #36, mergeada en `dev` (`683a6c3`).

### 56. T-038 hecha: driver JDBC
- Rama `feature/T-038-driver-jdbc`. El usuario escribió los cambios del `pom.xml`: driver de PostgreSQL 42.7.15 con `scope` `runtime` y la versión en la propiedad `postgresql.version`.
- Desde IntelliJ fallaban 2 tests con nombres acentuados porque corrían con `file.encoding=IBM850`; desde la terminal pasaban. Se fijó `-Dfile.encoding=UTF-8` en `surefire`.
- El usuario ejecutó los 470 tests y pasan.
- IntelliJ está abierto en la carpeta de arriba del repositorio; el proyecto se agregó con "Add as Maven Project".
- Se agregó la tarea T-079 (limpiar archivos sobrantes).
- En `Conceptos` se creó `generales.md` (dependencias de Maven, codificación y classpath).

### 57. PR #37 de T-038
- La PR #37 (`feature/T-038-driver-jdbc`) está mergeada en `dev` (`485d34e`).

## Sesión 2026-12-09

### 58. Inicio de T-039
- Rama `feature/T-039-modelo-de-datos`, creada desde `origin/dev` (`485d34e`).
- Entidades que hoy guarda `Juego`: partida (turno y si se está jugando), jugadores (nombre, color, celdas descubiertas, humano o CPU) y celdas (mina, minas cercanas, descubierta, color de quien la abrió). Tamaño del tablero: `Tablero.FILAS`/`COLUMNAS` y 15 % de minas.

## Sesión 2026-12-10

### 59. DER y T-040: bases y usuarios
- El DER se generó como imagen en `docs/der.png` (aprobado por el usuario). A pedido del usuario no va dentro del README.
- El usuario creó desde pgAdmin las bases `buscaminas` (usuario `buscaminas_app`) y `buscaminas_dev` (usuario `buscaminas_dev`), y registró una conexión por usuario.
- Probó que la conexión funciona. Queda por revisar el `REVOKE CONNECT` de `buscaminas`, que hay que repetir porque la base se volvió a crear.
- En `Conceptos/bd.md` se agregó la sección 4.1 (usuarios, permisos y conexión remota).

### 60. T-041: script de tablas
- La PR #38 (T-039 y T-040) está mergeada en `dev` (`6e499f4`).
- Rama `feature/T-041-script-sql`, creada desde `origin/dev`.
- A pedido del usuario, Claude escribió `sql/crear_tablas.sql` con las tablas `partida`, `jugador` y `celda`.
- El usuario informó que creó las tablas. Claude no las revisó en la base.
- Se evaluó dar a `celda` un `id` propio como clave primaria. Se deja para más adelante; queda la clave compuesta del DER.

### 61. T-079 hecha: limpieza
- La PR #39 (T-041) está mergeada en `dev` (`a95b23f`).
- El usuario borró los archivos sobrantes. La carpeta de arriba del repositorio solo contiene el repositorio.
- Dentro del repositorio quedan `.idea` y un `partida.dat`, ambos ignorados por Git.

### 62. T-042 hecha: configuración de la conexión
- Rama `feature/T-042-configuracion-conexion`, creada desde `origin/dev`.
- El usuario agregó `db.properties` al `.gitignore` y creó `db.properties` (local, base `buscaminas_dev`) y `db.properties.example` (versionado, con valores falsos). La lectura desde Java queda para T-043.
- Se comprobó con `git check-ignore` que Git ignora `db.properties`.

## Sesión 2026-12-15

### 63. T-043 hecha: clase `Conexion`
- La PR #40 (T-042) está mergeada en `dev` (`fb26675`).
- Rama `feature/T-043-conexion`. A pedido del usuario, Claude escribió `src/com/buscaminas/persistencia/Conexion.java`: `Conexion.abrir()` lee `db.properties` y devuelve una `Connection` nueva, sin patrones.
- Probado contra `buscaminas_dev` con una clase temporal: conecta y responde. `mvn clean test`: 470 tests, 0 fallos. No se agregaron tests (T-051).
- Las tablas de `buscaminas_dev` tienen como dueño a `postgres` y el usuario `buscaminas_dev` no puede leer ni insertar. Falta cambiar el dueño antes de T-044. La base `buscaminas` no se revisó.
- La teoría se agregó en `Conceptos/bd.md`, sección 5.

### 64. Permisos de las tablas
- El usuario no pudo ejecutar los `ALTER` (no entró con `postgres`) y pidió arreglarlo en todas las bases.
- En `buscaminas_dev`, Claude borró `partida`, `jugador` y `celda` y las volvió a crear con `sql/crear_tablas.sql` como `buscaminas_dev`. Las tres quedaron a su nombre, con `SELECT`, `INSERT`, `UPDATE` y `DELETE`.
- `buscaminas` es de `buscaminas_app`. Claude no tiene esa contraseña: falta que el usuario ejecute el mismo arreglo.

### 65. T-044 hecha: CRUD de jugadores
- A pedido del usuario, Claude escribió `persistencia/FilaJugador.java` y `persistencia/CrudJugador.java`.
- Probado contra `buscaminas_dev` con una clase temporal (crear, leer, listar, actualizar, borrar, duplicado e id inexistente); la partida de prueba se borró. `mvn clean test`: 470 tests, 0 fallos. No se agregaron tests (T-051).
- La teoría se agregó en `Conceptos/bd.md`, sección 7.

### 66. T-045 hecha: CRUD de partidas
- A pedido del usuario, Claude escribió `persistencia/CrudPartida.java`, `FilaPartida.java` y `TipoPartida.java`.
- Probado contra `buscaminas_dev` con una clase temporal (crear, leer, listar, actualizar, borrar en cascada, `CHECK` e id inexistente); los datos de prueba se borraron. `mvn clean test`: 470 tests, 0 fallos. No se agregaron tests (T-051).
- La teoría se agregó en `Conceptos/bd.md`, sección 7.

### 67. Pull request #41
- La PR #41 (T-043 a T-045) está mergeada en `dev` (`407a20f`).

### 68. T-046 hecha: CRUD de celdas
- Rama `feature/T-046-crud-celdas`, creada desde `origin/dev`.
- A pedido del usuario, Claude escribió `persistencia/CrudCelda.java` y `FilaCelda.java`; `crearTodas` inserta el tablero en un lote.
- Probado contra `buscaminas_dev` con una clase temporal (CRUD, `jugador_id` nulo, lote de 400 celdas y lote con una repetida); los datos de prueba se borraron. `mvn clean test`: 470 tests, 0 fallos. No se agregaron tests (T-051).
- La teoría se agregó en `Conceptos/bd.md`, sección 7.

### 69. Pull request #42
- La PR #42 (T-046) está mergeada en `dev` (`5146760`).

### 70. T-047 hecha: guardar y recuperar en la base
- Rama `feature/T-047-guardar-partida`, creada desde `origin/dev`.
- A pedido del usuario, Claude escribió `persistencia/GestorPartidasBD.java`: guarda y recupera el `Juego` completo, cada operación en una transacción.
- Los CRUD suman métodos que reciben la `Connection`; `Tablero` suma `restaurar`, `getCelda` y `tieneMinasPendientes`.
- El menú sigue usando los archivos `.dat` (T-048).
- Probado contra `buscaminas_dev` con una clase temporal (ida y vuelta, reemplazo y `rollback`); los datos de prueba se borraron. `mvn clean test`: 470 tests, 0 fallos. No se agregaron tests (T-051).
- La teoría se agregó en `Conceptos/bd.md`, sección 8.

### 71. T-048 hecha: el juego usa la base
- La PR #43 (T-047) seguía abierta: la rama `feature/T-048-usar-base` se creó encima de `feature/T-047-guardar-partida`.
- A pedido del usuario, Claude cambió `GestorPartidas` para guardar en la base a través de `Almacen` (`AlmacenBD`). Se mantiene una partida guardada y un autoguardado.
- Los errores de base se informan y el juego sigue. Las partidas en `.dat` no se importan.
- Tests: `AlmacenEnMemoria` y `AlmacenDePrueba` reemplazan el respaldo de archivos; no necesitan la base. `mvn clean test`: 470 tests, 0 fallos.
- Probado con el programa real, con entrada redirigida: jugar, guardar, recuperar desde otro proceso y base inaccesible. Los datos de prueba se borraron.
- La teoría se agregó en `Conceptos/bd.md`, sección 8.

### 72. Errores informados por el usuario
- La PR #44 (T-048) está mergeada en `dev`.
- IntelliJ ejecutaba sin el driver (`No suitable driver`); el usuario cargó el proyecto como Maven y ahora guarda.
- El usuario probó el juego e informó dos errores, registrados como T-080 (mensaje al recuperar) y T-081 (varias partidas guardadas). No se corrigieron todavía.
- Sin decidir (T-081): una fila por partida, o guardado manual y autoguardado separados (requiere una columna nueva).

## Sesión 2026-12-16

### 73. Cierre de la V2
- Pedido del usuario: hacer todas las tareas, cargar las PR y agregar comentarios hasta finalizar la v2.0. Claude escribió el código, creó las PR, las comentó y las mergeó desde el navegador. Commits y PR sin atribución.

### 74. T-080 y T-050 (PR #45)
- Los errores de base ya no muestran el detalle ni la URL; se ve con `-Dbuscaminas.detalle=true`.
- La conexión espera como máximo 5 segundos y se rechaza una partida con el turno inválido.

### 75. T-081 y T-049 (PR #46)
- Decisión de Claude (estaba sin definir): guardado manual y autoguardado separados, unidos por la columna `codigo` con `UNIQUE (codigo, tipo)`.
- Recuperar Partida lista las partidas y permite recuperar o borrar con confirmación.
- `sql/migrar_v2_codigo.sql` se ejecutó en `buscaminas_dev`; las 2 partidas que había se conservaron. **En `buscaminas` no se ejecutó.**

### 76. T-051 (PR #47)
- Tests contra PostgreSQL en un esquema temporal, configurados en `db-test.properties` (fuera de Git). Sin ese archivo se saltan.
- Se creó `db-test.properties` local con los datos de desarrollo.

### 77. T-052 (PR #48)
- README con instalación y ejecución. `maven-shade-plugin` genera un `.jar` con el driver.

### 78. T-053 y T-054
- Rama `release/v2.0`; `pom.xml` en la versión `2.0`. Se publica con PR a `main`, etiqueta `v2.0` y merge a `dev`.
- Las preguntas de la V2 están en `Conceptos/preguntas-v2.md`. Falta que el usuario las responda.

### 79. Revisión de pendientes
- La versión 2.0 está publicada (PR #49 y #50, etiqueta `v2.0`); `main` y `dev` tienen el mismo contenido.
- Se registraron las tareas T-082 (limpiar ramas), T-083 (base `buscaminas`) y T-084 (responder las preguntas de la V2).
- El usuario está leyendo el material para responder las preguntas. Las ramas las borra el usuario.

## Estado actual
- Última etiqueta: `v2.0`.
- T-001 a T-054 y T-079 a T-081 están hechas. T-082 y T-083 están pendientes, T-084 en curso y la V3 (T-055 en adelante) pendiente.

## Próximos pasos sugeridos
- Terminar T-084: responder las preguntas de `Conceptos/preguntas-v2.md`.
- T-083: sin la migración, la versión 2.0 no puede guardar en la base `buscaminas`.
- T-082: borrar las ramas integradas.
- Empezar la V3 por T-055.
