-- Run inside the chosen existing keyspace (cqlsh -k "$CASSANDRA_KEYSPACE").
-- Provision keyspace separately with the actual DC and replication factor 3.
CREATE TABLE IF NOT EXISTS usuarios (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS publicaciones (id text PRIMARY KEY, payload text);
CREATE TABLE IF NOT EXISTS imagenes (id text PRIMARY KEY, payload text);
