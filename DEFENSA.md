# Guía de defensa individual — Diego Roble

Esta guía es solo para preparate. En la defensa real no se puede usar IA — el objetivo es que entiendas cada decisión lo suficientemente bien como para explicarla con tus palabras, sin leer.

Está escrita pensando en que estás recién aprendiendo las bases de programación, así que cada concepto se explica desde cero antes de decir "cómo se usó en este proyecto".

---

## 1. Cómo presentar el proyecto en 1 minuto (guion inicial)

Si el profesor abre con "cuéntame de tu proyecto", una respuesta segura:

> "Es un sistema de gestión para una veterinaria, dividido en 10 microservicios independientes con Spring Boot — cada uno con su propia base de datos. Se comunican entre sí a través de un Eureka Server que los registra, y todo el tráfico externo entra por un único API Gateway. Hay login con JWT, datos de prueba generados con Faker, documentación Swagger en cada servicio, tests con JUnit y Mockito, y todo está dockerizado para poder levantarlo con un solo comando."

Esa frase sola ya toca casi todos los puntos de la rúbrica. Practícala hasta que te salga natural.

---

## 2. Microservicios: qué son y por qué se usó esto en vez de un solo programa grande

**La idea, en simple:** en vez de escribir un solo programa gigante que haga todo (un "monolito"), se divide el sistema en varios programas pequeños e independientes (microservicios), cada uno responsable de una sola parte del negocio (clientes, mascotas, citas, etc.). Cada uno tiene su propia base de datos y se puede programar, probar, desplegar y hasta caerse sin afectar directamente a los demás.

**Por qué se eligió esto para el proyecto:**
- Es lo que pide la rúbrica del ramo (mínimo 10 microservicios).
- Permite mostrar comunicación real entre servicios (WebClient), no solo CRUDs sueltos.
- Cada microservicio es más fácil de entender y de explicar por separado en la defensa — no tienes que explicar 10.000 líneas de una vez, sino un módulo chico a la vez.

**Pregunta típica: "¿Cuál es la desventaja de los microservicios?"**
Respuesta honesta: son más complejos de levantar y coordinar (hay que tener 12 programas corriendo a la vez, con red entre ellos), y si un servicio se cae, los que dependen de él pueden fallar. Por eso existen herramientas como Eureka (para que se encuentren entre sí) y el Gateway (para tener un solo punto de entrada).

---

## 3. Eureka Server: qué problema resuelve

**El problema:** si Mascota necesita preguntarle algo a Cliente, ¿cómo sabe en qué dirección (IP/puerto) está corriendo Cliente? Si lo escribieras a mano (`http://localhost:8080`), se rompe en cuanto cambias de máquina, de puerto, o si tienes varias copias del mismo servicio corriendo (escalado).

**La solución (Service Discovery):** Eureka Server es un "directorio telefónico" central. Cada microservicio, al arrancar, se registra en Eureka diciendo "yo soy el servicio `mascotas` y estoy en esta IP y puerto". Cuando otro servicio necesita hablarle, en vez de poner la IP fija, usa el **nombre lógico** del servicio (`lb://mascotas`), y es Spring Cloud (con la ayuda de Eureka) quien resuelve a qué IP/puerto real corresponde en ese momento.

**Dónde está en el proyecto:** `EurekaServer/` es el microservicio dedicado a esto (puerto 8761, dashboard visible en el navegador). Los otros 10 microservicios + el Gateway son "clientes Eureka": tienen la dependencia `spring-cloud-starter-netflix-eureka-client` y se registran automáticamente al arrancar (configurado en cada `application.yml`/`application-dev.yml`/`application-prod.yml`).

**Pregunta típica: "¿Qué pasa si Eureka Server se cae?"**
Los servicios que ya estaban registrados siguen funcionando un tiempo (cada cliente guarda en caché la lista de servicios), pero nuevos registros o cambios no se propagan. Por eso en producción normalmente se corre más de una instancia de Eureka — en este proyecto, por simplicidad académica, se usa una sola.

---

## 4. API Gateway: qué problema resuelve

**El problema:** sin Gateway, un cliente externo (Postman, un frontend) tendría que saber la URL exacta de cada uno de los 10 microservicios (10 puertos distintos) y manejar 10 configuraciones de CORS distintas.

**La solución:** el Gateway es un único punto de entrada (puerto 8090). El cliente externo solo conoce esa URL. El Gateway internamente decide, según la ruta de la petición (`/api/v1/mascotas/**`, `/api/v1/citas/**`, etc.), a cuál microservicio reenviarla — usando Eureka para resolver la dirección real (`lb://mascotas`, etc., igual que los microservicios entre sí).

