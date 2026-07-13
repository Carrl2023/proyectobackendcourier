# ms-project
Repositorio multi-módulo de Spring Boot con dos servicios de negocio (`cliente-service`,`usuario-service`y `paquete-service`) y tres módulos de infraestructura de Spring Cloud (`eureka-server`, `config-server`, `api-gateway`).

## Módulos

| Módulo            | Puerto | Descripción                                                                         | Estado         |
|-------------------|--------|-------------------------------------------------------------------------------------|----------------|
| `usuario-service` | 8082   | API REST del catálogo de productos. Base de datos Postgres propia.                  | Implementado   |
| `cliente-service` | 8081   | API REST de clientes. Llama a `api externo ` vía OpenFeign con fallback local.<br/> | Implementado   |
| `eureka-server`   | 8761   | Descubrimiento de servicios.                                                        | Solo andamiaje |
| `config-server`   | 8888   | Configuración centralizada (Spring Cloud Config, perfil `native`).                  | Solo andamiaje |
| `api-gateway`     | 8080   | Gateway de borde (Spring Cloud Gateway).                                            | Solo andamiaje |

Los servicios de negocio comparten:

- base de datos Postgres independiente por servicio
- APIs REST basadas en DTOs con validación de peticiones
- manejo global de excepciones
- logs de aplicación estructurados

Los módulos de infraestructura compilan y arrancan, pero los servicios de negocio aún no se registran en Eureka, no leen del Config Server y no pasan por el gateway.

## Arquitectura

Diagrama de cómo se conectan los dos servicios de negocio hoy:

```text
                  +-------------------------------+
                  |         Cliente HTTP          |
                  |        (curl / Postman)       |
                  +----+---------------------+----+
                       |                     |
          POST/GET     |                     |     POST/GET
       /api/v1/usuario |                     |     /api/paquetes
                       v                     v
         +----------------------+   +----------------------+
         | usuario-service 8082 | | paquete-service  8083  |
         |  UserController   |   |  PaqueteController     |
         |  UserService      |   |  PaqueteService        |
         |                      |   |  
         +----------+-----------+   +----------+-----------+
                    |                          |
                    v                          v
         +----------------------+   +----------------------+
         |  postgres-usuario    |   |   postgres-paquete     |
         |  5432  usuario_db    |   |   5432  paquete_db     |
         +----------------------+   +----------------------+

  Llamada interna:
    cliente-service --[OpenFeign GET /api/cliente]--> cliente-service
    Si cliente-service falla, usuario-service devuelve el snapshot local
    guardado en cliente_db y  usuario.source = FALLBACK.
```

Flujo principal:

- Al **crear** un cliente (`POST /api/cliente`), `cliente-service` resuelve el producto llamando a `cliente-service` vía OpenFeign y guarda en `cliente_db` un snapshot del producto (nombre, email y dni en el proceso de envio de paquete).
- Al **crear** un usuario (`POST /api/v1/usurio`), `usuario-service` resulve el usuario llamando a `usuario-service` y guarda en `usuario_db`  un snapshot del usuario(username, password y el rol)
- Al **crear** un usuario (`POST /api/paquetes`), `paquete-service` resulve el usuario llamando a `paquete-service` y guarda en `paquete_db`  un snapshot del paquete(codigoRastreo, clienteRemitenteId, clienteDestinatarioId,peso,valorDeclarado,tarifa,sucursalOrigen,sucursalDestino y el estadoActual)
- Cada servicio es dueño de su propia base de datos. Toda la información de productos viaja por HTTP.

## Estructura del proyecto

```text
cliente-service
└── src/main/java/com/ms1/cliente_service
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    ├── mapper
    ├── exception
    └── logging

usuario-service
└── src/main/java/com/ms2/usuario_service
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    ├── mapper
    ├── client          
    ├── exception
    └── logging
    
    paquete-service
└── src/main/java/com/ms3/paquete_service
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    ├── mapper
    ├── exception
    └── logging
```

Ambos servicios siguen una arquitectura n-layer.

## Ejecutar localmente

Requisitos previos:

