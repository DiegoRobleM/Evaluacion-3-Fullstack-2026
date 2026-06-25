# Despliegue en Render

Este documento explica cómo desplegar el sistema completo (10 microservicios + Eureka Server + Gateway) en Render, y qué limitaciones reales tiene el plan gratuito que hay que conocer antes de la defensa.

## 1. Recomendación general

Para la defensa en vivo, usar **Docker Compose local** (`docker compose up -d --build`, ver raíz del proyecto) como demo principal: es 100% controlable, sin cold starts ni sorpresas de red. Desplegar en Render además, para cumplir el requisito de "despliegue en la nube" y poder mostrar las URLs públicas funcionando. No se recomienda depender únicamente de Render para la demo en vivo por las limitaciones de abajo.

## 2. Limitaciones del plan gratuito de Render (verificadas)

- **Cold starts**: un Web Service free se "duerme" tras 15 min sin tráfico y tarda ~1 minuto en volver a levantar ante la primera petición. Con 12 servicios interdependientes (Gateway → microservicio → Eureka), si varios están dormidos a la vez, la primera ronda de peticiones puede demorar o dar timeout.
- **750 horas gratis por mes** por workspace, repartidas entre todos los servicios free. Si se despliegan 12 servicios y se dejan corriendo 24/7, se agotan rápido (un solo servicio corriendo todo el mes ya consume ~730h). En la práctica esto no es un problema si los servicios se duermen solos cuando no hay tráfico (el tiempo dormido no cuenta), pero si se simula tráfico constante sí puede agotarse.
- **Render no ofrece MySQL administrado** como Postgres. Hay que usar una base de datos externa (ver sección 3) o auto-hospedar MySQL en Render con un disco persistente (requiere plan pagado, los discos no están disponibles en el free tier).
- **Red privada de Render**: todos los servicios de un mismo workspace y región pueden hablarse internamente vía un "Internal hostname" (formato `<nombre-servicio>-<hash>:<puerto>`, visible en el Dashboard de cada servicio en *Connect → Internal*). Esto es necesario porque el puerto interno de la app (8081, 8082, etc.) no es accesible directamente desde otro servicio usando solo la URL pública `https://...onrender.com` (esa URL sólo expone el puerto 443 vía el proxy de Render).

## 3. Base de datos: opciones

**Opción recomendada: MySQL externo gratuito** (ej. [Aiven](https://aiven.io/free-mysql-database) o TiDB Cloud, ambos compatibles con MySQL). Se crea una sola instancia y se usan sus 10 bases de datos (`clientes_db`, `mascotas_db`, etc. — ver `crear_bases_de_datos.sql`) o, si el proveedor solo permite una base por instancia gratuita, se crean varias instancias free. Esto no requiere tocar código: solo configurar `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` en cada servicio de Render.

**Opción alternativa**: auto-hospedar MySQL en Render como Private Service con disco persistente (plantilla oficial `render-examples/mysql`), pero esto normalmente exige un plan pagado para el disco.

## 4. Crear los servicios en Render

Para cada una de las 12 carpetas (`Cliente`, `Mascota`, `Trabajador`, `Consultas`, `FichasMedicas`, `Servicios`, `Inventario`, `Citas`, `Facturacion`, `Notificaciones`, `Gateway`, `EurekaServer`):

1. New → Web Service → conectar el repo de GitHub → **Root Directory**: la carpeta del microservicio (ej. `Mascota`).
2. **Runtime**: Docker (Render detecta el `Dockerfile` de cada carpeta automáticamente).
3. **Región**: la misma para los 12 servicios (obligatorio para que la red privada funcione).
4. **Plan**: Free.
5. Variables de entorno (Environment): ver tabla siguiente.

### Variables de entorno por servicio

Todas comparten `SPRING_PROFILES_ACTIVE=prod`. Adicionalmente:

| Servicio | Variables propias |
|---|---|
| EurekaServer | (ninguna obligatoria; opcional `EUREKA_HOSTNAME`) |
| Cualquier microservicio | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `EUREKA_URL` |
| Cliente (además) | `JWT_SECRET`, `JWT_EXPIRATION_MS` |
| Gateway | `EUREKA_URL` |

- `PORT` lo asigna Render automáticamente, no hay que definirlo a mano (cada `application-prod.yml` ya usa `${PORT:puerto-por-defecto}`).
- `EUREKA_URL` = URL pública del EurekaServer + `/eureka/`, ej. `https://eureka-server-xxxx.onrender.com/eureka/`.
- `DB_URL` con el formato `jdbc:mysql://<host>:<puerto>/<base>?useSSL=true&serverTimezone=America/Santiago` (ajustar según el proveedor externo elegido).

### Si el registro automático en Eureka falla entre servicios (fallback)

Cada microservicio y el Gateway ya tienen preparado este fallback en su `application-prod.yml` (no requiere tocar código, solo variables de entorno):

1. Ir al Dashboard del servicio en Render → **Connect → Internal** y copiar el "Internal hostname" (formato `nombre-servicio-xxxx`).
2. En ese mismo servicio, agregar las variables:
   - `EUREKA_PREFER_IP_ADDRESS=false`
   - `EUREKA_INSTANCE_HOSTNAME=<el-hostname-interno-copiado>`
3. Redesplegar. Esto hace que el servicio se registre en Eureka usando el hostname interno estable de Render en vez de la IP del contenedor.

Por defecto (sin estas dos variables) se registra por IP, que es lo que ya funciona en Docker Compose local; en Render puede o no ser necesario el fallback — probarlo primero sin él.

## 5. Orden de despliegue sugerido

1. Base de datos externa (que ya esté lista y accesible).
2. `EurekaServer`.
3. Los 10 microservicios (en cualquier orden, todos dependen solo de la base de datos y de Eureka).
4. `Gateway` al final (depende de que los demás ya estén registrados en Eureka).

## 6. Antes de la defensa en vivo

Si se va a mostrar Render funcionando en vivo: abrir manualmente la URL de cada servicio (o al menos Gateway + Eureka Server) unos 5-10 minutos antes para que "despierten" del cold start y alcancen a registrarse entre ellos. Tener siempre Docker Compose local como respaldo.

## 7. Checklist final

- [ ] Base de datos externa creada y con las 10 bases.
- [ ] 12 servicios creados en Render, misma región, runtime Docker.
- [ ] Variables de entorno configuradas en cada uno (tabla de la sección 4).
- [ ] EurekaServer levantado y accesible públicamente (dashboard de Eureka muestra los servicios registrados).
- [ ] Gateway responde y enruta correctamente a través de Eureka.
- [ ] Swagger UI accesible en al menos un servicio vía su URL pública (`/swagger-ui.html`).
