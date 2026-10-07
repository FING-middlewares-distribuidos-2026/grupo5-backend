ALTER TABLE usuarios
    ADD COLUMN eliminado BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE imagenes
    ADD COLUMN eliminado BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE publicaciones
    RENAME COLUMN activo TO eliminado;

UPDATE publicaciones
SET eliminado = NOT eliminado;

ALTER TABLE publicaciones
    ALTER COLUMN eliminado SET DEFAULT FALSE;
