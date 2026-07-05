# Veterinaria — Arquitectura de Microservicios

Proyecto de la asignatura **DSY1103 - Desarrollo FullStack 1**, Evaluación Parcial 3 (Encargo con Defensa Técnica).

---

## Equipo

| Nombre               | Rol          |
|----------------------|--------------|
| Victoria Arias       | Desarrollador |
| Vicente Perez        | Desarrollador |
| Valentina Martinoli  | Desarrollador |
| Diego Roble          | Desarrollador |

Tablero Trello: gestionado en línea durante el desarrollo del proyecto.

---

## Descripción

Sistema de gestión para una veterinaria, construido con **10 microservicios independientes** en Spring Boot 3 (Java 21), cada uno con su propia base de datos MySQL gestionada con Flyway, registrados en **Eureka Server** y expuestos hacia afuera a través de un **API Gateway** (Spring Cloud Gateway). Login con autenticación **JWT**. Datos de prueba generados con **DataFaker**. Documentación interactiva con **Swagger/OpenAPI** en cada servicio. Pruebas unitarias con **JUnit 5 + Mockito**. Empaquetado con **Docker** (multi-stage build) y orquestado con **Docker Compose**; despliegue en la nube en **Render** (ver `RENDER_DEPLOY.md`).

---

## Arquitectura

```
                              ┌──────────────────┐
                              │   EurekaServer    │  (8761)
                              │  Service Registry  │
                              └─────────┬─────────┘
                                        │ se registran todos
              ┌─────────────────────────┼─────────────────────────┐
              │                         │                         │
        ┌─────▼─────┐             ┌─────▼─────┐             ┌─────▼─────┐
        │  Cliente   │             │  Mascota   │             │Trabajador │  ...y los demás
        │   (8080)   │◄────────────│   (8081)   │             │  (8082)   │  microservicios
        │  JWT Login │  WebClient  └────────────┘             └───────────┘
        └────────────┘
              ▲
              │ lb://
        ┌─────┴──────┐
        │  Gateway   │  (8090) — punto único de entrada
        │ Spring Cloud│
        │   Gateway   │
        └─────┬──────┘
              │
          Cliente final / Postman / Frontend
```

| # | Microservicio | Puerto | Base de datos | Descripción |
|---|---|---|---|---|
| 1 | Cliente | 8080 | clientes_db | CRUD de clientes + **Login JWT** |
| 2 | Mascota | 8081 | mascotas_db | CRUD de mascotas → llama a Cliente |
| 3 | Trabajador | 8082 | trabajadores_db | CRUD de veterinarios y personal |
| 4 | Consultas | 8083 | consultas_db | CRUD de consultas → llama a Mascota y Trabajador |
| 5 | FichasMedicas | 8084 | fichas_medicas_db | Historial médico → llama a Mascota y Consultas |
| 6 | Servicios | 8085 | servicios_db | Catálogo de servicios/tratamientos ofrecidos |
| 7 | Inventario | 8086 | inventario_db | Stock de insumos y medicamentos |
| 8 | Citas | 8087 | citas_db | Agendamiento de citas → llama a Mascota y Trabajador |
| 9 | Facturación | 8088 | facturacion_db | Boletas/facturas → llama a Cliente |
| 10 | Notificaciones | 8089 | notificaciones_db | Registro de notificaciones enviadas a clientes |
| - | **Gateway** | 8090 | - | Puerta de entrada única, enruta por `lb://` vía Eureka |
| - | **EurekaServer** | 8761 | - | Registro y descubrimiento de servicios |

### Flujo de comunicación entre microservicios (vía WebClient + Eureka)

```
FichasMedicas --WebClient--> Mascota --WebClient--> Cliente
     └--WebClient--> Consultas --WebClient--> Mascota
                                    └--------> Trabajador
Citas --WebClient--> Mascota
      └------------> Trabajador
Facturacion --WebClient--> Cliente
```

Todas las llamadas entre microservicios usan `WebClient` con balanceo de carga (`lb://nombre-servicio`), resuelto dinámicamente a través de Eureka — nunca se usan IPs ni puertos fijos en el código.

---

## Funcionalidades implementadas

