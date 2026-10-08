# Twitter API: pendientes y despliegue local en Ubuntu

Este documento describe el estado actual de `twitter-api`, lo que falta para integrar
SeaweedFS mediante su API compatible con S3 y cómo levantar el stack localmente con
Docker Compose en Ubuntu.

## 1. Estado actual

La API ya cuenta con:

- Java 21 y Spring Boot 4.1;
- PostgreSQL y migraciones Flyway;
- autenticación JWT sin sesión HTTP;
- contenedor que se ejecuta con un usuario sin privilegios;
- entidades para usuarios, publicaciones y metadatos de imágenes;
- una columna `ref_s3` para guardar la clave de cada objeto;
- endpoints de salud de Spring Actuator;
- ausencia de archivos persistentes dentro del contenedor de la API.

Estas características permiten que el proceso de la API sea stateless. Sin embargo,
`ref_s3` es actualmente sólo un texto enviado por el cliente: la API todavía no se
conecta a SeaweedFS, no sube archivos y no verifica que el objeto exista.

## 2. Arquitectura local objetivo

```text
Navegador
   | JSON + solicitud de URL prefirmada
   v
Twitter API --------------------> PostgreSQL
   |                               usuarios, posts y metadatos
   | firma URL S3 / HeadObject
   v
SeaweedFS S3 gateway --------> volumen persistente Docker
```

El flujo recomendado para una imagen es:

1. El cliente solicita autorización para subir una imagen.
2. La API valida tipo y tamaño, genera una clave no predecible y devuelve una URL
   prefirmada de corta duración.
3. El cliente sube el binario directamente a SeaweedFS.
4. El cliente crea la publicación indicando la clave entregada por la API.
5. La API ejecuta `HeadObject`, comprueba metadatos y recién entonces guarda la
   publicación y `ref_s3` en PostgreSQL.

Así, el binario no pasa por la memoria ni por el filesystem de los pods de Twitter.

## 3. Trabajo pendiente en la API

### 3.1. Dependencias y configuración S3

- Agregar AWS SDK for Java v2 para S3.
- Crear propiedades tipadas para:
  - endpoint;
  - región usada para la firma;
  - bucket;
  - access key;
  - secret key;
  - path-style access;
  - expiración de las URLs prefirmadas;
  - tamaño máximo permitido.
- Construir `S3Client` y `S3Presigner` mediante configuración Spring.
- Usar `endpointOverride` para apuntar a SeaweedFS.
- Mantener el endpoint configurable para poder cambiar a AWS S3 o MinIO sin cambiar
  reglas de negocio.

Variables propuestas:

```dotenv
STORAGE_S3_ENDPOINT=http://seaweedfs:8333
STORAGE_S3_REGION=us-east-1
STORAGE_S3_BUCKET=twitter
STORAGE_S3_ACCESS_KEY=twitter
STORAGE_S3_SECRET_KEY=cambiar-en-cada-entorno
STORAGE_S3_PATH_STYLE=true
STORAGE_S3_PRESIGN_TTL=PT10M
STORAGE_S3_MAX_FILE_SIZE=5242880
```

### 3.2. Servicio de almacenamiento

Siguiendo el template de `apuaye_server`, agregar un servicio de imágenes dentro de
`business.logic.service`, con una interfaz que no dependa del proveedor:

```java
public interface ImageStorageService {
    PresignedUploadDTO crearUpload(String usuarioId, String contentType, long contentLength);
    StoredObjectMetadata verificar(String objectKey);
    void eliminar(String objectKey);
}
```

La implementación S3 debe:

- generar claves en el servidor, por ejemplo
  `usuarios/{usuarioId}/publicaciones/{uuid}.webp`;
- impedir claves arbitrarias enviadas por el cliente;
- firmar `PutObject` con un vencimiento corto;
- incluir content type y, si se soporta en el flujo elegido, tamaño/checksum esperado;
- verificar con `HeadObject` que el objeto exista antes de crear la publicación;
- validar que la clave pertenezca al usuario autenticado;
- eliminar objetos huérfanos o mantener una tarea de limpieza.

