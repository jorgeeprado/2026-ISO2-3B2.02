# PLAN.md · Planificación del Proyecto con el Proceso Unificado de Desarrollo (PUD)

> **Asignatura:** Ingeniería del Software II (Curso 2026/27) — UCLM  
> **Equipo 3B2.02:** 7 Ingenieros Consultores · **Coordinador SCMP:** Jorge Prado Novillo (`@jorgeeprado`)  
> **Directriz Metodológica:** 1 Requisito Funcional = 1 Caso de Uso = 1 Iteración  
> **Fecha de Entrega Bloque 1:** 13 de Noviembre de 2026  
> **Fecha de Entrega Bloque 2 (Final):** 15 de Diciembre de 2026  
> **Estado actual de versiones:** `main` en `v0.4.0` (`97ea2ca`, PR #82 + tag `v0.4.0`) · `develop` en `0.5.0-SNAPSHOT` (incluye PR #59 `CU-07`, PR #85 Paso A y cierre Módulo 3 Paso B)

---

## 1. Estimación Económica y Parámetros del PUD

### 1.1. Suposiciones Base del Enunciado
- **Jornada laboral humana:** 1 semana = 40 horas laborables por consultor humano.
- **Coste Iteración 0 (Inicio):** 1.000 € (Costes fijos de arranque, diseño de arquitectura base y entorno).
- **Coste Iteración N (Transición / Cierre):** 2.000 € (Integración global, empaquetado final, pruebas de carga y manual de usuario).
- **Tarifa media consultor junior de ingeniería software:** 25 €/hora de trabajo humano.
- **Equipo de trabajo:** 7 integrantes humanos + agentes IA asistentes (GitHub Copilot / Gemini / Antigravity).

### 1.2. Análisis Comparativo: Esfuerzo con Agente IA vs. Desarrollo Humano Tradicional
- **Especialización y generación de código:** El agente de IA reduce el tiempo de escritura de código repetitivo (esqueletos MVC, DTOs, interfaces, DAOs básicos) en aproximadamente un **60% - 70%**.
- **Sesgo de optimismo y auditoría humana (*Man-in-the-loop*):** Aunque la IA genere código casi instantáneo, el ingeniero humano debe dedicar un 30% a 40% del tiempo a:
  1. Diseñar y fijar los contratos e interfaces en `modulo-common-interfaces`.
  2. Revisar e inspeccionar el código generado (verificar que no haya alucinaciones ni dependencias ilegales).
  3. Diseñar los casos de prueba unitarios con Mockito.
  4. Realizar revisiones por pares mediante Pull Requests en GitHub.
- **Coste de Licencias IA:** 0 € adicionales (acceso mediante el convenio de campus UCLM para GitHub Copilot y licencias académicas de Google AI / Gemini).

### 1.3. Presupuesto Económico Global del Proyecto

| Fase PUD | Iteraciones | Horas Estimadas (con IA) | Horas Estimadas (sin IA) | Coste Económico (Recursos Humanos) |
| :--- | :--- | :---: | :---: | :---: |
| **Fase 1: Inicio** | Iteración 0 | 40 h | 80 h | 1.000,00 € (Fijo según enunciado) |
| **Fase 2: Elaboración** | Iteraciones 1 a 6 (Oleada 1) | 120 h | 280 h | 3.000,00 € |
| **Fase 3: Construcción** | Iteraciones 7 a 20 (Oleadas 2 y 3) | 280 h | 700 h | 7.000,00 € |
| **Fase 3: Construcción** | Iteraciones 21 a 24 (Oleada 4) | 80 h | 200 h | 2.000,00 € |
| **Fase 4: Transición** | Iteración N (Integración final) | 80 h | 160 h | 2.000,00 € (Fijo según enunciado) |
| **TOTALES** | **26 Iteraciones** | **600 h** | **1.420 h** | **15.000,00 €** |

---

## 2. Calendario de Liberaciones (Releases SemVer)

- **Release v0.1.0 (planificada 28/10/2026, reestructurada el 22/11/2026 · no publicada, desviación `D-045`) · Hito 0 (Inicio):**  
  Esqueleto multimódulo Maven, contratos compartidos, guardarraíles (`CONTEXT.md`, `DECISIONS.md`, `PLAN.md`) y posterior reestructuración física Cliente-Servidor (`modulo-common-interfaces`, `backend/`, `frontend/` — PR #19, PR #58 / `D-032`).
- **Release v0.2.0 (planificada 04/11/2026 — consolidación parcial 08–22/11/2026 · no publicada, desviación `D-045`) · Hito 1 (Cimientos Maestros - Oleada 1):**  
  Gestión de usuarios/seguridad RBAC (`CU-18`, `CU-12`) y Agendas diarias de salas/facultativos (`CU-14`) integradas en `develop`. **Deuda pendiente:** alinear `CU-17` (`CatalogoServiceImpl` → `ICatalogoConfiguracionService`, capas MVC y JaCoCo).
- **Release v0.3.0 (planificada 13/11/2026 — Bloque 1 · no publicada, desviación `D-045`) · Hito 2 (Core Clínico Prescripción/Citas - Oleada 2):**  
  Prescripciones médicas (`CU-06`, `CU-07`), Listas de espera (`CU-15`), Citación administrativa definitiva (`CU-13`) y consulta/autogestión (`CU-01`, `CU-08`). **Deuda pendiente:** añadir `AutogestionCitasController` y tests/fix `pacienteId` en `CU-01` (Pedro/Pablo). *(Nota: PR #59 de `CU-07` ya quedó integrada en `develop`).*
- **Release v0.4.0 (Liberada en `main` el 30/11/2026 · PR #82 / `97ea2ca`) · Hito 3 (Ejecución, Visor DICOM e Informes - Oleada 3):**  
  Checklist/Consentimiento (`CU-22`), Realización de prueba (`CU-10`), Auditoría inmutable (`CU-19`), Notificaciones (`CU-02`), Visor/Informes DICOM (`CU-09` con alerta `CU-24`) e Historial base (`CU-03`), retrofusionada en `develop` mediante PR #83 (`0.5.0-SNAPSHOT`). Tag `v0.4.0` verificado en `main` (`97ea2ca`).
- **Release v0.5.0 (En curso en `develop` — ciclo `0.5.0-SNAPSHOT`) · Hito 4 (Cierre Funcional de Oleada 4 y Calidad ISO 25010):**  
  Módulo 3 cerrado al 100 % (`IHceClient`, aislamiento `RNF-05`, resiliencia `RNF-07`, `ModuloRealizacionInformesCalidadIso25010Test`, `D-038`) y `CU-07` integrado (`PR #59`). `CU-04` (Marcos) integrado en `develop` (`PR #88`, `D-042`). Pendiente a cargo de compañeros: rebase/integración PR `#74` `CU-20` (Carlos), alineación `CU-17` y cierre `CU-01` (Pedro/Pablo), más `SescamClientViewTest`, homogeneización JaCoCo ≥ 80% y suites `*CalidadIso25010Test.java` por módulo.
- **Release v1.0.0 (Objetivo 15/12/2026) · Hito Final (Transición / Iteración N):**  
  Integración global Cliente-Servidor E2E (`#68`, portal web HTTP), diagramas `.puml` en `docs/diagramas/` importables en Visual Paradigm 18.0, actas definitivas (`docs/actas/` y Wiki), manual de usuario, imputación de horas y liberación final validada a `main`.

---

## 3. Desglose Detallado de las Iteraciones y Estado Real en `develop`

### Fase Inicio (Hito 0)
| Iteración | Caso de Uso / Alcance | Módulo | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **It. 0** | **Arquitectura Multimódulo, Contratos y Cliente-Servidor** | `common`, `backend/`, `frontend/` | **Jorge** (Coord.) | 05/10/2026 | 22/11/2026 | ✅ Implementado (PR #19, PR #58 / D-032) | `v0.1.0` | R, A, D, I |

### Oleada 1: Configuración, Usuarios y Catálogo (Habilitadores de Datos)
*Objetivo: Disponer de tipos de prueba, salas, turnos y usuarios para poder prescribir y citar.*

| Iteración | Caso de Uso | Módulo | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **It. 1** | **CU-17:** Configurar catálogo de pruebas y salas | `modulo-catalogo-configuracion` | Pedro / Pablo | 08/11/2026 | En curso | ⚠️ Parcial / Desalineado (PR #30 usa `CatalogoService`; falta `ICatalogoConfiguracionService`, MVC y JaCoCo) | `v0.2.0` → `v0.5.0` | R, A, D, I, T |
| **It. 2** | **CU-18:** Gestionar roles y permisos de usuarios (RBAC) | `modulo-usuarios-seguridad` | Carlos | 18/11/2026 | 22/11/2026 | ✅ Implementado en `develop` / `main` (PR #54; falta JaCoCo en `pom.xml`) | `v0.2.0` | R, A, D, I, T |
| **It. 3** | **CU-12:** Gestionar alta, modificación y baja de pacientes | `modulo-usuarios-seguridad` | Carlos | 10/11/2026 | 12/11/2026 | ✅ Implementado en `develop` / `main` (PR #45; falta JaCoCo en `pom.xml`) | `v0.2.0` | R, A, D, I, T |
| **It. 4** | **CU-14:** Gestionar agendas diarias de médicos y salas | `modulo-citas-agendas` | Pedro / Pablo | 08/11/2026 | 10/11/2026 | ✅ Implementado en `develop` / `main` (PR #39; JaCoCo OK) | `v0.2.0` | R, A, D, I, T |

### Oleada 2: Flujo Core de Prescripción y Citación
*Objetivo: Ciclo de vida completo desde la orden médica hasta la asignación de cita.*

| Iteración | Caso de Uso | Módulo | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **It. 5** | **CU-06:** Prescribir prueba diagnóstica puntual | `modulo-prescripcion-seguimiento` | Inés | 17/11/2026 | 18/11/2026 | ✅ Implementado en `develop` / `main` (PR #53; JaCoCo OK) | `v0.3.0` | R, A, D, I, T |
| **It. 6** | **CU-07:** Prescribir seguimiento periódico automatizado | `modulo-prescripcion-seguimiento` | Inés | 25/11/2026 | 30/11/2026 | ✅ Implementado en `develop` (PR #59; JaCoCo OK, falta suite ISO 25010) | `v0.5.0` | R, A, D, I, T |
| **It. 7** | **CU-15:** Gestionar listas de espera, prioridades y huecos | `modulo-citas-agendas` | Pedro / Pablo | 10/11/2026 | 10/11/2026 | ✅ Implementado en `develop` / `main` (PR #41; JaCoCo OK) | `v0.3.0` | R, A, D, I, T |
| **It. 8** | **CU-13:** Asignar, reprogramar y cancelar citas definitivamente | `modulo-citas-agendas` | Pedro / Pablo | 10/11/2026 | 10/11/2026 | ✅ Implementado en `develop` / `main` (PR #43; JaCoCo OK) | `v0.3.0` | R, A, D, I, T |
| **It. 9** | **CU-01:** Consultar y autogestionar citas por paciente | `modulo-citas-agendas` | Pedro / Pablo | 10/11/2026 | En curso | ⚠️ Parcial en `develop` (PR #44; `AutogestionCitasServiceImpl` con 0% tests, sin Controller y bug `pacienteId`) | `v0.3.0` → `v0.5.0` | R, A, D, I, T |
| **It. 10** | **CU-08:** Consultar estado de solicitudes y agendas disponibles | `modulo-citas-agendas` | Pedro / Pablo | 11/11/2026 | 11/11/2026 | ✅ Implementado en `develop` / `main` (PR #46; JaCoCo OK) | `v0.3.0` | R, A, D, I, T |

### Oleada 3: Realización Clínica, DICOM, Seguridad e Informes (Módulo 3 de Jorge)
*Objetivo: Ejecución material de la prueba, consentimiento, visualización de imagen y redacción de informes.*

| Iteración | Caso de Uso | Módulo | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **It. 11** | **CU-22:** Firmar consentimiento informado y checklist seguridad | `modulo-realizacion-informes-dicom` | **Jorge** | 04/11/2026 | 01/12/2026 | ✅ Completado al 100 % en `develop` (PR #23 / Paso B `D-038`: alergia yodo, auditoría y copias defensivas) | `v0.4.0` → `v0.5.0` | R, A, D, I, T |
| **It. 12** | **CU-10:** Registrar realización de prueba e incidencias | `modulo-realizacion-informes-dicom` | **Jorge** | 04/11/2026 | 01/12/2026 | ✅ Completado al 100 % en `develop` (PR #24 / Paso B `D-038`: entidad/DTO completos, `RN-04` e interfaz MVC) | `v0.4.0` → `v0.5.0` | R, A, D, I, T |
| **It. 13** | **CU-19:** Auditar actividades y accesos a datos clínicos | `modulo-usuarios-seguridad` | Carlos | 19/11/2026 | 22/11/2026 | ✅ Implementado en `develop` / `main` (PR #55; falta JaCoCo en `pom.xml`) | `v0.4.0` | R, A, D, I, T |
| **It. 14** | **CU-02:** Emitir y consultar notificaciones y recordatorios | `modulo-notificaciones-calidad` | Marcos | 07/11/2026 | 07/11/2026 | ✅ Implementado en `develop` / `main` (PR #28, PR #29; JaCoCo OK) · Paginación opcional, pruebas ISO 25010 y trazabilidad (`D-043`) | `v0.4.0` | R, A, D, I, T |
| **It. 15** | **CU-09:** Crear y consultar informes clínicos y visor DICOM | `modulo-realizacion-informes-dicom` | **Jorge** | 30/11/2026 | 01/12/2026 | ✅ Completado al 100 % en `develop` (PR #80 / Paso B `D-038`: cola reintentos HCE `RNF-07` e interfaz MVC) | `v0.4.0` → `v0.5.0` | R, A, D, I, T |
| **It. 16** | **CU-03:** Consultar historial de pruebas realizadas | `modulo-realizacion-informes-dicom` | **Jorge** | 30/11/2026 | 01/12/2026 | ✅ Completado al 100 % (Paso B `D-038`: `IHceClient`, aislamiento `RNF-05`, auditoría y 92,96 % JaCoCo + ISO 25010) | `v0.5.0` | R, A, D, I, T |

### Oleada 4: Valor Añadido, Analítica e Interoperabilidad Externa
*Objetivo: Optimización de agendas, alertas de emergencia, cuadros de mando y conectores externos.*

| Iteración | Caso de Uso | Módulo | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **It. 17** | **CU-23:** Reasignación inteligente de huecos liberados (<48h) | `modulo-citas-agendas` | Pedro / Pablo | 12/11/2026 | 12/11/2026 | ✅ Implementado en `develop` / `main` (PR #47; JaCoCo OK) | `v0.4.0` | R, A, D, I, T |
| **It. 18** | **CU-24:** Emitir alerta clínica por hallazgo radiológico crítico | `modulo-notificaciones-calidad` | Marcos | 27/11/2026 | 29/11/2026 | ✅ Implementado e integrado con CU-09 (PR #61, PR #80) · Despacho tolerante a fallos y pruebas ISO 25010 (`D-043`) | `v0.4.0` | R, A, D, I, T |
| **It. 19** | **CU-05:** Consultar información de seguimiento periódico | `modulo-prescripcion-seguimiento` | Inés | 25/11/2026 | 27/11/2026 | ✅ Implementado en `develop` / `main` (PR #60; JaCoCo OK) | `v0.4.0` | R, A, D, I, T |
| **It. 20** | **CU-04:** Comunicar incidencias y encuestas de satisfacción | `modulo-notificaciones-calidad` | Marcos | 01/12/2026 | 01/12/2026 | ✅ Completado e integrado en `develop` (`PR #88`, `D-042`); 96,81 % JaCoCo + ISO 25010 · Una encuesta por cita (`D-043`) | `v1.0.0` | R, A, D, I, T |
| **It. 21** | **CU-20:** Gestionar integración con sistemas externos (SSO/HCE/PACS) | `modulo-usuarios-seguridad` | Carlos | 29/11/2026 | En curso | ⚠️ Parcial en `develop` (SSO/Admisión); rama `feature/CU-20` (`84fd9dc`) sin rebasar/mergear | `v0.5.0` / `v1.0.0` | R, A, D, I, T |
| **It. 22** | **CU-11:** Consultar estadísticas de prescripción médica | `modulo-analitica-estadisticas` | Javier | 09/11/2026 | 09/11/2026 | ✅ Implementado en `develop` / `main` (PR #36; falta JaCoCo en `pom.xml`) | `v0.4.0` | R, A, D, I, T |
| **It. 23** | **CU-16:** Generar informes operativos de ocupación y demoras | `modulo-analitica-estadisticas` | Javier | 09/11/2026 | 09/11/2026 | ✅ Implementado en `develop` / `main` (PR #37; falta JaCoCo en `pom.xml`) | `v0.4.0` | R, A, D, I, T |
| **It. 24** | **CU-21:** Generar estadísticas globales y cuadros de mando | `modulo-analitica-estadisticas` | Javier | 01/12/2026 | 01/12/2026 | ✅ Completado en `feature/CU-21-estadisticas-globales`; cobertura JaCoCo ≥80 % | `v1.0.0` | R, A, D, I, T |

### Cierre del Proyecto
| Iteración | Alcance | Responsable | Fecha Inicio | Fecha Fin | Estado Real (`develop`) | SemVer | Coste Asignado |
| :---: | :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **Iteración N** | Integración Cliente-Servidor E2E (`#68`), homogeneización JaCoCo/ISO 25010, diagramas `.puml`/Visual Paradigm 18.0, actas, manual de usuario y cierre `main` | Todos (Coordina **Jorge**) | 30/11/2026 | 15/12/2026 (prev.) | 🔄 En curso (It. N.1 en PR #84; Paso A PR #85 y Paso B Módulo 3 completados; pendientes Paso C–E con compañeros) | `v1.0.0` | 2.000,00 € |
