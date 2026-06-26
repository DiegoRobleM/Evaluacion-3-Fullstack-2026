# URLs públicas en Render

Lista de los 12 servicios desplegados. El plan Free de Render duerme cada servicio
tras ~15 min sin tráfico, y tarda entre 20s y ~2 min en volver a levantar (Cliente es
el más lento por Spring Security + JWT). Antes de una demo o defensa, despertar todos
pegándole a su URL (en este orden: Eureka primero, después el resto).

## Infraestructura

| Servicio       | URL                                              |
|----------------|---------------------------------------------------|
| Eureka Server  | https://eureka-server-2449.onrender.com           |
| Gateway        | https://gateway-c8v6.onrender.com                  |

## Microservicios (10)

| Servicio        | URL                                              |
|-----------------|---------------------------------------------------|
| Cliente         | https://cliente-8vb9.onrender.com                  |
| Mascota         | https://mascota-gpoa.onrender.com                  |
| Trabajador      | https://trabajador.onrender.com                    |
| Consultas       | https://consultas-6m84.onrender.com                |
| Fichas Médicas  | https://fichasmedicas.onrender.com                 |
| Servicios       | https://servicios-eh6g.onrender.com                |
| Inventario      | https://inventario-5twn.onrender.com               |
| Citas           | https://citas-un1c.onrender.com                    |
| Facturación     | https://facturacion-o14f.onrender.com              |
| Notificaciones  | https://notificaciones-1frs.onrender.com           |

## Mantenerlos despiertos (opcional, recomendado antes de la defensa)

Servicio gratuito de ping externo, por ejemplo **UptimeRobot** (uptimerobot.com):

1. Crear cuenta gratis.
2. "Add New Monitor" → tipo HTTP(s) → pegar cada URL de la tabla de arriba.
3. Intervalo: cada 5 minutos (mínimo del plan free).
4. Repetir para los 12 servicios.

Alternativa: **cron-job.org**, permite intervalos de hasta 1 minuto.

## Ruta de login (a través del Gateway)

```
POST https://gateway-c8v6.onrender.com/auth/login
Content-Type: application/json

{"username":"admin","password":"1234"}
```
