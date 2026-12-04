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
