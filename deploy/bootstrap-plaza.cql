-- Propuesta: no aplicada. Comprobado que plaza no existe en este cluster.
CREATE KEYSPACE IF NOT EXISTS plaza WITH replication = {
    'class': 'NetworkTopologyStrategy', 'dc1': 3
};
CREATE TABLE IF NOT EXISTS plaza.usuarios (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS plaza.publicaciones (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS plaza.imagenes (id text PRIMARY KEY, payload text);
-- Cuenta propuesta: plaza_backend_local, LOGIN=true, SUPERUSER=false.
-- Contraseña aleatoria generada y guardada en .env.cluster al ejecutar, nunca en este archivo.
-- GRANT SELECT ON KEYSPACE plaza TO plaza_backend_local;
-- GRANT MODIFY ON KEYSPACE plaza TO plaza_backend_local;
