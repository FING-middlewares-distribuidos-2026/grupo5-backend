CREATE TABLE usuarios (
    id VARCHAR(36) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(100) NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email)
);

CREATE TABLE imagenes (
    id VARCHAR(36) PRIMARY KEY,
    ref_s3 VARCHAR(1024) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    creado TIMESTAMP NOT NULL,
    CONSTRAINT uk_imagenes_ref_s3 UNIQUE (ref_s3)
);

CREATE TABLE publicaciones (
    id VARCHAR(36) PRIMARY KEY,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    texto VARCHAR(500),
    creado TIMESTAMP NOT NULL,
    usuario_id VARCHAR(36) NOT NULL,
    imagen_id VARCHAR(36),
    CONSTRAINT fk_publicaciones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_publicaciones_imagen FOREIGN KEY (imagen_id) REFERENCES imagenes(id),
    CONSTRAINT uk_publicaciones_imagen UNIQUE (imagen_id),
    CONSTRAINT ck_publicaciones_contenido CHECK (LENGTH(TRIM(COALESCE(texto, ''))) > 0 OR imagen_id IS NOT NULL)
);

CREATE INDEX idx_publicaciones_feed ON publicaciones (activo, creado DESC, id DESC);
CREATE INDEX idx_publicaciones_usuario ON publicaciones (usuario_id);
