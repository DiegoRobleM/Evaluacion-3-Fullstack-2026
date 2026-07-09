# Veterinaria — Arquitectura de Microservicios

Proyecto de la asignatura **DSY1103 - Desarrollo FullStack 1**, Evaluación Parcial 3 (Encargo con Defensa Técnica).

**Repositorio:** [https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026](https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026)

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

Sistema de gestión para una veterinaria, construido con **10 microservicios independientes** en Spring Boot 3 (Java 21), cada uno con su propia base de datos MySQL gestionada con Flyway, registrados en **Eureka Server** y expuestos hacia afuera a través de un **API Gateway** (Spring Cloud Gateway). Login con autenticación **JWT**. Datos de prueba generados con **DataFaker**. Documentación interactiva con **Swagger/OpenAPI** en cada servicio. Pruebas unitarias con **JUnit 5 + Mockito**. Empaquetado con **Docker** (multi-stage build) y orquestado con **Docker Compose**; despliegue en la nube en **Render** con base de datos MySQL externa en **Aiven**.

---

## Arquitectura

```
                              ┌───────────────────┐
                              │   EurekaServer    │  (8761)
                              │  Service Registry │
                              └─────────┬─────────┘
                                        │ se registran todos
              ┌─────────────────────────┼─────────────────────────┐
              │                         │                         │
        ┌─────▼──────┐            ┌─────▼──────┐           ┌─────▼─────┐
        │  Cliente   │            │  Mascota   │           │Trabajador │  ...y los demás
        │   (8080)   │◄───────────│   (8081)   │           │  (8082)   │  microservicios
        │  JWT Login │  WebClient └────────────┘           └───────────┘
        └────────────┘
              ▲
              │ lb://
        ┌─────┴───────┐
        │  Gateway    │  (8090) — punto único de entrada
        │ Spring Cloud│
        │   Gateway   │
        └─────┬───────┘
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
| 9 | Facturación | 8088 | facturacion_db | Boletas/facturas → llama a Cliente, Consultas y Servicios |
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
      └------------------> Consultas
      └------------------> Servicios
Notificaciones --WebClient--> Cliente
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
- SLF4J para logs estructurados en Controller y Service
- WebClient + Eureka (`lb://`) para comunicación entre microservicios
- **Eureka Server** como registro central de los 10 microservicios + Gateway
- **API Gateway** (Spring Cloud Gateway) como punto único de entrada
- **JWT** (Login exclusivo en el microservicio Cliente, puerto 8080)
- **Swagger/OpenAPI** en todos los microservicios (`/swagger-ui.html`)
- **JUnit 5 + Mockito**: al menos una clase de test por microservicio
- Perfiles **dev/prod** vía Spring Profiles (`application-dev.yml` / `application-prod.yml`)
- **Docker** (Dockerfile multi-stage por módulo) + **Docker Compose** (todo el sistema con un solo comando)

---

## Requisitos previos

**Opción A — Docker Compose (recomendada):** solo **Docker Desktop** instalado. Sin Java, sin Maven, sin Laragon.

**Opción B — Laragon + IntelliJ (sin Docker):**
- Laragon con MySQL corriendo en puerto 3306
- Java 21 (JDK 21) y Maven instalados
- IntelliJ IDEA

---

## Opción A — Ejecutar todo con Docker Compose (recomendado)

Es la forma más simple: un solo comando levanta los 13 contenedores (MySQL + EurekaServer + 10 microservicios + Gateway). No se necesita Java, Maven ni Laragon.

```bash
# 1. (Opcional) Crear archivo de variables de entorno
#    Si se omite este paso, docker-compose usa los valores por defecto
#    (contraseña MySQL = "root", JWT con clave por defecto).
#
#    Linux / Mac:
cp .env.example .env
#    Windows (PowerShell o CMD):
copy .env.example .env

# 2. Construir y levantar todo (primera vez tarda varios minutos — descarga dependencias Maven)
docker compose up -d --build

# 3. Verificar que todos los contenedores estén corriendo
docker compose ps

# 4. Ver logs de un servicio en particular
docker compose logs -f gateway
```

Una vez levantado, acceder a través del Gateway en `http://localhost:8090` y al dashboard de Eureka en `http://localhost:8761`.