- Patrón CSR (Controller → Service → Repository) en los 10 microservicios
- JPA + Hibernate con entidades mapeadas a tablas MySQL reales
- Flyway para migraciones y datos iniciales automáticos al arrancar
- **DataFaker** para generar datos de prueba realistas en todos los servicios
- Bean Validation (JSR 380) con DTOs separados de las entidades
- GlobalExceptionHandler con `@RestControllerAdvice` en todos los servicios
- ResponseEntity con códigos HTTP adecuados en todos los endpoints
- SLF4J para logs estructurados en Controller, Service y Repository
- WebClient + Eureka (`lb://`) para comunicación entre microservicios
- **Eureka Server** como registro central de los 10 microservicios + Gateway
- **API Gateway** (Spring Cloud Gateway) como punto único de entrada
- **JWT** (Login exclusivo en el microservicio Cliente, puerto 8080)
- **Swagger/OpenAPI** en todos los microservicios (`/swagger-ui.html`)
- **JUnit 5 + Mockito**: al menos una clase de test por microservicio
- Perfiles **dev/prod** vía Spring Profiles (`application-dev.yml` / `application-prod.yml`)
- **Docker** (Dockerfile multi-stage por módulo) + **Docker Compose** (todo el sistema con un solo comando)
- Guía de **despliegue en Render** (`RENDER_DEPLOY.md`)

---

## Requisitos previos

- Laragon instalado y en ejecución (MySQL en puerto 3306) — para correr en modo `dev` local
- Java 21 (JDK 21) y Maven — para correr cada módulo individualmente
- Docker y Docker Compose — para correr todo el sistema con un solo comando
- IntelliJ IDEA (recomendado para abrir cada módulo)

---

## Opción A — Ejecutar todo con Docker Compose (recomendado)

Es la forma más simple de levantar los 12 contenedores (MySQL + EurekaServer + 10 microservicios + Gateway) de una sola vez.

```bash
# 1. Copiar el archivo de variables de entorno de ejemplo
cp .env.example .env

# 2. Construir y levantar todo
docker compose up -d --build

# 3. Ver que todos los contenedores estén "healthy" / "running"
docker compose ps

# 4. Ver logs de un servicio en particular
docker compose logs -f gateway
```

Todo corre con el perfil `prod` (variables de entorno), usando los hostnames internos de Docker Compose (`mysql`, `eureka-server`, etc.) en lugar de `localhost`. Para apagar todo:

```bash
docker compose down        # detiene los contenedores
docker compose down -v     # además borra el volumen de MySQL (datos)
```

Una vez arriba, todo se accede a través del Gateway en `http://localhost:8090`, y el dashboard de Eureka en `http://localhost:8761`.

---

## Opción B — Ejecutar en modo desarrollo local (Laragon + IntelliJ)

### 1. Crear las bases de datos

Abrir HeidiSQL o phpMyAdmin en Laragon y ejecutar el archivo `crear_bases_de_datos.sql` incluido en el proyecto (crea las 10 bases necesarias).

### 2. Abrir en IntelliJ IDEA

Abrir cada microservicio como proyecto independiente: File → Open y seleccionar la carpeta del microservicio. Asegurarse de que el SDK configurado sea Java 21.

### 3. Levantar los servicios (en este orden)

```bash
# 1 - EurekaServer (8761) — siempre primero
cd EurekaServer && mvn spring-boot:run

# 2 - Los 10 microservicios (cualquier orden entre ellos)
cd Cliente        && mvn spring-boot:run   # 8080 — contiene el login
cd Mascota        && mvn spring-boot:run   # 8081
cd Trabajador     && mvn spring-boot:run   # 8082
cd Consultas      && mvn spring-boot:run   # 8083
cd FichasMedicas  && mvn spring-boot:run   # 8084
cd Servicios      && mvn spring-boot:run   # 8085
cd Inventario     && mvn spring-boot:run   # 8086
cd Citas          && mvn spring-boot:run   # 8087
cd Facturacion    && mvn spring-boot:run   # 8088
cd Notificaciones && mvn spring-boot:run   # 8089

# 3 - Gateway (8090) — al final, cuando los demás ya están registrados en Eureka
cd Gateway && mvn spring-boot:run
```

