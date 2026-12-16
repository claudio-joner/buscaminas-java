-- Tablas de Buscaminas (T-041). Diagrama: docs/der.png
-- Ejecutar conectado como el usuario de la base, para que quede como dueño de las tablas.

CREATE TABLE partida (
    id               INTEGER     GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tamano           INTEGER     NOT NULL CHECK (tamano BETWEEN 5 AND 20),
    turno_actual     INTEGER     NOT NULL DEFAULT 0 CHECK (turno_actual >= 0),
    minas_pendientes BOOLEAN     NOT NULL DEFAULT TRUE,
    tipo             VARCHAR(10) NOT NULL CHECK (tipo IN ('MANUAL', 'AUTO')),
    fecha_guardado   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Identifica a la partida: comparten código su guardada a mano y su autoguardado.
    codigo           VARCHAR(36) NOT NULL,
    UNIQUE (codigo, tipo)
);

CREATE TABLE jugador (
    id                  INTEGER     GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    partida_id          INTEGER     NOT NULL REFERENCES partida(id) ON DELETE CASCADE,
    orden               INTEGER     NOT NULL CHECK (orden >= 0),
    nombre              VARCHAR(15) NOT NULL,
    color               VARCHAR(10) CHECK (color IN ('ROJO', 'VERDE', 'AMARILLO', 'AZUL', 'MAGENTA', 'CIAN')),
    es_cpu              BOOLEAN     NOT NULL DEFAULT FALSE,
    celdas_descubiertas INTEGER     NOT NULL DEFAULT 0 CHECK (celdas_descubiertas >= 0),
    UNIQUE (partida_id, orden),
    UNIQUE (partida_id, nombre),
    UNIQUE (partida_id, color)
);

CREATE TABLE celda (
    partida_id     INTEGER NOT NULL REFERENCES partida(id) ON DELETE CASCADE,
    fila           INTEGER NOT NULL CHECK (fila BETWEEN 0 AND 19),
    columna        INTEGER NOT NULL CHECK (columna BETWEEN 0 AND 19),
    mina           BOOLEAN NOT NULL DEFAULT FALSE,
    minas_cercanas INTEGER NOT NULL DEFAULT 0 CHECK (minas_cercanas BETWEEN 0 AND 8),
    descubierta    BOOLEAN NOT NULL DEFAULT FALSE,
    jugador_id     INTEGER REFERENCES jugador(id) ON DELETE SET NULL,
    PRIMARY KEY (partida_id, fila, columna)
);
