# PLAN.md · Planificación del Proyecto con el Proceso Unificado de Desarrollo (PUD)

> **Asignatura:** Ingeniería del Software II (Curso 2026/27) — UCLM  
> **Equipo 3B2.02:** 7 Ingenieros Consultores · **Coordinador SCMP:** Jorge Prado Novillo (`@jorgeeprado`)  
> **Directriz Metodológica:** 1 Requisito Funcional = 1 Caso de Uso = 1 Iteración  
> **Fecha de Entrega Bloque 1:** 13 de Noviembre de 2026  
> **Fecha de Entrega Bloque 2 (Final):** 15 de Diciembre de 2026  
> **Estado actual de versiones (14/12/2026):** `main` en la release [`v1.0.0`](https://github.com/jorgeeprado/2026-ISO2-3B2.02/releases/tag/v1.0.0) (12/12, PR #133, los `12` `pom.xml` en `1.0.0`) · `develop` con versión propia por módulo y en `-SNAPSHOT` (`D-063`): padre `1.1.0-SNAPSHOT`, `modulo-notificaciones-calidad` `1.1.0-SNAPSHOT` (PR #136) y el resto `1.0.1-SNAPSHOT`. `#71`, `#72` y `#76`–`#79` cerradas; queda la entrega en Moodle el 15/12.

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

### 1.4. Seguimiento de Imputación de Horas Reales (`#71`, consolidado `7 / 7` a 12/12/2026)

| Integrante | Módulo(s) / Rol | Horas reales imputadas (`#71`) | Estado autoevaluación en Wiki |
| :--- | :--- | :---: | :--- |
| **Jorge Prado Novillo** (`@jorgeeprado`) | Coordinador SCMP · Módulo 3 · E2E/CI/VP | **85 h** (`23 h` Mód. 3 + `32 h` Arq./E2E/CI + `19 h` VP/Wiki/SCMP + `11 h` Testing E2) | ✅ Completo (`10 / 10`, historial IA completo; conforme `9 / 10` grupal) |
| **Javier Gómez-Lobo Ramírez** (`@javiglr`) | Módulo 7 y CI | **36 h** (M7: 22 h, diagramas: 5 h, CI/calidad: 3 h, Testing E3: 5 h, revisiones: 1 h) | ✅ Completo (`9 / 10`, `Claude Opus/Sonnet` + Copilot; propone `9,25` grupal) |
| **Carlos de la Dueña Marques** (`@carldm011`) | Módulo 5 | **30,5 h** (`13,5 h` Mód. 5, `6 h` VP `#101`, `11 h` Testing P1/P2/P3) | ✅ Completo (`7 / 10`, `Gemini 3.0 Flash High` + Antigravity; apoya `9` grupal) |
| **Inés Ballesteros Ontalba** (`@Neesii`) | Módulo 2 | **25 h** (Mód. 2: 9 h, RBAC/ISO: 5 h, UML/VP: 6 h, Testing E3: 3 h, reuniones/PRs: 2 h) | ✅ Completo (`8 / 10`, `Claude Code Sonnet 5.5` y `Gemini`; apoya `9` grupal) |
| **Marcos Díaz-Pavón Romero** (`@marcoss66`) | Módulo 4 | **23 h** (`11 h` Mód. 4, `1 h` PR #91, `3 h` diagramas, `6 h` Testing E3, `2 h` reuniones/PR) | ✅ Completo (`9 / 10`, `Claude Code Sonnet 5.5`; conforme `8,75` / acepta `9`) |
| **Pedro de la Fuente Pintado** (`@pedrodlafuente`) | Módulos 1 y 6 | **21 h** (CU: 7 h, código M1/P2: 4 h, diagramas: 3 h, testing: 5 h, reuniones: 2 h) | ✅ Completo (`7 / 10`, `Claude Sonnet 5.5` + Copilot; apoya `8,75` grupal) |
| **Pablo Sánchez Orozco** (`@PabloSanchezOr`) | Módulos 1 y 6 | **20 h** (CU: 6 h, código M1/M6/P2: 5 h, diagramas: 3 h, Testing: 4 h, reuniones/PR: 2 h) | ✅ Completo (`7 / 10`, `Claude Opus 5.5` en `claude.ai`; apoya `9` grupal) |
| **TOTAL EQUIPO (`7 / 7`)** | **Todos los módulos + Testing E2** | **`240,5 h` reales consolidadas** | ✅ **`7 / 7` completos · Nota grupal consensuada: `9 / 10`** |

### 1.5. Control Exportable de Fechas (`Fin Previsto` vs `Fin Real`), Versión de Módulo e Imputaciones

- **Hoja de cálculo oficial:** [`docs/imputaciones-horas-3B2.02.xlsx`](docs/imputaciones-horas-3B2.02.xlsx) (y respaldo [`docs/imputaciones-horas-3B2.02.csv`](docs/imputaciones-horas-3B2.02.csv)), con dos pestañas: desglose completo de **Iteraciones `It. 0`–`It. N.5` (`30` filas)** (`Inicio`, `Fin Previsto`, `Fin Real`, `Versión Módulo` planificada vs real en `pom.xml`, `Est. Sin IA`, `Est. Con IA`, `Horas Reales`) y resumen de los **`7` integrantes** (`#71`).
- **Nota sobre versionado real en `pom.xml` (`D-045`, `D-061`, `D-063`):** hasta `v1.0.0` todos los `pom.xml` heredaban la versión del padre (`0.1.0-SNAPSHOT` hasta `v0.4.0`, `0.5.0-SNAPSHOT` tras `PR #83` y `1.0.0` en la release). Desde `D-063` cada módulo lleva su propia versión en su `pom.xml`, que sube un `0.1.0` con cada caso de uso que integra, y el padre la recoge en una propiedad por módulo (`common.version`, `citas.version`…). La columna *Versión del módulo (pom)* de la sección 3 muestra la versión que corresponde a cada módulo con ese criterio; en la release `v1.0.0` todos quedaron en `1.0.0`.
- **Política de ramas (`D-058`, `D-062`):** **`main`** es la rama por defecto desde que se publicó `v1.0.0` (`12/12/2026`, `D-062`; durante el desarrollo lo fue `develop`, `D-058`), el trabajo sigue integrándose en `develop` por PR y **ninguna rama histórica se borra** al cerrar las iteraciones ni al liberar `v1.0.0`.

---

## 2. Calendario de Liberaciones (Releases SemVer)

- **Release v0.1.0 (planificada 28/10/2026, reestructurada el 22/11/2026 · no publicada, desviación `D-045`) · Hito 0 (Inicio):**  
  Esqueleto multimódulo Maven, contratos compartidos, guardarraíles (`CONTEXT.md`, `DECISIONS.md`, `PLAN.md`) y posterior reestructuración física Cliente-Servidor (`modulo-common-interfaces`, `backend/`, `frontend/` — PR #19, PR #58 / `D-032`).
- **Release v0.2.0 (planificada 04/11/2026 — consolidación parcial 08–22/11/2026 · no publicada, desviación `D-045`) · Hito 1 (Cimientos Maestros - Oleada 1):**  
  Gestión de usuarios/seguridad RBAC (`CU-18`, `CU-12`) y Agendas diarias de salas/facultativos (`CU-14`) integradas en `develop`. La deuda de alineación de `CU-17` quedó cerrada el 03/12/2026 (PR #96, `D-047`–`D-050`).
- **Release v0.3.0 (planificada 13/11/2026 — Bloque 1 · no publicada, desviación `D-045`) · Hito 2 (Core Clínico Prescripción/Citas - Oleada 2):**  
  Prescripciones médicas (`CU-06`, `CU-07`), Listas de espera (`CU-15`), Citación administrativa definitiva (`CU-13`) y consulta/autogestión (`CU-01`, `CU-08`). `CU-01` cerrado el 05/12 con la PR #108 (`AutogestionCitasController`, tests y corrección de `listarCitasPorPaciente`, #106). *(Nota: PR #59 de `CU-07` ya quedó integrada en `develop`).*
- **Release v0.4.0 (Liberada en `main` el 30/11/2026 · PR #82 / `97ea2ca`) · Hito 3 (Ejecución, Visor DICOM e Informes - Oleada 3):**  
  Checklist/Consentimiento (`CU-22`), Realización de prueba (`CU-10`), Auditoría inmutable (`CU-19`), Notificaciones (`CU-02`), Visor/Informes DICOM (`CU-09` con alerta `CU-24`) e Historial base (`CU-03`), retrofusionada en `develop` mediante PR #83 (`0.5.0-SNAPSHOT`). Tag `v0.4.0` verificado en `main` (`97ea2ca`).
- **Ciclo `0.5.0-SNAPSHOT` en `develop` (consolidado en `v1.0.0`, `D-045` / `D-061`) · Hito 4 (Cierre Funcional de Oleada 4 y Calidad ISO 25010):**  
  Integrados en `develop`: Módulo 3 al 100 % (`D-038`), `CU-07` (`PR #59`), `CU-21` (`PR #87`, `D-039..D-041`), `CU-04` y mejoras M4 (`PR #88`, `PR #91`, `D-042`/`D-043`), `CU-20` (`PR #74` con JaCoCo en Módulo 5), CI GitHub Actions + JaCoCo en los 9 módulos de código (`PR #92`), registro de desviaciones (`PR #93`, `D-044..D-046`), diagramas de M7 (`PR #94`), Fase 1 global UML y Acta 8 (`PR #95`), `CU-17` alineado con `ICatalogoConfiguracionService` y MVC completo (`PR #96`, `D-047`–`D-050`), Fase 2 UML (`PR #97`), manual de usuario y diagnóstico (`PR #105`), cierre de `CU-01` (`PR #108`, #106), estudio DICOM no válido → 400 (`PR #107`), alerta de `CU-24` antes del aviso (`PR #111`, #110, `D-053`) y diagramas por CU de los Módulos 4, 5, 6, 1 y 7 (`PR #109`, `D-052`; `PR #115`, `PR #117`, `PR #118`, `PR #119`). Cierre del Módulo 2 (`CU-05`, `CU-06`, `CU-07`: RBAC, auditoría, `PrescripcionSeguimientoCalidadIso25010Test` y diagramas `.puml`, #99, `D-054`; PNG de Visual Paradigm en la `PR #123`), índice del Módulo 7 y PNG de Visual Paradigm de los demás módulos (`PR #120` y `PR #122`, `D-055`), especificación de los 24 CU (`D-056`, #104), cierre de imputaciones `7/7` (`240,5 h`, `PR #132`, `#71`) y suites de calidad/autorización y pruebas parametrizadas en `PR #136` y `PR #138`.
- **Release `v1.0.0` (publicada en `main` el 12/12/2026 con `PR #133`, `#72` cerrada) y mantenimiento `-SNAPSHOT` en `develop` (`14/12/2026`, `D-062`–`D-064`) · Hito Final (Transición / Iteración N):**  
  Integración global Cliente-Servidor E2E (`#68`, `PR #84`, `D-051`, interfaz clínica HIS/RIS con `X-Portal-Rol` y orden cronológico M3 en `D-059`/`D-060`), `115` diagramas en `SESCAM.vpp` con sus `.puml` y `.png` en `docs/diagramas/` (`D-055`), especificación de los `24` CU (`D-056`), actas definitivas (`docs/actas/` y Wiki, hasta `Acta nº 18` del `14/12/2026`), manual de usuario e imputación de horas reales cerrada (`#71` con `PR #132`), liberación `v1.0.0` en `main` (`650` tests, `8/8` JaCoCo) y `main` como rama por defecto (`D-062`, `PR #135`). En `develop`, `PR #136` refuerza RBAC en Módulo 4 (`655` tests), `PR #137` aplica versionado modular `-SNAPSHOT` (`D-063`) + fechas reales de inicio y horas por iteración (`D-064`), y `PR #138` añade `+159` casos parametrizados (`@CsvSource`) hasta **`814` tests totales**.

---

## 3. Desglose Detallado de las Iteraciones y Estado Real en `develop`

> **Columnas (revisión de la profesora del 14/12, `D-063`, `D-064`):** *Inicio previsto* y *Fin Previsto* son los de la planificación original y no se tocan. *Inicio real* es la fecha del primer commit de la primera PR del caso de uso; *Fin Real*, la de su integración en `develop`. Las iteraciones se planificaron en serie, pero los 7 módulos avanzaron **en paralelo**, cada uno con su responsable y sin dependencias entre ellos (`RNF-09`, `D-064`): por eso casi todas tienen el mismo inicio previsto y algunas acaban antes que otras que iban antes (la It. 11 el 04/11 y la It. 1 el 03/12). *Horas reales* salen de [#71](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/71) y suman `240,5 h`; las que llevan «≈» se imputaron en bloque por módulo y se reparten a partes iguales entre sus casos de uso.

### Fase Inicio (Hito 0)
| Iteración | Caso de Uso / Alcance | Módulo | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. 0** | **Arquitectura Multimódulo, Contratos y Cliente-Servidor** | `common`, `backend/`, `frontend/` | **Jorge** (Coord.) | 05/10/2026 | 05/10/2026 | 02/11/2026 | 29/11/2026 | 14 h | ✅ Implementado (PR #19, PR #58 / D-032) | `common` 0.1.0 | R, A, D, I |

### Oleada 1: Configuración, Usuarios y Catálogo (Habilitadores de Datos)
*Objetivo: Disponer de tipos de prueba, salas, turnos y usuarios para poder prescribir y citar.*

| Iteración | Caso de Uso | Módulo | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. 1** | **CU-17:** Configurar catálogo de pruebas y salas | `modulo-catalogo-configuracion` | Pedro / Pablo | 28/10/2026 | 08/11/2026 | 16/11/2026 | 03/12/2026 | ≈4,5 h | ✅ Implementado en `develop` (PR #96: `CatalogoConfiguracionServiceImpl` implementa `ICatalogoConfiguracionService`, persistencia y controlador MVC; `D-047`–`D-050`; JaCoCo OK) · Diagramas UML (PR #117, `#102`; en VP desde el 09/12, PNG en la PR #122) | `catalogo` 0.1.0 | R, A, D, I, T |
| **It. 2** | **CU-12:** Gestionar alta, modificación y baja de pacientes | `modulo-usuarios-seguridad` | Carlos | 28/10/2026 | 09/11/2026 | 16/11/2026 | 10/11/2026 | ≈3,4 h | ✅ Implementado en `develop` / `main` (PR #45; JaCoCo OK desde PR #74) · Diagramas UML (PR #115, `#101`; en VP, PNG en la PR #122) | `usuarios` 0.1.0 | R, A, D, I, T |
| **It. 3** | **CU-18:** Gestionar roles y permisos de usuarios (RBAC) | `modulo-usuarios-seguridad` | Carlos | 28/10/2026 | 18/11/2026 | 18/11/2026 | 18/11/2026 | ≈3,4 h | ✅ Implementado en `develop` / `main` (PR #54; JaCoCo OK desde PR #74) · Diagramas UML (PR #115, `#101`; en VP, PNG en la PR #122) | `usuarios` 0.2.0 | R, A, D, I, T |
| **It. 4** | **CU-14:** Gestionar agendas diarias de médicos y salas | `modulo-citas-agendas` | Pedro / Pablo | 28/10/2026 | 10/11/2026 | 18/11/2026 | 29/11/2026 | ≈2,25 h | ✅ Implementado en `develop` / `main` (PR #39; JaCoCo OK) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.5.0 | R, A, D, I, T |

### Oleada 2: Flujo Core de Prescripción y Citación
*Objetivo: Ciclo de vida completo desde la orden médica hasta la asignación de cita.*

| Iteración | Caso de Uso | Módulo | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. 5** | **CU-06:** Prescribir prueba diagnóstica puntual | `modulo-prescripcion-seguimiento` | Inés | 28/10/2026 | 17/11/2026 | 25/11/2026 | 25/11/2026 *(D-054 `09/12`)* | ≈3 h | ✅ Completado (PR #53; cierre #99: RBAC `PRESCRIBIR_PRUEBA`, auditoría RN-07, suite ISO 25010 y diagramas `.puml`, `D-054`; PNG de VP en la PR #123; 97,87 % JaCoCo) | `prescripcion` 0.1.0 | R, A, D, I, T |
| **It. 6** | **CU-07:** Prescribir seguimiento periódico automatizado | `modulo-prescripcion-seguimiento` | Inés | 04/11/2026 | 25/11/2026 | 25/11/2026 | 30/11/2026 *(D-054 `09/12`)* | ≈3 h | ✅ Completado (PR #59; cierre #99: RBAC `PRESCRIBIR_SEGUIMIENTO`, auditoría RN-07, suite ISO 25010 y diagramas `.puml`, `D-054`; PNG de VP en la PR #123; 97,87 % JaCoCo) | `prescripcion` 0.3.0 | R, A, D, I, T |
| **It. 7** | **CU-15:** Gestionar listas de espera, prioridades y huecos | `modulo-citas-agendas` | Pedro / Pablo | 10/11/2026 | 10/11/2026 | 25/11/2026 | 29/11/2026 | ≈2,25 h | ✅ Implementado en `develop` / `main` (PR #41; JaCoCo OK) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.6.0 | R, A, D, I, T |
| **It. 8** | **CU-13:** Asignar, reprogramar y cancelar citas definitivamente | `modulo-citas-agendas` | Pedro / Pablo | 10/11/2026 | 10/11/2026 | 25/11/2026 | 23/11/2026 | ≈2,25 h | ✅ Implementado en `develop` / `main` (PR #43; JaCoCo OK) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.1.0 | R, A, D, I, T |
| **It. 9** | **CU-08:** Consultar estado de solicitudes y agendas disponibles | `modulo-citas-agendas` | Pedro / Pablo | 12/11/2026 | 11/11/2026 | 25/11/2026 | 23/11/2026 | ≈2,25 h | ✅ Implementado en `develop` / `main` (PR #46; JaCoCo OK) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.2.0 | R, A, D, I, T |
| **It. 10** | **CU-01:** Consultar y autogestionar citas por paciente | `modulo-citas-agendas` | Pedro / Pablo | 12/11/2026 | 10/11/2026 | 25/11/2026 | 23/11/2026 *(fix `05/12`)* | ≈2,25 h | ✅ Completado en `develop` (PR #44 y PR #108: `AutogestionCitasController`, 6 tests y corrección de `listarCitasPorPaciente`, #106) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.3.0 | R, A, D, I, T |

### Oleada 3: Realización Clínica, DICOM, Seguridad e Informes (Módulo 3 de Jorge)
*Objetivo: Ejecución material de la prueba, consentimiento, visualización de imagen y redacción de informes.*

| Iteración | Caso de Uso | Módulo | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. 11** | **CU-22:** Firmar consentimiento informado y checklist seguridad | `modulo-realizacion-informes-dicom` | **Jorge** | 28/10/2026 | 28/10/2026 | 02/12/2026 | 04/11/2026 *(D-038 `01/12`)* | 4 h | ✅ Completado al 100 % en `develop` (PR #23 / Paso B `D-038`: alergia yodo, auditoría y copias defensivas; orden cronológico `D-059` PR #129) | `informes` 0.1.0 | R, A, D, I, T |
| **It. 12** | **CU-10:** Registrar realización de prueba e incidencias | `modulo-realizacion-informes-dicom` | **Jorge** | 04/11/2026 | 04/11/2026 | 02/12/2026 | 29/11/2026 *(D-038 `01/12`)* | 6 h | ✅ Completado al 100 % en `develop` (PR #24 / Paso B `D-038`: entidad/DTO completos, `RN-04` e interfaz MVC) | `informes` 0.2.0 | R, A, D, I, T |
| **It. 13** | **CU-09:** Crear y consultar informes clínicos y visor DICOM | `modulo-realizacion-informes-dicom` | **Jorge** | 29/11/2026 | 30/11/2026 | 02/12/2026 | 30/11/2026 *(fix `05/12`)* | 9 h | ✅ Completado al 100 % en `develop` (PR #80 / Paso B `D-038`: cola reintentos HCE `RNF-07` e interfaz MVC) · Alerta CU-24 antes que la HCE y el aviso al paciente, con fallos auditados y propagados (#110, `D-053`) | `informes` 0.3.0 | R, A, D, I, T |
| **It. 14** | **CU-03:** Consultar historial de pruebas realizadas | `modulo-realizacion-informes-dicom` | **Jorge** | 29/11/2026 | 30/11/2026 | 02/12/2026 | 30/11/2026 *(D-038 `01/12`)* | 4 h | ✅ Completado al 100 % (Paso B `D-038`: `IHceClient`, aislamiento `RNF-05`, auditoría y 93,32 % JaCoCo + ISO 25010) | `informes` 0.4.0 | R, A, D, I, T |
| **It. 15** | **CU-02:** Emitir y consultar notificaciones y recordatorios | `modulo-notificaciones-calidad` | Marcos | 04/11/2026 | 07/11/2026 | 02/12/2026 | 07/11/2026 | 7 h | ✅ Implementado en `develop` / `main` (PR #28, PR #29; JaCoCo OK) · Paginación opcional, pruebas ISO 25010 y trazabilidad (`D-043`) · Diagramas UML (PR #109, `#100`, `D-052`; en VP desde el 09/12, PNG en la PR #122) | `notificaciones` 0.1.0 | R, A, D, I, T |
| **It. 16** | **CU-19:** Auditar actividades y accesos a datos clínicos | `modulo-usuarios-seguridad` | Carlos | 19/11/2026 | 18/11/2026 | 02/12/2026 | 19/11/2026 | ≈3,4 h | ✅ Implementado en `develop` / `main` (PR #55; JaCoCo OK desde PR #74) · Diagramas UML (PR #115, `#101`; en VP, PNG en la PR #122) | `usuarios` 0.3.0 | R, A, D, I, T |

### Oleada 4: Valor Añadido, Analítica e Interoperabilidad Externa
*Objetivo: Optimización de agendas, alertas de emergencia, cuadros de mando y conectores externos.*

| Iteración | Caso de Uso | Módulo | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | RADIT Principal |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. 17** | **CU-23:** Reasignación inteligente de huecos liberados (<48h) | `modulo-citas-agendas` | Pedro / Pablo | 12/11/2026 | 12/11/2026 | 04/12/2026 | 23/11/2026 | ≈2,25 h | ✅ Implementado en `develop` / `main` (PR #47; JaCoCo OK) · Diagramas UML (PR #118, `#98`; en VP desde el 09/12, PNG en la PR #122) | `citas` 0.4.0 | R, A, D, I, T |
| **It. 18** | **CU-05:** Consultar información de seguimiento periódico | `modulo-prescripcion-seguimiento` | Inés | 04/11/2026 | 25/11/2026 | 04/12/2026 | 29/11/2026 *(D-054 `09/12`)* | ≈8 h | ✅ Completado (PR #60; cierre #99: consulta con RBAC y RN-05, auditoría de lecturas, suite ISO 25010 y diagramas `.puml`, `D-054`; PNG de VP en la PR #123; 97,87 % JaCoCo) | `prescripcion` 0.2.0 | R, A, D, I, T |
| **It. 19** | **CU-04:** Comunicar incidencias y encuestas de satisfacción | `modulo-notificaciones-calidad` | Marcos | 29/11/2026 | 01/12/2026 | 04/12/2026 | 03/12/2026 | 2 h | ✅ Completado e integrado en `develop` (`PR #88`, `D-042`); 96,81 % JaCoCo + ISO 25010 · Una encuesta por cita (`D-043`) · Diagramas UML (PR #109, `#100`, `D-052`; en VP desde el 09/12, PNG en la PR #122) | `notificaciones` 0.3.0 | R, A, D, I, T |
| **It. 20** | **CU-24:** Emitir alerta clínica por hallazgo radiológico crítico | `modulo-notificaciones-calidad` | Marcos | 28/10/2026 | 27/11/2026 | 04/12/2026 | 29/11/2026 | 3 h | ✅ Implementado e integrado con CU-09 (PR #61, PR #80) · Despacho tolerante a fallos y pruebas ISO 25010 (`D-043`) · Diagramas UML (PR #109, `#100`, `D-052`; en VP desde el 09/12, PNG en la PR #122) | `notificaciones` 0.2.0 | R, A, D, I, T |
| **It. 21** | **CU-20:** Gestionar integración con sistemas externos (SSO/HCE/PACS) | `modulo-usuarios-seguridad` | Carlos | 29/11/2026 | 29/11/2026 | 04/12/2026 | 03/12/2026 | ≈3,3 h | ✅ Implementado en `develop` (PR #74: `IntegracionSistemasService`, Controller, 4 adaptadores y JaCoCo OK) · Diagramas UML (PR #115, `#101`; en VP, PNG en la PR #122) | `usuarios` 0.4.0 | R, A, D, I, T |
| **It. 22** | **CU-11:** Consultar estadísticas de prescripción médica | `modulo-analitica-estadisticas` | Javier | 28/10/2026 | 08/11/2026 | 04/12/2026 | 23/11/2026 | 7 h | ✅ Implementado en `develop` / `main` (PR #36; JaCoCo OK PR #87; diagramas `.puml` PR #94 y PNG de VP PR #119, `#103`) | `analitica` 0.1.0 | R, A, D, I, T |
| **It. 23** | **CU-16:** Generar informes operativos de ocupación y demoras | `modulo-analitica-estadisticas` | Javier | 28/10/2026 | 09/11/2026 | 04/12/2026 | 29/11/2026 | 8 h | ✅ Implementado en `develop` / `main` (PR #37; JaCoCo OK PR #87; diagramas `.puml` PR #94 y PNG de VP PR #119, `#103`) | `analitica` 0.2.0 | R, A, D, I, T |
| **It. 24** | **CU-21:** Generar estadísticas globales y cuadros de mando | `modulo-analitica-estadisticas` | Javier | 29/11/2026 | 01/12/2026 | 04/12/2026 | 03/12/2026 | 7 h | ✅ Completado en `develop` (PR #87 `D-039..D-041`; 97,13 % JaCoCo + ISO 25010; diagramas PR #94 y PNG de VP PR #119, `#103`) | `analitica` 0.3.0 | R, A, D, I, T |

### Cierre del Proyecto (Iteración N · Transición)
| Subiteración | Alcance | Responsable | Inicio previsto | Inicio real | Fin Previsto | Fin Real | Horas reales | Estado Real (`develop`) | Versión del módulo (pom) | Coste Asignado |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :---: |
| **It. N.1** | Integración Cliente-Servidor E2E y Portal Web (`#68`) | **Jorge** | 29/11/2026 | 30/11/2026 | 08/12/2026 | 05/12/2026 | 10 h | ✅ Completado (`PR #84`, `D-051`) + estación HIS/RIS y guardarraíl `X-Portal-Rol` (`PR #130`, `D-060`) | `frontend` y `integracion-e2e` 0.1.0 | Incluido en 2.000,00 € |
| **It. N.2** | Testing T4/T5, JaCoCo ≥ 80 % (`650` tests) y CI GitHub Actions (`#69`) | **Jorge** (+ Javier CI `PR #92`) | 29/11/2026 | 03/12/2026 | 08/12/2026 | 05/12/2026 | 11 h | ✅ `BUILD SUCCESS` en `develop` (`7ff00af`) / `release/v1.0.0` y `8 / 8` checks JaCoCo (`PR #92`, `D-044`–`D-046`) | sin cambio de versión | Incluido en 2.000,00 € |
| **It. N.3** | Modelado UML en Visual Paradigm (`115` diagramas, `SESCAM.vpp`, `24` CU, `#70`, `#98`–`#104`) | **Jorge** + Todo el equipo | 29/11/2026 | 03/12/2026 | 11/12/2026 | 11/12/2026 | 36 h | ✅ Consolidado (`PR #120`, `#122`, `#123` y `#126`, `D-055`, `D-056`) | sin cambio de versión | Incluido en 2.000,00 € |
| **It. N.4** | Manual HIS/RIS (`12/12`), Autoevaluación Wiki, Excel `#71` y Entrega 2 (`#76`–`#79`) | Todos (Coord. **Jorge**) | 29/11/2026 | 04/12/2026 | 12/12/2026 | `12/12/2026` *(cierre `#71`)* | 67 h | ✅ **`#71` CERRADA** (`PR #132`, aprobada por `@marcoss66`, `7ff00af`): `7/7` completos (`240,5 h`, nota grupal `9/10`), Excel `.xlsx`/`.csv`, capturas HIS/RIS `12/12` y memoria Testing (`52` págs.); resta subida Moodle y correo final `15/12` | sin cambio de versión | Incluido en 2.000,00 € |
| **It. N.5** | Liberación SemVer `1.0.0`, rama `release/v1.0.0` → `main` y entrega final (`#72`) | **Jorge** (Coord.) | 29/11/2026 | 12/12/2026 | 13/12/2026 *(ent. `15/12`)* | `12/12/2026` *(release publicada)* | incl. en N.4 | ✅ Release [`v1.0.0`](https://github.com/jorgeeprado/2026-ISO2-3B2.02/releases/tag/v1.0.0) en `main` (PR #133, `32bbb38`, `D-061`), `main` como rama por defecto (PR #135, `D-062`) y retrofusión a `develop` (PR #134); `#72` cerrada | todos a `1.0.0` (release `v1.0.0`) | 2.000,00 € total Transición |
