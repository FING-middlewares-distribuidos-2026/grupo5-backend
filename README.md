# Plaza API

Servidor REST de Plaza construido con Java 21 y Spring Boot 4.1. La organización de paquetes,
las clases base y el flujo de seguridad siguen el template de `apuaye_server`.

## Estructura

```text
com.plaza.api
├── business
│   ├── domain/entity
│   ├── logic/dto/adapter
│   ├── logic/error
│   ├── logic/service
│   └── persistence/repository
├── controller/rest
└── security
```

El template común incluye `BaseEntity`, `BaseDTO`, `BaseAdapter`, `BaseRepository`,
`BaseService` y `BaseRestController`. La autenticación conserva la misma separación en
`JwtIssuer`, `JwtDecoder`, `JwtToPrincipalConverter`, `UserPrincipal`, filtro JWT y
`WebSecurityConfig`.

## Dominio

El dominio contiene únicamente tres entidades JPA concretas, todas derivadas de
`BaseEntity` (`id` y baja lógica mediante `eliminado`):

- `Usuario`: `id`, `nombre`, `email`, `password` (hash BCrypt).
- `Publicacion`: `texto`, `creado`, relación `ManyToOne` con `Usuario` y `OneToOne` con `Imagen`.
- `Imagen`: `id`, `refS3`, `contentType`, `creado`.

La API nunca devuelve entidades ni hashes; todos los cuerpos públicos usan DTOs. El campo
`activo` de una publicación se deriva de la baja lógica (`!eliminado`).

## Ejecutar localmente

Requisitos: Java 21, Maven 3.9+ y Docker.

```bash
docker compose up -d db
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`. Antes de desplegar, definir un `JWT_SECRET` aleatorio de al menos 32 caracteres y credenciales PostgreSQL propias. Las variables admitidas están en `.env.example`.

El perfil `prod` exige explícitamente `DB_URL`, `DB_USER`, `DB_PASSWORD` y `JWT_SECRET`; la aplicación no arranca en producción si falta alguno.

## Autenticación

Las contraseñas se hashean con BCrypt (coste 12). Al registrarse o iniciar sesión se entrega un JWT Bearer con expiración de 15 minutos, `issuer`, `audience`, `subject` y firma HMAC-SHA256. Los endpoints restantes requieren:

```http
Authorization: Bearer <accessToken>
```

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/auth/registro` | Registra usuario y devuelve access token |
| `POST` | `/api/v1/auth/login` | Autentica y devuelve access token |
| `GET` | `/api/v1/usuarios/me` | Devuelve el usuario autenticado |
| `GET` | `/api/v1/publicaciones?pagina=0&tamanio=20` | Feed activo paginado |
| `GET` | `/api/v1/publicaciones/{id}` | Obtiene una publicación activa |
| `POST` | `/api/v1/publicaciones` | Crea una publicación |
| `DELETE` | `/api/v1/publicaciones/{id}` | Baja lógica, sólo para el autor |
| `GET` | `/actuator/health` | Salud de la aplicación |

Ejemplo de creación:

```json
{
  "texto": "Mi primera publicación",
  "imagen": {
    "refS3": "posts/2026/imagen.webp",
    "contentType": "image/webp"
  }
}
```

`refS3` representa una clave ya almacenada en S3. Este alcance persiste y relaciona sus metadatos; la carga binaria/presigned URL corresponde al adaptador de almacenamiento S3.

## Verificación

```bash
./mvnw test
./mvnw package
```

Flyway crea el esquema y Hibernate lo valida; no se usa `ddl-auto=update`.
