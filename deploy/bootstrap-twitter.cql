-- Crear el keyspace destino antes de migrar los datos del backend.
CREATE KEYSPACE IF NOT EXISTS twitter WITH replication = {
    'class': 'NetworkTopologyStrategy', 'dc1': 3
};
CREATE TABLE IF NOT EXISTS twitter.usuarios (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS twitter.publicaciones (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS twitter.imagenes (id text PRIMARY KEY, payload text);
-- Cuenta propuesta: twitter_backend_local, LOGIN=true, SUPERUSER=false.
-- Contraseña aleatoria generada y guardada en .env.cluster al ejecutar, nunca en este archivo.
-- GRANT SELECT ON KEYSPACE twitter TO twitter_backend_local;
-- GRANT MODIFY ON KEYSPACE twitter TO twitter_backend_local;
