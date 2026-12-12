# Diagramas UML y Arquitectura SESCAM (`docs/diagramas/`)

> **Proyecto:** Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica del SESCAM (Grupo `3B2.02`)  
> **Alineado con:** `release/v1.0.0` (`1.0.0`, base `develop` `7ff00af`), [`CONTEXT.md`](../../CONTEXT.md), [`DECISIONS.md`](../../DECISIONS.md) (`D-001`–`D-061`) y [`PLAN.md`](../../PLAN.md)  
> **Herramientas oficiales:** Visual Paradigm `18.1` (repositorio Teamwork compartido `SESCAM.vpp`) + fuentes PlantUML (`.puml`) separadas de los módulos Java/Maven (`#70`)  
> **Cobertura acumulada (Fase 1 + Fase 2):** Diagrama Maestro de los 24 Casos de Uso + 11 Diagramas de Diseño de arquitectura sobre los `174` tipos Java reales en `develop` + **`7` Máquinas de Estados del dominio** + **`16` diagramas detallados del Módulo 3** (`CU-22`, `CU-10`, `CU-09`, `CU-03`) + `12` diagramas del Módulo 7 (`CU-11`, `CU-16`, `CU-21`) + `12` diagramas del Módulo 4 (`CU-02`, `CU-24`, `CU-04`) + `16` diagramas del Módulo 5 (`CU-18`, `CU-12`, `CU-19`, `CU-20`) + `4` diagramas del Módulo 6 (`CU-17`) + `24` diagramas del Módulo 1 (`CU-01`, `CU-08`, `CU-13`, `CU-14`, `CU-15`, `CU-23`) + `12` diagramas del Módulo 2 (`CU-05`, `CU-06`, `CU-07`). Los `115` diagramas están en [`SESCAM.vpp`](SESCAM.vpp) y todos los `.png` son exportaciones de Visual Paradigm. Cada uno de los 24 casos de uso lleva en VP su especificación (actores, precondiciones, flujo principal, flujos alternativos y postcondiciones), la misma que la página [Especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso) de la wiki. Actualizado el 11/12/2026.

---

## Estructura unificada del modelado (`docs/diagramas/`)

| Carpeta | Alcance | Contenido / Estado |
| :--- | :--- | :--- |
| [`SESCAM.vpp`](SESCAM.vpp) | **Proyecto de Visual Paradigm `18.1`** (`#104`) | Copia del proyecto Teamwork tras el último `Team > Commit` (rev. 23, 11/12/2026). Tiene `115` diagramas: `59` de clases (`24` de análisis BCE, `24` de diseño MVC y `11` de diseño), `25` de casos de uso (el maestro y uno por CU), `24` de secuencia y `7` máquinas de estados. Los 24 casos de uso llevan su especificación en la descripción y la pestaña *Project Management* completa. Las copias de seguridad de VP (`*.vpp.bak*`, `*.vpp.orig`, `.vpprefdata`) no se versionan (`.gitignore`) |
| [`00-casos-uso/`](00-casos-uso/) | **Vista Maestra del Sistema** | Diagrama completo de los `24` CDUs (`CU-01`–`CU-24`), `8` actores, herencia `RN-05`, relaciones `<<include>>` / `<<extend>>` y trazabilidad RADIT/PUD |
| [`01-diseno/`](01-diseno/) | **Diseño Arquitectónico Global (11 diagramas)** | Vista Cliente-Servidor global + `modulo-common-interfaces` (contratos y DTOs) + `frontend` + diagramas de diseño de los `7` módulos backend |
| [`02-estados/`](02-estados/) | **Máquinas de Estados del Dominio (`7` diagramas)** | Diagramas `.puml` y `.png` exportados de Visual Paradigm (`EstadoCita`, `EstadoSolicitud`, `EstadoInforme`, `EstadoTurno`, `EstadoEntradaEspera`, `EstadoEnvio`, `EstadoSolicitudCambio`) |
| [`modulo-realizacion-informes-dicom/`](modulo-realizacion-informes-dicom/) | **Módulo 3 — Casos de Uso detallados** (`16` diagramas) | `.puml` y `.png` de `CU-22`, `CU-10`, `CU-09` y `CU-03` (casos de uso, análisis BCE, diseño MVC y secuencia) |
| [`modulo-analitica-estadisticas/`](modulo-analitica-estadisticas/) | **Módulo 7 — Casos de Uso detallados** (`PR #87`, `PR #94`, `PR #119`, `#103`) | `.puml` y `.png` (Visual Paradigm) de `CU-11`, `CU-16` y `CU-21`: casos de uso, análisis BCE, diseño MVC y secuencia ([`README`](modulo-analitica-estadisticas/README.md)) |
| [`modulo-notificaciones-calidad/`](modulo-notificaciones-calidad/) | **Módulo 4 — Casos de Uso detallados** (`PR #88`, `D-042`) | `.puml` y `.png` (Visual Paradigm) de `CU-02`, `CU-24` y `CU-04`: casos de uso, análisis BCE, diseño MVC y secuencia (`#100`, `D-052`; [`README`](modulo-notificaciones-calidad/README.md)) |
| [`modulo-usuarios-seguridad/`](modulo-usuarios-seguridad/) | **Módulo 5 — Casos de Uso detallados** (`PR #115`, `#101`) | `.puml` y `.png` (Visual Paradigm) de `CU-18`, `CU-12`, `CU-19` y `CU-20`: casos de uso, análisis BCE, diseño MVC y secuencia ([`README`](modulo-usuarios-seguridad/README.md)) |
| [`modulo-catalogo-configuracion/`](modulo-catalogo-configuracion/) | **Módulo 6 — Casos de Uso detallados** (`PR #117`, `#102`) | `.puml` y `.png` (Visual Paradigm) de `CU-17`: casos de uso, análisis BCE, diseño MVC y secuencia ([`README`](modulo-catalogo-configuracion/README.md)) |
| [`modulo-citas-agendas/`](modulo-citas-agendas/) | **Módulo 1 — Casos de Uso detallados** (`PR #118`, `#98`) | `.puml` y `.png` (Visual Paradigm) de `CU-14`, `CU-15`, `CU-13`, `CU-01`, `CU-08` y `CU-23`: casos de uso, análisis BCE, diseño MVC y secuencia ([`README`](modulo-citas-agendas/README.md)) |
| [`modulo-prescripcion-seguimiento/`](modulo-prescripcion-seguimiento/) | **Módulo 2 — Casos de Uso detallados** (`PR #121`, `PR #123`, `#99`, `D-054`) | `.puml` y `.png` (Visual Paradigm) de `CU-05`, `CU-06` y `CU-07`: casos de uso, análisis BCE, diseño MVC y secuencia, con RBAC y auditoría ([`README`](modulo-prescripcion-seguimiento/README.md)) |