### 3.3. Contrato HTTP

Agregar, como mínimo:

```text
POST /api/v1/imagenes/uploads
```

Entrada sugerida:

```json
{
  "contentType": "image/webp",
  "contentLength": 148220
}
```

Respuesta sugerida:

```json
{
  "objectKey": "usuarios/USER_ID/publicaciones/UUID.webp",
  "uploadUrl": "http://localhost:8333/twitter/...",
  "expiresAt": "2026-09-26T23:00:00Z",
  "requiredHeaders": {
    "Content-Type": "image/webp"
  }
}
```

`POST /api/v1/publicaciones` debe aceptar solamente una clave generada por la API y
verificada en SeaweedFS. No debe confiar en un `refS3` libre suministrado por el cliente.

### 3.4. Validaciones y seguridad

- Permitir únicamente JPG, PNG, WEBP y GIF.
- Limitar el tamaño tanto al firmar como al verificar el objeto.
- No confiar únicamente en el `Content-Type` declarado por el navegador.
- Validar magic bytes; puede hacerse leyendo una porción pequeña del objeto después de
  subirlo o haciendo pasar el archivo por un proceso de validación dedicado.
- Configurar CORS del bucket/gateway sólo para los orígenes necesarios.
- Mantener las credenciales fuera de Git.
- Usar credenciales con permisos limitados al bucket de Twitter.
- No devolver la access key ni la secret key al frontend.
- Utilizar HTTPS fuera del entorno local.

### 3.5. Consistencia entre PostgreSQL y SeaweedFS

PostgreSQL y S3 no comparten una transacción. Debe definirse qué ocurre cuando una parte
falla:

- upload exitoso y creación de publicación fallida: queda un objeto huérfano;
- baja de publicación exitosa y eliminación S3 fallida: queda un objeto sin referencia;
- objeto eliminado externamente: PostgreSQL conserva una referencia inválida.

Para el primer alcance local alcanza con:

- registrar fecha y propietario del upload;
- considerar pendiente un upload hasta asociarlo a una publicación;
- ejecutar una limpieza periódica de objetos pendientes vencidos;
- reintentar eliminaciones fallidas de forma idempotente.

Para producción puede incorporarse outbox/eventos y una política de lifecycle.

### 3.6. Varias réplicas de Twitter

Antes de ejecutar varios pods o contenedores:

- todas las réplicas deben compartir PostgreSQL y SeaweedFS;
- todas deben recibir el mismo `JWT_SECRET`, issuer y audience;
- ninguna debe guardar archivos o sesiones en disco local;
- debe dimensionarse HikariCP considerando la suma de conexiones de todas las réplicas;
- las migraciones Flyway deben coordinarse, preferentemente mediante un Job previo al
  rollout en Kubernetes;
- deben configurarse startup, readiness y liveness probes;
- debe habilitarse apagado ordenado y un período de terminación suficiente;
- debe existir un balanceador delante de las réplicas;
- no son necesarias sticky sessions porque la autenticación es stateless.

## 4. Instalar Docker en Ubuntu

Si Docker Engine y Compose ya están instalados, continuar en la sección 5.

Los siguientes comandos configuran el repositorio oficial de Docker:

```bash
sudo apt update
sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

sudo tee /etc/apt/sources.list.d/docker.sources >/dev/null <<EOF
Types: deb
URIs: https://download.docker.com/linux/ubuntu
Suites: $(. /etc/os-release && echo "${UBUNTU_CODENAME:-$VERSION_CODENAME}")
Components: stable
Architectures: $(dpkg --print-architecture)
Signed-By: /etc/apt/keyrings/docker.asc
EOF

sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io \
  docker-buildx-plugin docker-compose-plugin
sudo systemctl enable --now docker
sudo docker run --rm hello-world
sudo docker compose version
```

Opcionalmente, agregar el usuario actual al grupo `docker` evita escribir `sudo`:

```bash
sudo usermod -aG docker "$USER"
newgrp docker
docker version
```

