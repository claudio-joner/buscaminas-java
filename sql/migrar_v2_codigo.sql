-- T-081: varias partidas guardadas. Solo para bases creadas antes de agregar la columna codigo.
-- Ejecutar una vez, conectado como el dueño de las tablas. No borra las partidas guardadas.

BEGIN;

ALTER TABLE partida ADD COLUMN codigo VARCHAR(36);
UPDATE partida SET codigo = gen_random_uuid()::text;
ALTER TABLE partida ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE partida ADD CONSTRAINT partida_codigo_tipo_key UNIQUE (codigo, tipo);

COMMIT;