---

## Inventario de Artefactos Globales (Fase 1 — Visual Paradigm `18.1` + PlantUML)

### 1. Casos de Uso (`00-casos-uso/`)

| Artefacto | PlantUML | Imagen PNG exportada | Alcance |
| :--- | :--- | :--- | :--- |
| **Casos de Usos SESCAM** | [`casos-de-uso-sescam.puml`](00-casos-uso/casos-de-uso-sescam.puml) | [`casos-de-uso-sescam.png`](00-casos-uso/casos-de-uso-sescam.png) | `24` CDUs (`CU-01`–`CU-24`), herencia `Médico -> Paciente` (`RN-05`), `12` `<<include>>`, `2` `<<extend>>` (`CU-23 -> CU-13`, `CU-24 -> CU-09`), estado real en `develop` y enlace `SubDiagrams` a Diseño |

### 2. Diagramas de Diseño (`01-diseno/`)

| # | Diagrama | PlantUML | Imagen PNG exportada | Clases / Contratos cubiertos |
| :---: | :--- | :--- | :--- | :--- |
| **01** | **Diseño Global — Arquitectura Cliente-Servidor y Contratos SESCAM** | [`01-diseno-global-arquitectura.puml`](01-diseno/01-diseno-global-arquitectura.puml) | [`01-diseno-global-arquitectura.png`](01-diseno/01-diseno-global-arquitectura.png) | `SescamClientView`, `SescamBackendGateway`, `9` contratos `common.interfaces`, `10` fachadas/servicios de los 7 módulos y `4` puertos `common.ports` (`25` tipos) |
| **02** | **Módulo Común — Contratos e Interfaces** | [`02-diseno-common-interfaces-puertos.puml`](01-diseno/02-diseno-common-interfaces-puertos.puml) | [`02-diseno-common-interfaces-puertos.png`](01-diseno/02-diseno-common-interfaces-puertos.png) | `19` interfaces de `common.interfaces` + `4` puertos externos `common.ports` (`IHceClient`, `IPacsClient`, `ISsoClient`, `ISisAdmisionClient`) |
| **03** | **Módulo Común — DTOs y Enumeraciones** | [`03-diseno-common-dtos-enums.puml`](01-diseno/03-diseno-common-dtos-enums.puml) | [`03-diseno-common-dtos-enums.png`](01-diseno/03-diseno-common-dtos-enums.png) | `20` DTOs (`16` clases + `4` Java 17 `record`s, incl. `ConfiguracionSistemaExternoDTO` y `EstadoIntegracionDTO`) y `11` enumeraciones |
| **04** | **Frontend Cliente — UI y Gateway** | [`04-diseno-frontend-cliente.puml`](01-diseno/04-diseno-frontend-cliente.puml) | [`04-diseno-frontend-cliente.png`](01-diseno/04-diseno-frontend-cliente.png) | `SescamClientView`, `SescamBackendGateway` y sus `7` interfaces de servicio desacopladas (`RNF-09`/`RNF-11`) |
| **05** | **Módulo 1 — Citas y Agendas** | [`05-diseno-mod01-citas-agendas.puml`](01-diseno/05-diseno-mod01-citas-agendas.puml) | [`05-diseno-mod01-citas-agendas.png`](01-diseno/05-diseno-mod01-citas-agendas.png) | `CU-01`, `CU-08`, `CU-13`, `CU-14`, `CU-15`, `CU-23` |
| **06** | **Módulo 2 — Prescripción y Seguimiento** | [`06-diseno-mod02-prescripcion-seguimiento.puml`](01-diseno/06-diseno-mod02-prescripcion-seguimiento.puml) | [`06-diseno-mod02-prescripcion-seguimiento.png`](01-diseno/06-diseno-mod02-prescripcion-seguimiento.png) | `CU-05`, `CU-06`, `CU-07` |
| **07** | **Módulo 3 — Realización, Informes y Visor DICOM** | [`07-diseno-mod03-informes-dicom.puml`](01-diseno/07-diseno-mod03-informes-dicom.puml) | [`07-diseno-mod03-informes-dicom.png`](01-diseno/07-diseno-mod03-informes-dicom.png) | `CU-03`, `CU-09`, `CU-10`, `CU-22` |
| **08** | **Módulo 4 — Notificaciones y Calidad** | [`08-diseno-mod04-notificaciones-calidad.puml`](01-diseno/08-diseno-mod04-notificaciones-calidad.puml) | [`08-diseno-mod04-notificaciones-calidad.png`](01-diseno/08-diseno-mod04-notificaciones-calidad.png) | `CU-02`, `CU-04` (`PR #88`/`#91`), `CU-24` (incidencias/encuestas, JPA, RBAC y excepciones de disponibilidad) |
| **09** | **Módulo 5 — Usuarios, Seguridad y Auditoría** | [`09-diseno-mod05-usuarios-seguridad.puml`](01-diseno/09-diseno-mod05-usuarios-seguridad.puml) | [`09-diseno-mod05-usuarios-seguridad.png`](01-diseno/09-diseno-mod05-usuarios-seguridad.png) | `CU-12`, `CU-18`, `CU-19`, `CU-20` (`PR #74`: `IntegracionSistemasService`, Controller y 4 adaptadores externos) |
| **10** | **Módulo 6 — Catálogo y Configuración** | [`10-diseno-mod06-catalogo-configuracion.puml`](01-diseno/10-diseno-mod06-catalogo-configuracion.puml) | [`10-diseno-mod06-catalogo-configuracion.png`](01-diseno/10-diseno-mod06-catalogo-configuracion.png) | `CU-17` (`CatalogoConfiguracionServiceImpl` → `ICatalogoConfiguracionService`, MVC completo tras PR `#96`, `D-047`–`D-050`) |
| **11** | **Módulo 7 — Analítica y Estadísticas** | [`11-diseno-mod07-analitica-estadisticas.puml`](01-diseno/11-diseno-mod07-analitica-estadisticas.puml) | [`11-diseno-mod07-analitica-estadisticas.png`](01-diseno/11-diseno-mod07-analitica-estadisticas.png) | `CU-11`, `CU-16`, `CU-21` |