Sin definir `SPRING_PROFILES_ACTIVE`, todos arrancan en perfil `dev` por defecto (apuntan a MySQL local y a Eureka en `localhost:8761`). Las tablas y los datos de prueba (con DataFaker) se crean automáticamente al iniciar cada microservicio mediante Flyway.

Verificar en `http://localhost:8761` que los 10 microservicios + Gateway aparezcan registrados en Eureka antes de probar el Gateway.

---

## Login JWT

```
POST http://localhost:8090/auth/login   (vía Gateway)
Body: { "username": "admin", "password": "1234" }
```

Respuesta: un token JWT. Incluirlo en el header de las peticiones protegidas:

```
Authorization: Bearer <token>
```

El JWT se valida en el microservicio Cliente (`JwtService` + `JwtAuthenticationFilter`); el secreto y el tiempo de expiración se configuran por variables de entorno (`JWT_SECRET`, `JWT_EXPIRATION_MS`), con un valor por defecto para desarrollo local.

---

## Documentación interactiva (Swagger)

Cada microservicio expone su propia documentación OpenAPI en:

```
http://localhost:<puerto>/swagger-ui.html
```

Por ejemplo, Mascota: `http://localhost:8081/swagger-ui.html`.

---

## Pruebas unitarias

Cada microservicio tiene al menos una clase de test (JUnit 5 + Mockito) en `src/test/java`, probando la capa de Service con mocks del Repository (y de WebClient cuando corresponde). Para correr los tests de un módulo:

```bash
cd Mascota && mvn test
```

Para generar el reporte de cobertura (JaCoCo), si está configurado en el `pom.xml`:

```bash
mvn test jacoco:report
# reporte en target/site/jacoco/index.html
```

---

## Endpoints por microservicio

Todos los endpoints, salvo el login, van bajo el prefijo `/api/v1/...`. Accediendo directo a cada microservicio se omite el prefijo del Gateway; accediendo vía Gateway (`localhost:8090`) la ruta es idéntica, el Gateway solo agrega el enrutamiento automático.

### Cliente (8080)

| Método | Ruta | Descripción |
|---|---|---|
| POST | /auth/login | Login — retorna JWT |
| GET | /api/v1/clientes | Listar todos |
| GET | /api/v1/clientes/{id} | Buscar por ID |
| GET | /api/v1/clientes/rut/{rut} | Buscar por RUT |
| POST | /api/v1/clientes | Crear cliente |
| PUT | /api/v1/clientes/{id} | Actualizar |
| DELETE | /api/v1/clientes/{id} | Eliminar |

### Mascota (8081)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/mascotas | Listar activas |
| GET | /api/v1/mascotas/{id} | Buscar por ID |
| GET | /api/v1/mascotas/cliente/{idCliente} | Mascotas de un cliente |
| POST | /api/v1/mascotas | Crear mascota |
| PUT | /api/v1/mascotas/{id} | Actualizar |
| DELETE | /api/v1/mascotas/{id} | Baja lógica |

### Trabajador (8082)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/trabajadores | Listar activos |
| GET | /api/v1/trabajadores/{id} | Buscar por ID |
| GET | /api/v1/trabajadores/cargo/{cargo} | Buscar por cargo |
| POST | /api/v1/trabajadores | Crear trabajador |
| PUT | /api/v1/trabajadores/{id} | Actualizar |
| DELETE | /api/v1/trabajadores/{id} | Baja lógica |

### Consultas (8083)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/consultas | Listar todas |
| GET | /api/v1/consultas/{id} | Buscar por ID |
| GET | /api/v1/consultas/mascota/{idMascota} | Por mascota |
| GET | /api/v1/consultas/trabajador/{idTrabajador} | Por trabajador |
| GET | /api/v1/consultas/estado/{estado} | Por estado |
| GET | /api/v1/consultas/fecha?fecha=YYYY-MM-DD | Por fecha |
| POST | /api/v1/consultas | Crear consulta |
| PUT | /api/v1/consultas/{id} | Actualizar |
| DELETE | /api/v1/consultas/{id} | Eliminar |

### FichasMedicas (8084)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/fichas-medicas | Listar todas |
| GET | /api/v1/fichas-medicas/{id} | Buscar por ID |
| GET | /api/v1/fichas-medicas/mascota/{idMascota} | Ficha de una mascota |
| POST | /api/v1/fichas-medicas | Crear ficha |
| PUT | /api/v1/fichas-medicas/{id} | Actualizar |
| DELETE | /api/v1/fichas-medicas/{id} | Eliminar |

