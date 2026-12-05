# Trazabilidad del Módulo 4 (`modulo-notificaciones-calidad`)

Responsable: Marcos Díaz-Pavón Romero · Actualizado: 05/12/2026 (`D-052`)

## Del requisito a las pruebas

| Caso de uso | Requisito | Issue | PR | Decisiones | Operaciones | Pruebas |
|---|---|---|---|---|---|---|
| CU-02.1 Emitir notificaciones | RF-02.1 | #26 | #28 | D-009, D-043 | `enviarRecordatorioCita`, `notificarInformeDisponible` | `NotificacionesCalidadServiceTest`, `ModuloNotificacionesTest`, `NotificacionesAlertasCalidadIso25010Test` |
| CU-02.2 Consultar notificaciones | RF-02.2 | #27 | #29 | D-010, D-043 | `GET /api/notificaciones`, `PUT /api/notificaciones/{id}/leida` | `NotificacionesCalidadConsultaTest`, `NotificacionRestControllerTest`, `NotificacionRepositoryJpaTest`, `NotificacionRepositoryJpaIntegrationTest`, `NotificacionRepositoryInMemoryTest` |
| CU-04 Incidencias y encuestas | RF-04 | #64 | #88 | D-042, D-043 | `POST` y `GET /api/notificaciones/incidencias` | `GestionIncidenciasServiceTest`, `IncidenciaRestControllerTest`, `IncidenciasIntegracionTest`, `ModuloNotificacionesCalidadIso25010Test` |
| CU-24 Alerta por hallazgo crítico | RF-24 | #13 | #61 | D-033, D-043 | `POST /api/notificaciones/alertas-hallazgo-critico` | `NotificacionesCalidadServiceTest`, `NotificacionRestControllerTest`, `NotificacionesAlertasCalidadIso25010Test` |

## Verificación

`mvn clean verify` (JDK 21): 138 pruebas del módulo sin fallos; cobertura JaCoCo del 97,7 % en instrucciones y 89,3 % en ramas.

## Pendiente

| Elemento | Casos de uso | Situación |
|---|---|---|
| Diagramas en Visual Paradigm 18.1 (#100) | CU-02, CU-04, CU-24 | Fuentes PlantUML y PNG preliminares en [`diagramas/modulo-notificaciones-calidad/`](diagramas/modulo-notificaciones-calidad/); falta importarlos en `SESCAM.vpp`, exportar los PNG definitivos y revisarlos |
| Especificación en Visual Paradigm | CU-02.1, CU-02.2, CU-04 | Sin evidencia en el repositorio |
| RBAC en consulta, marcado y alerta | CU-02.2, CU-24 | Pendiente de acordar con los módulos consumidores |
