# Tareas

Formato: `T-NroTarea | Estado | Descripción`

Estados: `Pendiente`, `En curso`, `Hecha`

| Tarea | Estado | Descripción |
|-------|--------|-------------|
| T-001 | Hecha | Implementar recuperación de partida guardada |
| T-002 | Hecha | Agregar un README con descripción, cómo compilar/ejecutar y reglas del juego |
| T-003 | Hecha | Distinguir jugada inválida de jugada válida en `descubrirCelda` (devolver `INVALIDA`, `SEGURA` o `MINA`) para no consumir turno ni cambiar de jugador por una celda ya abierta |
| T-004 | Hecha | Usar `sumarCeldaDescubiertas()` desde `Juego` para llevar el conteo por jugador, o eliminar el contador |
| T-005 | Hecha | Validar la entrada por consola (`nextInt()` falla con texto) en menús y en `JugadorHumano` |
| T-006 | Hecha | Compartir un único `Scanner` en lugar de varios sobre `System.in` |
| T-007 | Hecha | Preguntar si guardar al salir de una partida |
| T-008 | Hecha | Que `GestorPartidas.guardar` informe al llamador si falló |
| T-009 | Hecha | Reemplazar el tamaño 8 y el 64 fijos en `Tablero` por constantes (`FILAS`, `COLUMNAS`) |
| T-010 | Hecha | Eliminar imports sin usar en `Tablero` y el campo `encontrada` en `Celda` |
| T-011 | Hecha | Generar las minas después del primer clic para que la primera jugada nunca sea una mina |
| T-012 | Hecha | Implementar el modo Jugador vs CPU, empezando por el nivel Normal (deduce con los números y elige al azar si no puede). Pisar una mina hace ganar al rival; con el tablero despejado gana quien abrió más celdas, con empate posible (requiere T-004) |
| T-013 | Hecha | Configurar JUnit 5 en el proyecto y crear la carpeta `test` con la estructura de paquetes espejo de `src` |
| T-014 | Hecha | Tests de `Celda`: `colocarMina`/`tieneMina`, `descubrir`/`estaDescubierta`, `setMinasCercanas`/`getMinasCercanas` y valores iniciales |
| T-015 | Hecha | Tests de `Tablero` (construcción): tamaño 8x8, exactamente 10 minas y `minasCercanas` coherente con las minas vecinas (esquinas y bordes incluidos) |
| T-016 | Hecha | Tests de `Tablero.posicionValida`: límites 0 y 7, valores negativos y fuera de rango |
| T-017 | Hecha | Tests de `Tablero.descubrirCelda`: posición inválida, celda ya descubierta, celda con número, celda con mina (devuelve `MINA`) y celda con 0 (abre vecinas) |
| T-018 | Hecha | Tests de `Tablero.abrirCeros`: expansión por celdas con 0, parada en celdas con número y sin desbordar los bordes |
| T-019 | Hecha | Tests de `Tablero.ganoJugador` y `revelarMinas`: victoria al descubrir todas las celdas sin mina, no victoria con celdas pendientes y minas reveladas |
| T-020 | Hecha | Tests de `Jugador`/`JugadorHumano`: constructor, getters y setters, `sumarCeldaDescubiertas` y `elegirCelda` simulando `System.in` |
| T-021 | Hecha | Tests de `Juego`: getters y setters, `getTablero` lanza excepción sin tablero, `cambiarTurno` rota entre jugadores y vuelve al primero, y flujo de derrota y victoria |
| T-022 | Hecha | Tests de `GestorPartidas`: guardar y recuperar devuelve un `Juego` equivalente (tablero, jugadores y turno) y `recuperar` devuelve `null` si no existe el archivo |
| T-023 | Hecha | Tests de `MenuPrincipal`: opciones de los menús con entrada simulada, opción inválida y salida |
| T-024 | Hecha | Mostrar el mensaje "Turno del jugador N" (N = número del jugador) al comenzar cada turno, antes del menú de partida |
| T-025 | Hecha | Analizar el modo Jugador vs CPU y elegir el modo de juego (cómo juega la CPU y quién gana), antes de implementar T-012 |
| T-026 | Hecha | Autoguardar la partida después de cada jugada válida, en un archivo aparte de `partida.dat`, para no perder jugadas si se cierra el programa sin guardar |
| T-027 | Hecha | Adoptar Git Flow: `main`, `dev` como integración y ramas `feature/`, `test/`, `release/` y `hotfix/` (esquema en el README) |
| T-028 | Hecha | Pedir el nombre a cada jugador al crear la partida |
| T-029 | Hecha | Asignar un color a cada jugador |
| T-030 | Hecha | Poder cambiar el ancho del tablero |
| T-031 | Hecha | Pintar con el color del jugador las celdas que descubrió (requiere T-029) |
| T-032 | Hecha | Mostrar un apartado con el resumen de puntos: cómo van los puntajes de los jugadores |
| T-033 | Hecha | Corregir en PowerShell que no se ven los colores (los códigos ANSI desarman el tablero) ni los acentos |
| T-034 | Hecha | Cerrar la V1: actualizar las ramas locales, crear y subir la etiqueta `v1.0` y generar el `.jar` ejecutable |

## Versión 2: base de datos

