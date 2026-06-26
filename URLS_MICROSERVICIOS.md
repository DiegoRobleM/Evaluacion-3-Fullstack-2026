# URLs de los microservicios — Veterinaria

Catálogo de endpoints. Las rutas de cada bloque son **relativas**; pégales el prefijo según dónde estés probando.

**Local, directo al microservicio (sin Gateway):**

| Servicio | Puerto |
|---|---|
| Cliente | `http://localhost:8080` |
| Mascota | `http://localhost:8081` |
| Trabajador | `http://localhost:8082` |
| Consultas | `http://localhost:8083` |
| FichasMedicas | `http://localhost:8084` |
| Servicios | `http://localhost:8085` |
| Inventario | `http://localhost:8086` |
| Citas | `http://localhost:8087` |
| Facturacion | `http://localhost:8088` |
| Notificaciones | `http://localhost:8089` |
| Gateway | `http://localhost:8090` |
| EurekaServer | `http://localhost:8761` |

**Local, vía Gateway:** `http://localhost:8090`

**Producción (Render), vía Gateway:** `https://gateway-c8v6.onrender.com`

> Para usar el Gateway (local o prod) anteponer su base a cada ruta de abajo. Para pegarle directo al microservicio, usar su puerto de la tabla en vez del Gateway.

---

## CLIENTE
- Swagger: `http://localhost:8080/swagger-ui.html` (local) | `https://cliente-8vb9.onrender.com/swagger-ui.html` (prod)
- POST /auth/login
  body: `{"username":"admin","password":"1234"}`
- GET /api/v1/clientes
- GET /api/v1/clientes/{id}
- GET /api/v1/clientes/rut/{rut}
- POST /api/v1/clientes
  body:
  ```json
  {
    "nombre": "Juan Pérez",
    "rut": "12345678-9",
    "telefono": "+56912345678",
    "email": "juan.perez@gmail.com",
    "direccion": "Av. Siempre Viva 1234, Santiago",
    "fechaRegistro": "2026-06-25"
  }
  ```
- PUT /api/v1/clientes/{id}
  body: igual que el POST
- DELETE /api/v1/clientes/{id}

## MASCOTA
- Swagger: `http://localhost:8081/swagger-ui.html` (local) | `https://mascota-gpoa.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/mascotas
- GET /api/v1/mascotas/{id}
- GET /api/v1/mascotas/cliente/{idCliente}
- POST /api/v1/mascotas
  body:
  ```json
  {
    "nombre": "Firulais",
    "especie": "Perro",
    "raza": "Labrador",
    "fechaNacimiento": "2022-03-10",
    "peso": 18.5,
    "idCliente": 1
  }
  ```
  (especie permitida: Perro, Gato, Ave, Conejo, Hamster, Reptil, Otro)
- PUT /api/v1/mascotas/{id}
  body: igual que el POST
- DELETE /api/v1/mascotas/{id}  (baja lógica)

## TRABAJADOR
- Swagger: `http://localhost:8082/swagger-ui.html` (local) | `https://trabajador.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/trabajadores
- GET /api/v1/trabajadores/{id}
- GET /api/v1/trabajadores/cargo/{cargo}
- POST /api/v1/trabajadores
  body:
  ```json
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
- PUT /api/v1/trabajadores/{id}
  body: igual que el POST
- DELETE /api/v1/trabajadores/{id}  (baja lógica)

## CONSULTAS
- Swagger: `http://localhost:8083/swagger-ui.html` (local) | `https://consultas-6m84.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/consultas
- GET /api/v1/consultas/{id}
- GET /api/v1/consultas/mascota/{idMascota}
- GET /api/v1/consultas/trabajador/{idTrabajador}
- GET /api/v1/consultas/estado/{estado}  (PENDIENTE | EN_CURSO | COMPLETADA | CANCELADA)
- GET /api/v1/consultas/fecha?fecha=2026-07-01
- POST /api/v1/consultas
  body:
  ```json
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
  ("estado" es opcional: si no se envía, queda PENDIENTE por defecto)
- PUT /api/v1/consultas/{id}
  body: igual que el POST
- DELETE /api/v1/consultas/{id}  (eliminación definitiva)

## FICHASMEDICAS
- Swagger: `http://localhost:8084/swagger-ui.html` (local) | `https://fichasmedicas.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/fichas-medicas
- GET /api/v1/fichas-medicas/{id}
- GET /api/v1/fichas-medicas/mascota/{idMascota}
- POST /api/v1/fichas-medicas
  body:
  ```json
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
- PUT /api/v1/fichas-medicas/{id}
  body: igual que el POST
- DELETE /api/v1/fichas-medicas/{id}  (eliminación definitiva)

## SERVICIOS
- Swagger: `http://localhost:8085/swagger-ui.html` (local) | `https://servicios-eh6g.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/servicios
- GET /api/v1/servicios/{id}
- GET /api/v1/servicios/buscar?nombre=vacuna
- POST /api/v1/servicios
  body:
  ```json
  {
    "nombre": "Vacunacion antirrabica",
    "descripcion": "Aplicacion de vacuna antirrabica anual para perros y gatos",
    "precio": 15000,
    "duracionMinutos": 30
  }
  ```