Para apagar:

```bash
docker compose down        # detiene los contenedores
docker compose down -v     # además borra el volumen de MySQL (datos)
```

> **Nota:** El MySQL del Compose usa el puerto **3307** en el host (para no chocar con Laragon si está corriendo). Los microservicios dentro de Docker se hablan internamente por el puerto 3306 — no hay nada que ajustar.

---

## Opción B — Ejecutar en modo desarrollo local (Laragon + IntelliJ)

### 1. Crear las bases de datos

Abrir HeidiSQL o phpMyAdmin en Laragon y ejecutar el archivo `crear_bases_de_datos.sql` incluido en el proyecto (crea las 10 bases necesarias).

### 2. Abrir en IntelliJ IDEA

Abrir cada microservicio como proyecto independiente: File → Open → seleccionar la carpeta del microservicio. Asegurarse de que el SDK configurado sea Java 21.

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

Sin definir `SPRING_PROFILES_ACTIVE`, todos arrancan en perfil `dev` (apuntan a `localhost:3306` y a Eureka en `localhost:8761`). Las tablas y datos de prueba se crean automáticamente mediante Flyway + DataFaker.

Verificar en `http://localhost:8761` que los 10 microservicios + Gateway aparezcan registrados antes de probar.

---

## Despliegue en la nube — Render

### URLs públicas

| Servicio | URL pública |
|---|---|
| **Eureka Server** | https://eureka-server-2449.onrender.com |
| **Gateway** | https://gateway-c8v6.onrender.com |
| Cliente | https://cliente-8vb9.onrender.com |
| Mascota | https://mascota-gpoa.onrender.com |
| Trabajador | https://trabajador.onrender.com |
| Consultas | https://consultas-6m84.onrender.com |
| FichasMedicas | https://fichasmedicas.onrender.com |
| Servicios | https://servicios-eh6g.onrender.com |
| Inventario | https://inventario-5twn.onrender.com |
| Citas | https://citas-un1c.onrender.com |
| Facturación | https://facturacion-o14f.onrender.com |
| Notificaciones | https://notificaciones-1frs.onrender.com |

### Login en producción

```
POST https://gateway-c8v6.onrender.com/auth/login
Content-Type: application/json

{"username": "admin", "password": "1234"}
```

### Cold starts — plan gratuito de Render

Los servicios free se **duermen tras ~15 min sin tráfico** y tardan 20 seg – 2 min en volver (Cliente es el más lento por Spring Security). Antes de una demo:

1. Abrir primero el dashboard de Eureka: `https://eureka-server-2449.onrender.com`
2. Luego abrir cada URL de la tabla de arriba (o al menos las que se van a mostrar)
3. Esperar 1-2 minutos hasta que aparezcan en el dashboard de Eureka