Pertenecer al grupo `docker` concede privilegios equivalentes a root sobre el host. En
equipos compartidos conviene continuar usando `sudo`.

Documentación oficial:

- <https://docs.docker.com/engine/install/ubuntu/>
- <https://docs.docker.com/compose/install/linux/>

## 5. Obtener y preparar el proyecto

Ubicarse en el directorio que contiene `twitter-api`:

```bash
cd /ruta/al/workspace/middlewares/twitter-api
```

Crear `.env.local` sin versionarlo:

```bash
JWT_SECRET_VALUE="$(openssl rand -hex 32)"
cat > .env.local <<EOF
POSTGRES_DB=twitter
POSTGRES_USER=twitter
POSTGRES_PASSWORD=twitter-local-password
JWT_SECRET=${JWT_SECRET_VALUE}
CORS_ALLOWED_ORIGINS=http://localhost:5173
SEAWEEDFS_ACCESS_KEY=twitter
SEAWEEDFS_SECRET_KEY=twitter-seaweed-local-secret
SEAWEEDFS_BUCKET=twitter
EOF
unset JWT_SECRET_VALUE
```

No reutilizar estos secretos en staging o producción.

## 6. Compose local objetivo

El `compose.yaml` versionado actualmente sólo contiene PostgreSQL. Cuando se implemente
el adaptador S3, el stack local puede adoptar esta composición:

```yaml
services:
  db:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: ${POSTGRES_DB}
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - twitter_postgres:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}"]
      interval: 5s
      timeout: 3s
      retries: 20

  seaweedfs:
    image: chrislusf/seaweedfs:4.47
    command: ["mini", "-dir=/data"]
    environment:
      AWS_ACCESS_KEY_ID: ${SEAWEEDFS_ACCESS_KEY}
      AWS_SECRET_ACCESS_KEY: ${SEAWEEDFS_SECRET_KEY}
      S3_BUCKET: ${SEAWEEDFS_BUCKET}
    ports:
      - "8333:8333"
      - "8888:8888"
      - "9333:9333"
    volumes:
      - twitter_seaweed:/data
    healthcheck:
      test: ["CMD", "wget", "-q", "--spider", "http://localhost:8333/healthz"]
      interval: 5s
      timeout: 3s
      retries: 30
      start_period: 15s

  api:
    build:
      context: .
      dockerfile: Dockerfile
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:postgresql://db:5432/${POSTGRES_DB}
      DB_USER: ${POSTGRES_USER}
      DB_PASSWORD: ${POSTGRES_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      CORS_ALLOWED_ORIGINS: ${CORS_ALLOWED_ORIGINS}
      STORAGE_S3_ENDPOINT: http://seaweedfs:8333
      STORAGE_S3_REGION: us-east-1
      STORAGE_S3_BUCKET: ${SEAWEEDFS_BUCKET}
      STORAGE_S3_ACCESS_KEY: ${SEAWEEDFS_ACCESS_KEY}
      STORAGE_S3_SECRET_KEY: ${SEAWEEDFS_SECRET_KEY}
      STORAGE_S3_PATH_STYLE: "true"
      STORAGE_S3_PRESIGN_TTL: PT10M
      STORAGE_S3_MAX_FILE_SIZE: "5242880"
    ports:
      - "8080:8080"
    depends_on:
      db:
        condition: service_healthy
      seaweedfs:
        condition: service_healthy
    restart: unless-stopped

volumes:
  twitter_postgres:
  twitter_seaweed:
```

La versión de SeaweedFS está fijada para que el entorno sea reproducible. Antes de una
actualización debe revisarse la release nueva y probarse el flujo S3. Las releases se
publican en <https://github.com/seaweedfs/seaweedfs/releases>.

## 7. Levantar el entorno

Validar primero la composición:

```bash
sudo docker compose --env-file .env.local config
```

Construir y levantar los servicios:

```bash
sudo docker compose --env-file .env.local up --build -d
sudo docker compose --env-file .env.local ps
```

Seguir los logs de la API:

```bash
sudo docker compose --env-file .env.local logs -f api
```