**Dónde está en el proyecto:** `Gateway/src/main/resources/application.yml`, sección `spring.cloud.gateway.routes` — una entrada por cada uno de los 10 microservicios, mapeando un prefijo de ruta al nombre lógico del servicio.

**Pregunta típica: "¿Por qué no dejaste que el discovery automático del Gateway maneje las rutas solo?"**
Spring Cloud Gateway puede enrutar automáticamente a `/<nombre-servicio>/**` sin configurar nada (`discovery.locator.enabled: true`), pero se decidió definir rutas explícitas para tener control total sobre los prefijos (`/api/v1/...`) y que sea más fácil de explicar y depurar en la defensa.

---

## 5. JWT (login y seguridad)

**El problema:** HTTP es "sin estado" — el servidor no recuerda quién eres entre una petición y la siguiente. Si no hay nada, cualquiera podría llamar a cualquier endpoint sin identificarse.

**La solución (JWT — JSON Web Token):** al hacer login (`POST /auth/login` con usuario y clave), el servidor verifica las credenciales y, si son correctas, genera un **token firmado digitalmente** que contiene información del usuario (y una fecha de expiración). Ese token se le entrega al cliente, que debe enviarlo en cada petición protegida, en el header `Authorization: Bearer <token>`. El servidor valida la firma del token (sin tener que consultar una base de datos cada vez) y así sabe que la petición es legítima.

**Dónde está en el proyecto:** todo vive en el microservicio `Cliente` (puerto 8080):
- `AuthController` — expone `/auth/login`.
- `AuthService` — verifica usuario/clave.
- `security/JwtService` — genera y valida el token (firma con una clave secreta, `JWT_SECRET`).
- `security/JwtAuthenticationFilter` — intercepta cada petición entrante y revisa si tiene un token válido antes de dejarla pasar.
- `config/SecurityConfig` — define qué rutas son públicas (`/auth/login`) y cuáles requieren token.

**Pregunta típica: "¿Dónde se guarda la clave secreta del JWT?"**
En variable de entorno (`JWT_SECRET`), nunca hardcodeada en el código fuente que se sube a GitHub — tiene un valor por defecto solo para desarrollo local, definido en `application.yml` con la sintaxis `${JWT_SECRET:valor-default}`.

**Pregunta típica: "¿Qué pasa si el token expira?"**
El servidor rechaza la petición (401 Unauthorized) y el cliente tiene que volver a hacer login. El tiempo de expiración es configurable (`JWT_EXPIRATION_MS`).

---

## 6. Faker (DataFaker): para qué se usó

**El problema:** para probar el sistema (y para la defensa) se necesitan datos realistas — nombres, RUTs, fechas, direcciones — sin tener que escribirlos todos a mano.

**La solución:** la librería **DataFaker** genera datos aleatorios pero con forma realista (nombres que parecen nombres reales, no "asdasd"). En cada microservicio hay un `DataLoader` (o equivalente) que, al arrancar la aplicación, si la tabla está vacía, genera un set de registros de prueba usando Faker y los guarda en la base de datos.

**Pregunta típica: "¿Por qué no usaste solo los datos de Flyway (V1__init...)?"**
Flyway se usa para crear la **estructura** de las tablas (migraciones) y a veces algunos datos base fijos; Faker se usa para poblar con **volumen** de datos variados sin escribirlos a mano uno por uno, lo cual es mucho más realista para demostrar los endpoints de búsqueda/filtrado en la defensa.

---

## 7. Patrón CSR (Controller → Service → Repository)

**La idea:** separar responsabilidades en capas, cada una con un trabajo específico:
- **Controller**: recibe la petición HTTP, valida el formato de entrada (DTO), y devuelve la respuesta (`ResponseEntity`). No tiene lógica de negocio.
- **Service**: tiene la lógica de negocio real (reglas, validaciones, llamadas a otros microservicios vía WebClient). No sabe nada de HTTP.
- **Repository**: solo se encarga de hablar con la base de datos (vía Spring Data JPA), sin lógica de negocio.

**Por qué importa:** si todo estuviera mezclado en un solo archivo, sería difícil de testear (no podrías probar la lógica de negocio sin levantar una base de datos real) y difícil de mantener. Separado así, el Service se puede testear con un Repository "falso" (mock) — que es exactamente lo que hacen los tests con Mockito (ver siguiente sección).

---

## 8. Testing: JUnit 5 + Mockito