---

## Inventario Fase 2 (Máquinas de Estados y Módulo 3)

### 3. Máquinas de Estados del Dominio (`02-estados/`)

| # | Enum / Entidad | PlantUML | Imagen PNG | Estados cubiertos |
| :---: | :--- | :--- | :--- | :--- |
| **01** | `EstadoCita` | [`01-estado-cita.puml`](02-estados/01-estado-cita.puml) | [`01-estado-cita.png`](02-estados/01-estado-cita.png) | `SOLICITADA`, `PROGRAMADA`, `CONFIRMADA`, `REALIZADA`, `CANCELADA`, `REPROGRAMADA` |
| **02** | `EstadoSolicitud` | [`02-estado-solicitud-prueba.puml`](02-estados/02-estado-solicitud-prueba.puml) | [`02-estado-solicitud-prueba.png`](02-estados/02-estado-solicitud-prueba.png) | `PENDIENTE_CITACION`, `CITADA`, `EN_CURSO`, `COMPLETADA`, `CANCELADA` |
| **03** | `EstadoInforme` | [`03-estado-informe-radiologico.puml`](02-estados/03-estado-informe-radiologico.puml) | [`03-estado-informe-radiologico.png`](02-estados/03-estado-informe-radiologico.png) | `BORRADOR`, `PENDIENTE_FIRMA`, `FIRMADO`, `ENMENDADO` |
| **04** | `EstadoTurno` | [`04-estado-turno-agenda.puml`](02-estados/04-estado-turno-agenda.puml) | [`04-estado-turno-agenda.png`](02-estados/04-estado-turno-agenda.png) | `LIBRE`, `OCUPADO`, `BLOQUEADO` |
| **05** | `EstadoEntradaEspera` | [`05-estado-entrada-espera.puml`](02-estados/05-estado-entrada-espera.puml) | [`05-estado-entrada-espera.png`](02-estados/05-estado-entrada-espera.png) | `EN_ESPERA`, `CITADA`, `RETIRADA` |
| **06** | `EstadoEnvio` | [`06-estado-envio-notificacion.puml`](02-estados/06-estado-envio-notificacion.puml) | [`06-estado-envio-notificacion.png`](02-estados/06-estado-envio-notificacion.png) | `PENDIENTE`, `ENVIADA`, `PARCIAL`, `FALLIDA` |
| **07** | `EstadoSolicitudCambio` | [`07-estado-solicitud-cambio.puml`](02-estados/07-estado-solicitud-cambio.puml) | [`07-estado-solicitud-cambio.png`](02-estados/07-estado-solicitud-cambio.png) | `PENDIENTE`, `ACEPTADA`, `RECHAZADA` |

