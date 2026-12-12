# Trazabilidad del Módulo 4 (`modulo-notificaciones-calidad`)

Responsable: Marcos Díaz-Pavón Romero · Actualizado: 12/12/2026 (`D-052`, `D-056`, `D-057`)

## Del requisito a las pruebas

| Caso de uso | Requisito | Issue | PR | Decisiones | Operaciones | Pruebas |
|---|---|---|---|---|---|---|
| CU-02.1 Emitir notificaciones | RF-02.1 | #26 | #28 | D-009, D-043 | `enviarRecordatorioCita`, `notificarInformeDisponible` | `NotificacionesCalidadServiceTest`, `ModuloNotificacionesTest`, `NotificacionesAlertasCalidadIso25010Test` |
| CU-02.2 Consultar notificaciones | RF-02.2 | #27 | #29 | D-010, D-043 | `GET /api/notificaciones`, `PUT /api/notificaciones/{id}/leida` | `NotificacionesCalidadConsultaTest`, `NotificacionRestControllerTest`, `NotificacionRepositoryJpaTest`, `NotificacionRepositoryJpaIntegrationTest`, `NotificacionRepositoryInMemoryTest` |
| CU-04 Incidencias y encuestas | RF-04 | #64 | #88 | D-042, D-043 | `POST` y `GET /api/notificaciones/incidencias` | `GestionIncidenciasServiceTest`, `IncidenciaRestControllerTest`, `IncidenciasIntegracionTest`, `ModuloNotificacionesCalidadIso25010Test` |
| CU-24 Alerta por hallazgo crítico | RF-24 | #13 | #61 | D-033, D-043 | `POST /api/notificaciones/alertas-hallazgo-critico` | `NotificacionesCalidadServiceTest`, `NotificacionRestControllerTest`, `NotificacionesAlertasCalidadIso25010Test` |

## Permisos de la API

El usuario llega autenticado en la cabecera `X-Usuario-Id`, como en CU-04 (`D-042`). Sin ella se responde 401.

| Operación | Regla | Si no se cumple |
|---|---|---|
| `GET /api/notificaciones?usuarioId=` | Cada usuario consulta solo su buzón | 403 |
| `PUT /api/notificaciones/{id}/leida` | Solo el destinatario | 404, igual que si no existiera |
| `POST /api/notificaciones/alertas-hallazgo-critico` | Permiso `EMITIR_ALERTA_CRITICA` del Módulo 5 | 403; 503 si no se puede comprobar |

La llamada interna de CU-09 a `emitirAlertaHallazgoCritico` usa el contrato común y no cambia.

## Verificación

CI de `develop` (*Build con Maven*, JDK 17, 11/12/2026): 139 pruebas del módulo sin fallos y check de JaCoCo cumplido. La última medición local publicada (05/12, JDK 21, 138 pruebas) dio un 97,7 % de instrucciones y un 89,3 % de ramas.

## Pendiente

| Elemento | Casos de uso | Situación |
|---|---|---|
| Diagramas en Visual Paradigm 18.1 (#100) | CU-02, CU-04, CU-24 | ✅ Importados en `SESCAM.vpp` el 09/12 y PNG exportados de VP en [`diagramas/modulo-notificaciones-calidad/`](diagramas/modulo-notificaciones-calidad/) (PR #122, `D-055`) |
| Especificación en Visual Paradigm | CU-02, CU-04, CU-24 | ✅ En la wiki ([Especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso)) y en la descripción de cada caso de uso de `SESCAM.vpp` (#104, `D-056`) |
| Recordatorio de cita desde CU-13 | CU-02 | El Módulo 1 no llama a `enviarRecordatorioCita` al asignar una cita (`D-057`) |
| RBAC en consulta, marcado y alerta | CU-02.2, CU-24 | ✅ En la API REST del módulo (ver *Permisos de la API*). El portal web usa el contrato común, que no identifica al solicitante, y queda fuera |