**Qué es un mock, en simple:** un mock es un objeto "de mentira" que reemplaza a una dependencia real (como el Repository, que normalmente hablaría con la base de datos) para poder testear el Service de forma aislada y rápida, sin necesitar una base de datos real corriendo. Tú le dices al mock "cuando te llamen con tal método, responde tal cosa" (`when(...).thenReturn(...)`), y luego verificas que el Service se comportó como esperabas.

**Estructura típica de un test en este proyecto** (ej. `MascotaServiceTest`):
```java
@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @InjectMocks
    private MascotaService mascotaService;

    @Test
    void deberiaListarMascotasActivas() {
        when(mascotaRepository.findByActivoTrue())
            .thenReturn(List.of(new Mascota(...)));

        var resultado = mascotaService.listarActivas();

        assertEquals(1, resultado.size());
        verify(mascotaRepository).findByActivoTrue();
    }
}
```
- `@Mock` crea el objeto falso.
- `@InjectMocks` crea el Service real, pero "inyectándole" los mocks en lugar de las dependencias reales.
- `when(...).thenReturn(...)` define el comportamiento simulado.
- `assertEquals` / `assertTrue` etc. verifican el resultado.
- `verify(...)` confirma que efectivamente se llamó al método esperado.

**Pregunta típica: "¿Por qué no probaste contra la base de datos real?"**
Eso sería un test de integración, no unitario — sería más lento, dependería de que MySQL esté corriendo, y mezclaría la responsabilidad de probar "mi lógica" con "que la base de datos funcione". Los tests unitarios con mocks prueban solo la lógica del Service de forma aislada y rápida.

**Para correrlos:** `cd <Modulo> && mvn test` (requiere JDK 21 y Maven instalados; en este sandbox de preparación no se pudo compilar, así que es importante que tú los corras localmente antes de la defensa para confirmar que pasan).

---

## 9. Swagger / OpenAPI

**Qué es:** una documentación interactiva, generada automáticamente a partir de anotaciones en el código (`@Tag`, `@Operation`, etc.), que muestra todos los endpoints disponibles, qué parámetros reciben y qué devuelven — y permite probarlos directo desde el navegador, sin necesitar Postman.

**Dónde verlo:** `http://localhost:<puerto>/swagger-ui.html` en cualquier microservicio corriendo.

**Por qué importa para la defensa:** es la forma más rápida de mostrarle al profesor "aquí están todos los endpoints de este microservicio" sin tener que abrir el código.

---

## 10. Perfiles dev/prod (Spring Profiles)

**El problema:** la configuración para desarrollar en tu computador (MySQL local de Laragon, Eureka en `localhost`) es distinta a la configuración para producción (Docker o Render, donde las direcciones cambian y las contraseñas no deberían quedar escritas en el código).

**La solución:** Spring permite tener varios archivos de configuración:
- `application.yml` — configuración común a ambos entornos.
- `application-dev.yml` — solo para desarrollo local.
- `application-prod.yml` — solo para producción, leyendo todo desde **variables de entorno** (`${DB_URL}`, `${DB_USERNAME}`, etc.) en vez de tener valores fijos.

Cuál perfil se activa se decide con la variable `SPRING_PROFILES_ACTIVE` (por defecto `dev` si no se define nada, ver `application.yml`: `spring.profiles.active: ${SPRING_PROFILES_ACTIVE:dev}`).

**Pregunta típica: "¿Por qué no pusiste la contraseña de la base de datos directo en el yml?"**
Porque ese archivo se sube a GitHub (público). En `prod` todas las credenciales vienen de variables de entorno, que se configuran por fuera del código (en Docker Compose vía `.env`, o en el panel de Render).

---

## 11. Docker y Docker Compose

**Qué es Docker, en simple:** una forma de empaquetar una aplicación junto con todo lo que necesita para correr (su propio "mini sistema operativo" liviano), para que funcione igual sin importar en qué computador se ejecute. Cada microservicio tiene su propio `Dockerfile`, que define cómo construir su imagen.

**Build multi-stage (por qué tiene 2 partes el Dockerfile):**
```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build   # Etapa 1: compilar
...
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine           # Etapa 2: solo correr
COPY --from=build /app/target/<Modulo>-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```
La primera etapa usa una imagen con Maven completo para **compilar** el `.jar`. La segunda etapa usa una imagen mucho más liviana (solo el Java Runtime, sin Maven ni el código fuente) y copia únicamente el `.jar` ya compilado. Resultado: la imagen final es más chica y rápida de desplegar, porque no carga las herramientas de compilación que ya no se necesitan en producción.

**Qué es Docker Compose:** un archivo (`docker-compose.yml`) que describe **todos** los contenedores que forman el sistema (MySQL, EurekaServer, los 10 microservicios, Gateway) y cómo se conectan entre sí, para levantarlos todos juntos con un solo comando (`docker compose up -d --build`) en vez de 12 comandos manuales.