### Servicios (8085)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/servicios | Listar todos |
| GET | /api/v1/servicios/{id} | Buscar por ID |
| GET | /api/v1/servicios/buscar | Buscar por nombre/tipo |
| POST | /api/v1/servicios | Crear servicio |
| PUT | /api/v1/servicios/{id} | Actualizar |
| DELETE | /api/v1/servicios/{id} | Eliminar |

### Inventario (8086)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/inventario | Listar todo |
| GET | /api/v1/inventario/stock-bajo | Insumos con stock bajo |
| GET | /api/v1/inventario/{id} | Buscar por ID |
| POST | /api/v1/inventario | Crear ítem |
| PUT | /api/v1/inventario/{id} | Actualizar |
| DELETE | /api/v1/inventario/{id} | Eliminar |

### Citas (8087)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/citas | Listar todas |
| GET | /api/v1/citas/{id} | Buscar por ID |
| GET | /api/v1/citas/mascota/{idMascota} | Citas de una mascota |
| GET | /api/v1/citas/trabajador/{idTrabajador} | Citas de un trabajador |
| POST | /api/v1/citas | Crear cita |
| DELETE | /api/v1/citas/{id} | Eliminar |

### Facturación (8088)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/facturas | Listar todas |
| GET | /api/v1/facturas/{id} | Buscar por ID |
| GET | /api/v1/facturas/cliente/{idCliente} | Facturas de un cliente |
| POST | /api/v1/facturas | Crear factura |

### Notificaciones (8089)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/notificaciones | Listar todas |
| GET | /api/v1/notificaciones/{id} | Buscar por ID |
| GET | /api/v1/notificaciones/cliente/{idCliente} | Notificaciones de un cliente |
| POST | /api/v1/notificaciones | Crear notificación |

---

## Estructura del proyecto

```
veterinaria/
├── crear_bases_de_datos.sql
├── docker-compose.yml
├── .env.example
├── .gitignore
├── README.md
├── RENDER_DEPLOY.md
├── RENDER_URLS.md
├── URLS_MICROSERVICIOS.md
├── EurekaServer/             (Puerto 8761 - Service Registry)
├── Gateway/                  (Puerto 8090 - API Gateway)
├── Cliente/                  (Puerto 8080 - incluye JWT)
│   ├── pom.xml
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/
│       ├── main/java/Veterinaria/Cliente/
│       │   ├── Controller/   AuthController, ClienteController
│       │   ├── Service/      AuthService, ClienteService
│       │   ├── Repository/   ClienteRepository
│       │   ├── Model/        Cliente
│       │   ├── DTO/          ClienteRequest, LoginRequest, LoginResponse
│       │   ├── Exception/    GlobalExceptionHandler, ErrorResponse
│       │   ├── security/     JwtService, JwtAuthenticationFilter
│       │   └── config/       SecurityConfig, DataLoader (Faker)
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-dev.yml
│       │   ├── application-prod.yml
│       │   └── db/migration/
│       └── test/java/...     (JUnit + Mockito)
├── Mascota/                  (Puerto 8081)
├── Trabajador/                (Puerto 8082)
├── Consultas/                 (Puerto 8083)
├── FichasMedicas/             (Puerto 8084)
├── Servicios/                  (Puerto 8085)
├── Inventario/                 (Puerto 8086)
├── Citas/                       (Puerto 8087)
├── Facturacion/                 (Puerto 8088)
└── Notificaciones/              (Puerto 8089)
```

Cada uno de los 10 microservicios sigue exactamente la misma estructura interna que Cliente (Controller / Service / Repository / Model / DTO / Exception / config), con sus propios tests, Dockerfile y los 3 perfiles YAML.

---

## Despliegue

- **Local / defensa en vivo**: `docker compose up -d --build` (ver Opción A arriba).
- **Nube (Render)**: ver guía completa en `RENDER_DEPLOY.md` — incluye limitaciones del plan gratuito, variables de entorno por servicio y el fallback de registro en Eureka.

---

## Repositorio GitHub

[https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026](https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026)