- Java 21
- Maven Wrapper incluido en cada módulo (`./mvnw`)
- Postgres disponible en `localhost:5432` (base `cliente_db`) , `localhost:5433` (base `usuario_db`) y`localhost:5434` (base `paquete_db`).
- La forma más simple es levantarlos con Docker Compose; ver [Ejecutar con Docker Compose](#ejecutar-con-docker-compose).

Levanta primero `cliente-service`:

```bash
cd cliente-service
./mvnw spring-boot:run
```

En otra terminal, levanta `usuario-service`:

```bash
cd usuario-service
./mvnw spring-boot:run
```
```bash
cd paquete-service
./mvnw spring-boot:run
```

Puertos y bases de datos por defecto:

- `cliente-service`: `8081`, Postgres en `localhost:5432`, base `cliente_db`
- `usuario-service`: `8082`, Postgres en `localhost:5433`, base `usuario_db`
- `paquete-service`: `8082`, Postgres en `localhost:5434`, base `paquete_db`

`order-service` llama a `product-service` con la URL fija:

```properties
cliente-service.url=http://localhost:8081
```

## Ejemplos de API

Crear un cliente:

```bash
curl -X POST http://localhost:8081/api/cliente \
  -H "Content-Type: application/json" \
  -d '{
    "nombres": "Car",
    "dni": "12345678",
    "email": "Car@hotmail.com"
  }'
```

Respuesta de ejemplo:

```json
{
  "id": 1,
  "nombres": "Car",
  "dn1": 12345678,
  "email": "Car@hotmail.com",
  "createdAt": "2026-06-24T10:15:30.123"
}
```

Crear un usuario:

```bash
curl -X POST http://localhost:8082/api/v1/usuario \
  -H "Content-Type: application/json" \
  -d '{
    "username: Car,
    "password": 6142de94-9bf0-429a-8e2d-e2acfac8ff1a
  }'
```

Respuesta de ejemplo:

```json
{
   "status": "CREATED",
  "createdAt": "2026-04-24T10:18:44.321",
  "usuario": {
    "id": 1,
    "username": "Car",
    "createdAt": "2026-06-14T17:57:00Z"
  }
}
```

Leer un paquete:

```bash
curl http://localhost:8083/api/paquetes
```

Si `paquete-service` está disponible al leer un permite leer sucursal y los estados para el seguimiento del sistema de paquete .

## Ejecutar con Docker Compose

El archivo `docker-compose.yml` define dos perfiles para que arranques solo lo que necesites:

- `services`: Postgres más los dos servicios de negocio
- `all`: lo anterior más `eureka-server`, `config-server` y `api-gateway`

Levantar solo los servicios de negocio:

```bash
docker compose --profile services up --build
```

Levantar el stack completo, incluida la infraestructura:

```bash
docker compose --profile all up --build
```

Aviso: `docker compose up` sin perfil no arranca nada, porque todos los servicios están detrás de un perfil.

Contenedores y puertos en host:

- `postgres-cliente` en `5432`
- `postgres-usuario` en `5433`
- `postgres-paquete` en `5434`
- `cliente-servive` en `8081`
- `usuario-service` en `8082`
- `paquete-service` en `8083`
- `eureka-server` en `8761` (perfil `all`)
- `config-server` en `8888` (perfil `all`)
- `api-gateway` en `8080` (perfil `all`)
- un volumen Postgres persistente por base de datos

Dentro de la red de Docker, `cliente-service`, `usuario-service` y `paquete-service` por nombre de servicio:

```text
http://product-service:8081
```

## Próximos pasos

- Registrar `cliente-service`,`usuario-service` y `paquete-service` en `eureka-server` y reemplazar la URL fija de OpenFeign por descubrimiento por nombre de servicio.
- Externalizar la configuración de los servicios de negocio en `config-server` (perfil `native`, carpeta `configs/`) y conectarlos como clientes de Spring Cloud Config.
- Exponer el tráfico público a través de `api-gateway`, definiendo rutas hacia `/api/products/**` y `/api/orders/**`.
- Añadir pruebas automatizadas (unitarias y de integración) en ambos servicios de negocio.
- Definir una estrategia de migraciones de base de datos (por ejemplo Flyway o Liquibase) en lugar de `spring.jpa.hibernate.ddl-auto=update`.