**Pregunta típica: "¿Por qué los microservicios en Docker Compose usan el perfil `prod` y no uno especial de Docker?"**
Decisión de diseño: el perfil `prod` ya está pensado para leer todo desde variables de entorno (sin valores fijos), que es exactamente lo que necesita Docker Compose (los hostnames de los contenedores, como `mysql` o `eureka-server`, se pasan como variables de entorno en el mismo `docker-compose.yml`). Crear un tercer perfil solo para Docker habría sido duplicar configuración sin necesidad.

---

## 12. Render (despliegue en la nube)

Ver `RENDER_DEPLOY.md` para el detalle completo. Lo esencial para la defensa:

- Render no tiene MySQL administrado gratis (solo Postgres/Redis) → se usa un proveedor externo gratuito de MySQL (ej. Aiven) para la base de datos.
- El plan gratis "duerme" un servicio tras 15 minutos sin tráfico (cold start de ~1 minuto al despertar) → por eso la recomendación es mostrar **Docker Compose local** como demo principal en la defensa, y Render como evidencia adicional de que el despliegue en la nube funciona.
- Los servicios entre sí, en Render, se comunican por una "red privada" interna (no por la URL pública `.onrender.com`, que solo expone el puerto 443).

**Pregunta típica: "¿Por qué no usaste Railway?"**
Se evaluó, pero se optó por Render porque ofrece Docker nativo en el plan gratuito y permite desplegar los 12 servicios sin necesitar tarjeta de crédito, manteniendo el mismo Dockerfile que se usa localmente.

---

## 13. Preguntas trampa / detalles a tener claros

- **"Muéstrame en el código dónde se valida el token JWT."** → `Cliente/src/main/java/Veterinaria/Cliente/security/JwtAuthenticationFilter.java`.
- **"¿Qué pasa si llamas a un endpoint protegido sin token?"** → 401 Unauthorized, manejado por el filtro de seguridad antes de llegar al Controller.
- **"¿Cómo sabe Mascota la dirección de Cliente sin tenerla hardcodeada?"** → Vía `WebClient.builder()` configurado con balanceo de carga (`@LoadBalanced` o equivalente) apuntando a `lb://clientes`; Eureka resuelve el nombre lógico a la IP/puerto real en ese momento.
- **"¿Qué pasa si apagas Eureka y dejas los microservicios corriendo?"** → Siguen respondiendo peticiones directas (su API REST no depende de Eureka para funcionar), pero deja de poder resolverse `lb://` para llamadas entre servicios nuevas, y el Gateway no podría enrutar a servicios que no estén ya en su caché.
- **"¿Por qué Citas y Facturación no tienen PUT/actualizar?"** → Decisión de diseño: una cita o una factura ya emitida normalmente no se "edita", se anula o se crea una nueva — refleja una regla de negocio real, no una omisión accidental. (Si el profesor lo cuestiona, está bien decir que se podría agregar un endpoint de cambio de estado como mejora futura.)
- **"Esto lo hiciste con ayuda de IA, ¿cierto?"** → Sé honesto si te preguntan directamente sobre el proceso de preparación: la práctica fue armada con apoyo de IA como herramienta de estudio (permitido fuera de la defensa, según las reglas del encargo), pero lo importante es que tú entiendes y puedes explicar cada parte — que es justamente para lo que sirve esta guía.

---

## 14. Checklist antes de la defensa

- [ ] Corriste `mvn test` en al menos 3-4 módulos distintos y confirmaste que los tests pasan en tu máquina.
- [ ] Levantaste todo con `docker compose up -d --build` y confirmaste que los 12 contenedores quedan arriba (`docker compose ps`).
- [ ] Revisaste el dashboard de Eureka (`localhost:8761`) y viste los 10 microservicios + Gateway registrados.
- [ ] Probaste el login (`POST /auth/login`) y una petición protegida con el token, vía Gateway (`localhost:8090`).
- [ ] Abriste Swagger de al menos 2-3 microservicios y probaste un endpoint desde ahí.
- [ ] Puedes explicar, sin mirar el código, qué hace cada uno de los 10 microservicios y con cuáles otros se comunica.
- [ ] Puedes explicar la diferencia entre `application.yml`, `application-dev.yml` y `application-prod.yml`.
- [ ] Puedes explicar qué hace un mock en un test y por qué se usa.
- [ ] Repasaste la sección 13 (preguntas trampa) de esta guía.
- [ ] Tienes Docker Compose local como plan A para la demo, y Render como respaldo/evidencia adicional — no dependas solo de Render en vivo.