### 4. Módulo 3 — Realización, Informes Clínicos y Visor DICOM (`modulo-realizacion-informes-dicom/`)

| CDU | Casos de Uso | Análisis (`BCE`) | Diseño (`MVC`) | Secuencia |
| :---: | :--- | :--- | :--- | :--- |
| **`CU-22`** | [`cu22-casos-uso`](modulo-realizacion-informes-dicom/cu22-casos-uso.png) | [`cu22-clases-analisis`](modulo-realizacion-informes-dicom/cu22-clases-analisis.png) | [`cu22-clases-mvc`](modulo-realizacion-informes-dicom/cu22-clases-mvc.png) | [`cu22-secuencia-consentimiento`](modulo-realizacion-informes-dicom/cu22-secuencia-consentimiento.png) |
| **`CU-10`** | [`cu10-casos-uso`](modulo-realizacion-informes-dicom/cu10-casos-uso.png) | [`cu10-clases-analisis`](modulo-realizacion-informes-dicom/cu10-clases-analisis.png) | [`cu10-clases-mvc`](modulo-realizacion-informes-dicom/cu10-clases-mvc.png) | [`cu10-secuencia-realizacion-prueba`](modulo-realizacion-informes-dicom/cu10-secuencia-realizacion-prueba.png) |
| **`CU-09`** | [`cu09-casos-uso`](modulo-realizacion-informes-dicom/cu09-casos-uso.png) | [`cu09-clases-analisis`](modulo-realizacion-informes-dicom/cu09-clases-analisis.png) | [`cu09-clases-mvc`](modulo-realizacion-informes-dicom/cu09-clases-mvc.png) | [`cu09-secuencia-informe-visor-alerta`](modulo-realizacion-informes-dicom/cu09-secuencia-informe-visor-alerta.png) |
| **`CU-03`** | [`cu03-casos-uso`](modulo-realizacion-informes-dicom/cu03-casos-uso.png) | [`cu03-clases-analisis`](modulo-realizacion-informes-dicom/cu03-clases-analisis.png) | [`cu03-clases-mvc`](modulo-realizacion-informes-dicom/cu03-clases-mvc.png) | [`cu03-secuencia-consultar-historial`](modulo-realizacion-informes-dicom/cu03-secuencia-consultar-historial.png) |

---

*Validado frente a `develop` y Visual Paradigm 18.1 (`115` diagramas en `SESCAM.vpp`, 11/12/2026 — Coordinación: Jorge Prado Novillo).*