Para mantenerlos despiertos de forma automática (opcional): [UptimeRobot](https://uptimerobot.com) → crear monitor HTTP para cada URL, intervalo cada 5 minutos (plan gratuito).

### Base de datos en producción

El sistema en Render usa **MySQL externo en Aiven** (las 10 bases ya están creadas). Si se necesita redesplegar en otro servicio cloud, configurar en cada microservicio las siguientes variables de entorno:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:mysql://<host>:<puerto>/<base>?useSSL=true&serverTimezone=America/Santiago` |
| `DB_USERNAME` | usuario de la base |
| `DB_PASSWORD` | contraseña de la base |
| `EUREKA_URL` | URL pública del EurekaServer + `/eureka/` |
| `JWT_SECRET` | solo en Cliente — clave secreta JWT |
| `JWT_EXPIRATION_MS` | solo en Cliente — ej. `3600000` (1 hora) |

`PORT` lo asigna Render automáticamente, no hay que definirlo.

---

## Login JWT

Solo el microservicio **Cliente** tiene Spring Security + JWT. Los endpoints `/api/v1/clientes/**` exigen el token en el header; los demás microservicios no tienen seguridad propia y sus endpoints son públicos.

**Local (vía Gateway):**
```
POST http://localhost:8090/auth/login
Body: {"username": "admin", "password": "1234"}
```

**Producción (vía Gateway):**
```
POST https://gateway-c8v6.onrender.com/auth/login
Body: {"username": "admin", "password": "1234"}
```

Respuesta: un token JWT. Incluirlo en las peticiones a `/api/v1/clientes/**`:

```
Authorization: Bearer <token>
```

---

## Documentación interactiva (Swagger)

Cada microservicio expone su propia documentación en `/swagger-ui.html`. El Gateway **no** agrega Swagger — hay que acceder directamente al microservicio. El spec OpenAPI en JSON también está disponible en `/v3/api-docs` de cada microservicio (mismo host/puerto, cambiando la ruta).

| Microservicio | Local | Producción |
|---|---|---|
| Cliente | http://localhost:8080/swagger-ui.html | https://cliente-8vb9.onrender.com/swagger-ui.html |
| Mascota | http://localhost:8081/swagger-ui.html | https://mascota-gpoa.onrender.com/swagger-ui.html |
| Trabajador | http://localhost:8082/swagger-ui.html | https://trabajador.onrender.com/swagger-ui.html |
| Consultas | http://localhost:8083/swagger-ui.html | https://consultas-6m84.onrender.com/swagger-ui.html |
| FichasMedicas | http://localhost:8084/swagger-ui.html | https://fichasmedicas.onrender.com/swagger-ui.html |
| Servicios | http://localhost:8085/swagger-ui.html | https://servicios-eh6g.onrender.com/swagger-ui.html |
| Inventario | http://localhost:8086/swagger-ui.html | https://inventario-5twn.onrender.com/swagger-ui.html |
| Citas | http://localhost:8087/swagger-ui.html | https://citas-un1c.onrender.com/swagger-ui.html |
| Facturación | http://localhost:8088/swagger-ui.html | https://facturacion-o14f.onrender.com/swagger-ui.html |
| Notificaciones | http://localhost:8089/swagger-ui.html | https://notificaciones-1frs.onrender.com/swagger-ui.html |

---

## Pruebas unitarias

Cada microservicio tiene al menos una clase de test (JUnit 5 + Mockito) en `src/test/java`, probando la capa de Service con mocks del Repository. Para correr los tests de un módulo:

```bash
cd Mascota && mvn test
```

---

## Evidencia de pruebas

Como respaldo del funcionamiento del sistema (sugerido por la coordinación de la asignatura), se recomienda adjuntar capturas de pantalla y/o un video corto mostrando las pruebas con Postman contra los endpoints principales, tanto en local como en Render.

Las capturas están en la carpeta [`Evidencias/`](./Evidencias), numeradas en el orden en que se ejecutaron (login → CRUD por microservicio → casos de error de validación, "no encontrado" y "sin autorización").

---

## Endpoints por microservicio

Todos los endpoints (salvo el login) van bajo el prefijo `/api/v1/...`. Usando el Gateway local (`http://localhost:8090`) o el de producción (`https://gateway-c8v6.onrender.com`) la ruta es idéntica.

> **Seguridad:** solo los endpoints de **Cliente** (`/api/v1/clientes/**`) requieren el header `Authorization: Bearer <token>`. Los otros 9 microservicios no tienen seguridad propia — sus endpoints son públicos.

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

```json
// POST y PUT /api/v1/clientes
{
  "nombre": "Juan Pérez",
  "rut": "12345678-9",
  "telefono": "+56912345678",
  "email": "juan.perez@gmail.com",
  "direccion": "Av. Siempre Viva 1234, Santiago",
  "fechaRegistro": "2026-06-25"
}
```

### Mascota (8081)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/mascotas | Listar activas |
| GET | /api/v1/mascotas/{id} | Buscar por ID |
| GET | /api/v1/mascotas/cliente/{idCliente} | Mascotas de un cliente |
| POST | /api/v1/mascotas | Crear mascota |
| PUT | /api/v1/mascotas/{id} | Actualizar |
| DELETE | /api/v1/mascotas/{id} | Baja lógica |

```json
// POST y PUT /api/v1/mascotas
{
  "nombre": "Firulais",
  "especie": "Perro",
  "raza": "Labrador",
  "fechaNacimiento": "2022-03-10",
  "peso": 18.5,
  "idCliente": 1
}
```
Especies permitidas: `Perro`, `Gato`, `Ave`, `Conejo`, `Hamster`, `Reptil`, `Otro`.

### Trabajador (8082)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/trabajadores | Listar activos |
| GET | /api/v1/trabajadores/{id} | Buscar por ID |
| GET | /api/v1/trabajadores/cargo/{cargo} | Buscar por cargo |
| POST | /api/v1/trabajadores | Crear trabajador |
| PUT | /api/v1/trabajadores/{id} | Actualizar |
| DELETE | /api/v1/trabajadores/{id} | Baja lógica |

```json
// POST y PUT /api/v1/trabajadores
{
  "nombre": "María González",
  "rut": "11223344-5",
  "cargo": "Veterinario",
  "especialidad": "Cirugía",
  "telefono": "+56987654321",
  "email": "maria.gonzalez@veterinaria.cl",
  "fechaContratacion": "2024-01-15"
}
```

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

```json
// POST y PUT /api/v1/consultas
{
  "idMascota": 1,
  "idTrabajador": 1,
  "fechaConsulta": "2026-07-01",
  "horaConsulta": "10:30:00",
  "motivo": "Control anual de vacunas",
  "diagnostico": "Sano",
  "tratamiento": "Ninguno",
  "estado": "PENDIENTE",
  "observaciones": "Sin novedades"
}
```
Estados válidos: `PENDIENTE`, `EN_CURSO`, `COMPLETADA`, `CANCELADA`. Si no se envía `estado`, queda `PENDIENTE` por defecto.

### FichasMedicas (8084)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/fichas-medicas | Listar todas |
| GET | /api/v1/fichas-medicas/{id} | Buscar por ID |
| GET | /api/v1/fichas-medicas/mascota/{idMascota} | Ficha de una mascota |
| POST | /api/v1/fichas-medicas | Crear ficha |
| PUT | /api/v1/fichas-medicas/{id} | Actualizar |
| DELETE | /api/v1/fichas-medicas/{id} | Eliminar |

```json
// POST y PUT /api/v1/fichas-medicas
{
  "idMascota": 1,
  "idConsultaUltima": 1,
  "grupoSanguineo": "DEA 1.1+",
  "alergias": "Ninguna conocida",
  "enfermedadesCronicas": "Ninguna",
  "medicamentosActuales": "Ninguno",
  "vacunas": "Antirrábica, Sextuple",
  "pesoActual": 18.5,
  "fechaUltimaActualizacion": "2026-06-25",
  "observacionesGenerales": "Mascota saludable"
}
```

### Servicios (8085)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/servicios | Listar todos |
| GET | /api/v1/servicios/{id} | Buscar por ID |
| GET | /api/v1/servicios/buscar?nombre=vacuna | Buscar por nombre |
| POST | /api/v1/servicios | Crear servicio |
| PUT | /api/v1/servicios/{id} | Actualizar |
| DELETE | /api/v1/servicios/{id} | Baja lógica |

```json
// POST y PUT /api/v1/servicios
{
  "nombre": "Vacunacion antirrabica",
  "descripcion": "Aplicacion de vacuna antirrabica anual para perros y gatos",
  "precio": 15000,
  "duracionMinutos": 30
}
```

### Inventario (8086)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/inventario | Listar todo |
| GET | /api/v1/inventario/stock-bajo | Insumos con stock bajo |
| GET | /api/v1/inventario/{id} | Buscar por ID |
| POST | /api/v1/inventario | Crear ítem |
| PUT | /api/v1/inventario/{id} | Actualizar datos (no modifica stock) |
| PATCH | /api/v1/inventario/{id}/stock | Mover stock (entrada o salida) |
| DELETE | /api/v1/inventario/{id} | Baja lógica |

```json
// POST y PUT /api/v1/inventario
{
  "nombre": "Alimento para perro adulto 15kg",
  "categoria": "Alimentos",
  "stockActual": 20,
  "stockMinimo": 5,
  "precioUnitario": 35000
}

// PATCH /api/v1/inventario/{id}/stock
{"cantidad": 10, "tipoMovimiento": "SALIDA"}
```
`tipoMovimiento`: `ENTRADA` o `SALIDA`. Una salida no puede dejar el stock negativo.

### Citas (8087)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/citas | Listar todas |
| GET | /api/v1/citas/{id} | Buscar por ID |
| GET | /api/v1/citas/mascota/{idMascota} | Citas de una mascota |
| GET | /api/v1/citas/trabajador/{idTrabajador} | Citas de un trabajador |
| POST | /api/v1/citas | Crear cita |
| PATCH | /api/v1/citas/{id}/estado | Cambiar estado de la cita |
| DELETE | /api/v1/citas/{id} | Cancelar (baja lógica vía estado CANCELADA) |

```json
// POST /api/v1/citas
{
  "idMascota": 1,
  "idTrabajador": 1,
  "fechaHora": "2026-07-15T10:30:00",
  "motivo": "Control de vacunas"
}

// PATCH /api/v1/citas/{id}/estado
{"estado": "CONFIRMADA"}
```
Estados: `PENDIENTE`, `CONFIRMADA`, `CANCELADA`, `COMPLETADA`. Valida que la mascota y el trabajador existan, y que el trabajador no tenga otra cita a la misma hora.

### Facturación (8088)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/facturas | Listar todas |
| GET | /api/v1/facturas/{id} | Buscar por ID |
| GET | /api/v1/facturas/cliente/{idCliente} | Facturas de un cliente |
| POST | /api/v1/facturas | Crear factura |
| PATCH | /api/v1/facturas/{id}/pagar | Marcar como pagada |
| PATCH | /api/v1/facturas/{id}/anular | Anular factura |

```json
// POST /api/v1/facturas
{
  "idCliente": 1,
  "idConsulta": 1,
  "idServicio": 1,
  "metodoPago": "Efectivo"
}
```
`metodoPago`: `Efectivo`, `Debito`, `Credito`, `Transferencia`. El monto neto se obtiene del precio del servicio y el IVA (19%) se calcula automáticamente. Una consulta solo puede facturarse una vez.

### Notificaciones (8089)

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/v1/notificaciones | Listar todas |
| GET | /api/v1/notificaciones/{id} | Buscar por ID |
| GET | /api/v1/notificaciones/cliente/{idCliente} | Notificaciones de un cliente |
| POST | /api/v1/notificaciones | Crear notificación |
| PATCH | /api/v1/notificaciones/{id}/estado | Cambiar estado |

```json
// POST /api/v1/notificaciones
{
  "idCliente": 1,
  "titulo": "Recordatorio de cita",
  "mensaje": "Su mascota tiene una cita programada para mañana a las 10:00",
  "tipo": "RECORDATORIO_CITA"
}

// PATCH /api/v1/notificaciones/{id}/estado
{"estado": "ENVIADA"}
```
Estados: `PENDIENTE` → `ENVIADA` → `LEIDA`, con `FALLIDA` como salida alternativa.

---

## Estructura del proyecto

```
veterinaria/
├── crear_bases_de_datos.sql    ← crea las 10 bases (Laragon o init de Docker)
├── docker-compose.yml          ← orquestación completa local
├── .env.example                ← plantilla de variables de entorno
├── .gitignore
├── README.md
├── RENDER_DEPLOY.md            ← guía de redespliegue paso a paso en Render
├── Evidencias/                 ← capturas de pantalla de las pruebas con Postman
├── EurekaServer/               (Puerto 8761 - Service Registry)
├── Gateway/                    (Puerto 8090 - API Gateway)
├── Cliente/                    (Puerto 8080 - incluye JWT)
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
├── Trabajador/               (Puerto 8082)
├── Consultas/                (Puerto 8083)
├── FichasMedicas/            (Puerto 8084)
├── Servicios/                (Puerto 8085)
├── Inventario/               (Puerto 8086)
├── Citas/                    (Puerto 8087)
├── Facturacion/              (Puerto 8088)
└── Notificaciones/           (Puerto 8089)
```

Cada uno de los 10 microservicios sigue exactamente la misma estructura interna que Cliente (Controller / Service / Repository / Model / DTO / Exception / config), con sus propios tests, Dockerfile y los 3 perfiles YAML.

---

## Repositorio GitHub

[https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026](https://github.com/DiegoRobleM/Evaluacion-3-Fullstack-2026)