Flyway debe aplicar las migraciones y posteriormente Hibernate debe validar el esquema.

## 8. Verificaciones

### 8.1. PostgreSQL

```bash
sudo docker compose --env-file .env.local exec db \
  pg_isready -U twitter -d twitter
```

### 8.2. SeaweedFS

```bash
curl --fail http://localhost:8333/healthz
curl --fail http://localhost:9333/cluster/healthz
```

Interfaces locales útiles:

- S3: <http://localhost:8333>
- filer: <http://localhost:8888>
- master: <http://localhost:9333>

Para comprobar operaciones S3 puede utilizarse AWS CLI contra el endpoint local:

```bash
AWS_ACCESS_KEY_ID=twitter \
AWS_SECRET_ACCESS_KEY=twitter-seaweed-local-secret \
aws --endpoint-url http://localhost:8333 s3 ls

printf 'prueba twitter\n' > /tmp/twitter-s3-test.txt
AWS_ACCESS_KEY_ID=twitter \
AWS_SECRET_ACCESS_KEY=twitter-seaweed-local-secret \
aws --endpoint-url http://localhost:8333 \
  s3 cp /tmp/twitter-s3-test.txt s3://twitter/pruebas/twitter-s3-test.txt
```

### 8.3. Twitter API

```bash
curl --fail http://localhost:8080/actuator/health
```

Registrar un usuario:

```bash
curl --fail-with-body \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Usuario local","email":"local@example.com","password":"password-segura"}' \
  http://localhost:8080/api/v1/auth/registro
```

Hasta implementar el adaptador S3, el health check de Twitter no demuestra conectividad con
SeaweedFS y el flujo de imágenes no estará completo.

## 9. Detener o reiniciar

Detener los contenedores conservando datos:

```bash
sudo docker compose --env-file .env.local down
```

Reconstruir después de cambios en la API:

```bash
sudo docker compose --env-file .env.local up --build -d api
```

Eliminar también los volúmenes reinicia PostgreSQL y SeaweedFS desde cero. Este comando
borra los datos locales de forma irreversible:

```bash
sudo docker compose --env-file .env.local down --volumes
```

## 10. Probar múltiples instancias locales

No se puede escalar `api` mientras todas las instancias intenten publicar
`8080:8080`. Para probar réplicas se debe:

1. reemtwitterr `ports` por `expose: ["8080"]` en `api`;
2. agregar Nginx, Traefik o Caddy como entrada única;
3. publicar solamente el puerto del balanceador;
4. levantar las réplicas:

```bash
sudo docker compose --env-file .env.local up --build -d --scale api=3
```

Las tres instancias deben usar el mismo PostgreSQL, SeaweedFS y `JWT_SECRET`.

## 11. Criterio de terminado

La preparación local estará completa cuando:

- [ ] el adaptador S3 use endpoint configurable y path-style;
- [ ] la API genere URLs prefirmadas;
- [ ] ninguna clave S3 sea elegida libremente por el cliente;
- [ ] se verifique existencia, propietario, tipo y tamaño antes de persistir;
- [ ] exista limpieza de objetos huérfanos;
- [ ] haya pruebas de integración contra SeaweedFS real;
- [ ] el health/readiness check refleje las dependencias requeridas;
- [ ] el Compose levante PostgreSQL, SeaweedFS y Twitter con un solo comando;
- [ ] reiniciar el contenedor de la API no pierda publicaciones ni imágenes;
- [ ] dos o más instancias de la API acepten indistintamente el mismo JWT.

## 12. Referencias

- Docker Engine en Ubuntu: <https://docs.docker.com/engine/install/ubuntu/>
- Docker Compose en Linux: <https://docs.docker.com/compose/install/linux/>
- SeaweedFS: <https://github.com/seaweedfs/seaweedfs>
- Compose oficial de SeaweedFS:
  <https://github.com/seaweedfs/seaweedfs/blob/master/docker/seaweedfs-compose.yml>
- Releases de SeaweedFS: <https://github.com/seaweedfs/seaweedfs/releases>
