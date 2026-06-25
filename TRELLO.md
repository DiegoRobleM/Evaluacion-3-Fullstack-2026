# Plantilla de tablero Trello — Evaluación 3 Fullstack

Este archivo es la plantilla para armar el tablero real en trello.com. Cuando esté creado, reemplazar el enlace de abajo y dejarlo también en el README.

**Enlace al tablero:** _(pendiente — pegar aquí la URL una vez creado)_

---

## Listas (columnas) del tablero

1. **Backlog** — todo lo que falta por hacer.
2. **En progreso** — en lo que cada uno está trabajando ahora.
3. **En revisión** — terminado por el autor, pendiente de que otro integrante lo revise.
4. **Hecho** — terminado y verificado.

---

## Etiquetas (labels) sugeridas

| Etiqueta | Color | Uso |
|---|---|---|
| Backend | Azul | Código de un microservicio |
| Infra | Morado | Docker, Eureka, Gateway, Render |
| Testing | Verde | Tests unitarios |
| Docs | Amarillo | README, Swagger, guía de defensa |
| Bug | Rojo | Corrección de errores |

---

## Tarjetas sugeridas (una por funcionalidad real entregada)

Copiar cada una como tarjeta en la lista que corresponda según el avance real del equipo. Asignar a quien corresponda.

### Microservicios

- [ ] Cliente — CRUD + Login JWT
- [ ] Mascota — CRUD + comunicación con Cliente
- [ ] Trabajador — CRUD
- [ ] Consultas — CRUD + comunicación con Mascota y Trabajador
- [ ] FichasMedicas — CRUD + comunicación con Mascota y Consultas
- [ ] Servicios — CRUD (catálogo de servicios/tratamientos)
- [ ] Inventario — CRUD (stock de insumos)
- [ ] Citas — CRUD + comunicación con Mascota y Trabajador
- [ ] Facturación — CRUD + comunicación con Cliente
- [ ] Notificaciones — CRUD

### Infraestructura

- [ ] EurekaServer — Service Registry
- [ ] Gateway — rutas para los 10 microservicios
- [ ] Integrar Eureka Client en los 10 microservicios
- [ ] Perfiles YAML dev/prod en todos los módulos
- [ ] Dockerfile + .dockerignore por módulo
- [ ] docker-compose.yml (orquestación completa)
- [ ] Despliegue en Render

### Calidad

- [ ] DataFaker en los 10 microservicios
- [ ] Tests JUnit + Mockito (mínimo 1 por microservicio)
- [ ] Swagger/OpenAPI en los 10 microservicios
- [ ] Revisión de cobertura de tests (JaCoCo)

### Documentación y entrega

- [ ] README.md actualizado
- [ ] RENDER_DEPLOY.md
- [ ] DEFENSA.md (guía de estudio individual)
- [ ] Repo de GitHub con historial de commits
- [ ] Tablero Trello (este)

---

## Cómo repartir las tarjetas entre el equipo

Sugerencia simple: cada integrante toma 2-3 microservicios completos (de inicio a fin: código + test + Docker), y las tareas de infraestructura/documentación se reparten según quién tenga más experiencia en cada área. Lo importante para la rúbrica es que el tablero refleje movimiento real de tarjetas a lo largo del tiempo (no todo creado y cerrado el mismo día).