- PUT /api/v1/servicios/{id}
  body: igual que el POST
- DELETE /api/v1/servicios/{id}  (baja lógica)

## INVENTARIO
- Swagger: `http://localhost:8086/swagger-ui.html` (local) | `https://inventario-5twn.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/inventario
- GET /api/v1/inventario/stock-bajo
- GET /api/v1/inventario/{id}
- POST /api/v1/inventario
  body:
  ```json
  {
    "nombre": "Alimento para perro adulto 15kg",
    "categoria": "Alimentos",
    "stockActual": 20,
    "stockMinimo": 5,
    "precioUnitario": 35000
  }
  ```
- PUT /api/v1/inventario/{id}
  body: igual que el POST (no modifica el stock)
- PATCH /api/v1/inventario/{id}/stock
  body: `{"cantidad": 10, "tipoMovimiento": "SALIDA"}`  (ENTRADA | SALIDA — SALIDA no puede dejar stock negativo)
- DELETE /api/v1/inventario/{id}  (baja lógica)

## CITAS
- Swagger: `http://localhost:8087/swagger-ui.html` (local) | `https://citas-un1c.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/citas
- GET /api/v1/citas/{id}
- GET /api/v1/citas/mascota/{idMascota}
- GET /api/v1/citas/trabajador/{idTrabajador}
- POST /api/v1/citas
  body:
  ```json
  {
    "idMascota": 1,
    "idTrabajador": 1,
    "fechaHora": "2026-07-15T10:30:00",
    "motivo": "Control de vacunas"
  }
  ```
  (valida que mascota y trabajador existan, y que el trabajador no tenga otra cita a la misma hora)
- PATCH /api/v1/citas/{id}/estado
  body: `{"estado": "CONFIRMADA"}`  (PENDIENTE | CONFIRMADA | CANCELADA | COMPLETADA)
- DELETE /api/v1/citas/{id}  (cancela, baja lógica vía estado CANCELADA)

## FACTURACION
- Swagger: `http://localhost:8088/swagger-ui.html` (local) | `https://facturacion-o14f.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/facturas
- GET /api/v1/facturas/{id}
- GET /api/v1/facturas/cliente/{idCliente}
- POST /api/v1/facturas
  body:
  ```json
  {
    "idCliente": 1,
    "idConsulta": 1,
    "idServicio": 1,
    "metodoPago": "Efectivo"
  }
  ```
  (metodoPago: Efectivo | Debito | Credito | Transferencia. El monto se calcula solo desde el precio del servicio; una consulta solo puede facturarse una vez)
- PATCH /api/v1/facturas/{id}/pagar
- PATCH /api/v1/facturas/{id}/anular

## NOTIFICACIONES
- Swagger: `http://localhost:8089/swagger-ui.html` (local) | `https://notificaciones-1frs.onrender.com/swagger-ui.html` (prod)
- GET /api/v1/notificaciones
- GET /api/v1/notificaciones/{id}
- GET /api/v1/notificaciones/cliente/{idCliente}
- POST /api/v1/notificaciones
  body:
  ```json
  {
    "idCliente": 1,
    "titulo": "Recordatorio de cita",
    "mensaje": "Su mascota tiene una cita programada para manana a las 10:00",
    "tipo": "RECORDATORIO_CITA"
  }
  ```
  (queda en estado PENDIENTE al crearse)
- PATCH /api/v1/notificaciones/{id}/estado
  body: `{"estado": "ENVIADA"}`  (PENDIENTE → ENVIADA → LEIDA, con FALLIDA como salida alternativa)

---

### Notas
- Solo **Cliente** tiene Spring Security + JWT instalado (es el único `pom.xml` con `spring-boot-starter-security`). Eso significa: las rutas `/api/v1/clientes/**` SÍ exigen header `Authorization: Bearer <token>` (token obtenido en `/auth/login`); `/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**` y `/actuator/**` quedan públicas (`permitAll()` en `SecurityConfig`).
- Los otros 9 microservicios (Mascota, Trabajador, Consultas, FichasMedicas, Servicios, Inventario, Citas, Facturacion, Notificaciones) **no tienen seguridad propia** y el Gateway tampoco valida el token (no tiene `spring-boot-starter-security` ni filtro JWT) — sus endpoints están abiertos, se les puede pegar sin token.
- Las URLs públicas de Render completas están en `RENDER_URLS.md`.
- El **Gateway no expone Swagger agregado** (no tiene `springdoc` ni rutas hacia `/swagger-ui` o `/v3/api-docs` en su `application.yml`): hay que pegarle a cada microservicio directo por su puerto (local) o su URL propia de Render (prod), nunca a través del Gateway.
- Cada microservicio también expone su spec OpenAPI en JSON: agregar `/v3/api-docs` en vez de `/swagger-ui.html` a la misma base.
- Este archivo no se subió automáticamente a git — decide tú cuándo (o si) lo commiteas.