| Tarea | Estado | Descripción |
|-------|--------|-------------|
| T-035 | Hecha | Planificar las versiones 2 a 5 y registrar sus tareas |
| T-036 | Hecha | Ordenar las ramas para mostrar la evolución del proyecto: crear `testing` y borrar las demás, previa confirmación (quedan `main`, `dev`, `testing` y `release/v1.0`) |
| T-037 | Hecha | Verificar el entorno: JDK 21, Maven en el PATH, PostgreSQL 18 y una herramienta para consultar la base (pgAdmin o `psql`) |
| T-038 | Hecha | Agregar al `pom.xml` el driver JDBC de PostgreSQL |
| T-039 | Hecha | Diseñar el modelo de datos de una partida (partida, jugadores, celdas y turno) con su diagrama entidad-relación |
| T-040 | Hecha | Crear la base de datos y un usuario propio para la aplicación |
| T-041 | Hecha | Escribir el script SQL de creación de tablas, claves y restricciones, y guardarlo en el repositorio |
| T-042 | Hecha | Configurar los datos de conexión en un archivo fuera de Git, con un ejemplo versionado |
| T-043 | Hecha | Crear la clase `Conexion` con JDBC, sin patrones de diseño |
| T-044 | Hecha | CRUD de jugadores (crear, leer, actualizar y borrar) |
| T-045 | Hecha | CRUD de partidas |
| T-046 | Hecha | CRUD de celdas |
| T-047 | Hecha | Guardar y recuperar una partida completa usando transacciones |
| T-048 | Hecha | Reemplazar `partida.dat` y `autoguardado.dat` por la base de datos en el menú y en el autoguardado |
| T-049 | Hecha | Listar las partidas guardadas, elegir cuál recuperar y poder borrarlas |
| T-050 | Hecha | Manejar los errores de base de datos sin que se cierre el juego |
| T-051 | Hecha | Tests de la conexión y de los CRUD contra una base de pruebas |
| T-052 | Hecha | Actualizar el README con la instalación de la base y la ejecución, incluido el `.jar` con el driver |
| T-053 | Hecha | Publicar `v2.0`: release, etiqueta y merges |
| T-054 | Hecha | Preguntas teóricas y prácticas sobre la versión 2 |
| T-079 | Hecha | Abrir en IntelliJ la carpeta del repositorio y borrar, si no son indispensables, los archivos `partida.dat` y `autoguardado.dat` y el directorio `.idea` sobrantes (antes de T-042) |
| T-080 | Hecha | Error al recuperar: no mostrar el detalle técnico ni la URL de la base; mostrar solo "No se pudo recuperar la partida." (también cuando no hay ninguna guardada) |
| T-081 | Hecha | Poder guardar y recuperar varias partidas, tanto con el guardado manual como con el autoguardado; hoy solo se conserva una de cada tipo (se relaciona con T-049) |
| T-082 | Pendiente | Borrar en local y en GitHub las ramas ya integradas; se conservan `main`, `dev`, `release/v1.0` y `release/v2.0` |
| T-083 | Pendiente | Poner al día la base `buscaminas` como `buscaminas_app`: ejecutar `sql/migrar_v2_codigo.sql` y revisar el dueño de las tablas y el `REVOKE CONNECT` |
| T-084 | En curso | Responder las preguntas de la versión 2 y corregirlas |

## Versión 3: capas, Hibernate y JPA

| Tarea | Estado | Descripción |
|-------|--------|-------------|
| T-055 | Pendiente | Definir las capas (presentación, lógica y datos) y los patrones que se van a usar, como DAO |
| T-056 | Pendiente | Separar el juego en capas sin cambiar su comportamiento |
| T-057 | Pendiente | Agregar Hibernate y sus dependencias, y configurarlo |
| T-058 | Pendiente | Mapear las entidades y reemplazar los CRUD de JDBC por Hibernate |
| T-059 | Pendiente | Pasar de la API propia de Hibernate a JPA |
| T-060 | Pendiente | Tests de las capas y de la persistencia |
| T-061 | Pendiente | Documentar y publicar `v3.0` |
| T-062 | Pendiente | Preguntas teóricas y prácticas sobre la versión 3 |

## Versión 4: front y back

| Tarea | Estado | Descripción |
|-------|--------|-------------|
| T-063 | Pendiente | Elegir las tecnologías de back y front e instalar sus dependencias |
| T-064 | Pendiente | Crear el back con una API REST para crear, jugar y recuperar partidas, sin exponer las minas ocultas |
| T-065 | Pendiente | Validaciones, manejo de errores y documentación de la API |
| T-066 | Pendiente | Crear el front: tablero, jugadores, puntajes y partidas guardadas |
| T-067 | Pendiente | Conectar front y back |
| T-068 | Pendiente | Tests de back y front |
| T-069 | Pendiente | Documentar y publicar `v4.0` |
| T-070 | Pendiente | Preguntas teóricas y prácticas sobre la versión 4 |

## Versión 5: microservicios

| Tarea | Estado | Descripción |
|-------|--------|-------------|
| T-071 | Pendiente | Estudiar microservicios y definir cómo dividir el sistema y qué patrones aplican |
| T-072 | Pendiente | Instalar y configurar las herramientas (por ejemplo Docker) |
| T-073 | Pendiente | Separar los servicios, cada uno con sus datos |
| T-074 | Pendiente | Comunicación entre servicios, puerta de entrada (API Gateway) y configuración |
| T-075 | Pendiente | Manejo de fallas, registros y seguridad |
| T-076 | Pendiente | Tests de integración entre servicios |
| T-077 | Pendiente | Documentar y publicar `v5.0` |
| T-078 | Pendiente | Preguntas teóricas y prácticas sobre la versión 5 |
