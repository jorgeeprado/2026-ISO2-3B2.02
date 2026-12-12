# Diagnóstico Integral y Plan de Acción — Proyecto SESCAM (ISO2 - UCLM)

> **Última actualización:** 12 de diciembre de 2026 (cierre vespertino, sección 0 vigente) · **Auditoría inicial:** 29 de noviembre de 2026 (secciones 1–8, registro histórico)  
> **Release `v1.0.0` prevista:** 13 de diciembre de 2026 · **Entrega final:** 15 de diciembre de 2026 (quedan **3 días**)  
> **Repositorio remoto auditado:** `https://github.com/jorgeeprado/2026-ISO2-3B2.02`  
> **`origin/main` (rama por defecto desde el 12/12, `D-062`):** `32bbb38`, release [`v1.0.0`](https://github.com/jorgeeprado/2026-ISO2-3B2.02/releases/tag/v1.0.0) (PR #133, `12` `pom.xml` en `1.0.0`, `D-061`) · **Rama de integración (`origin/develop`):** `7ff00af` (merges de `PR #128`–`#132`, cierre `#71`), que recibe `v1.0.0` con la retrofusión de la PR #134  
> **Coordinación SCMP:** Jorge Prado Novillo (`@jorgeeprado`)

---

## 0. Actualización de estado — 12/12/2026 (vigente)

Las secciones 1–8 son la **foto de la auditoría del 29/11/2026** y se conservan sin cambios como registro de trazabilidad: describen el punto de partida, no el estado actual. Esta sección recoge qué se ha resuelto desde entonces y qué falta para la release `v1.0.0` y la entrega final.

### 0.1. Hallazgos del 29/11 y estado actual

| # | Hallazgo del 29/11 | Estado a 12/12 | Evidencia |
| :---: | :--- | :---: | :--- |
| 1 | `main` congelada sin código ni releases; `develop` local desincronizado | ✅ | `main` en `v0.4.0` (`PR #82`, tag y GitHub Release `v0.4.0`; hotfix README `#113`). `develop` en `7ff00af` (`PR #132` fusionada). El ciclo `0.5.0-SNAPSHOT` se consolida directamente en `v1.0.0` (`D-045`, `D-061`) mediante `release/v1.0.0` (`#72`). |
| 2 | Rama remota con nombre largo que rompe `git fetch` en Windows (`MAX_PATH`) | 🟡 Regulado (`D-058`) | Se conserva en remoto (`origin/8-cu-14-administrar-agendas-...`) siguiendo la directriz docente de no borrar ramas históricas (`D-058`). A cambio se exige usar nombres cortos en nuevas ramas y documentar `git fetch --prune` solo para ramas no históricas si fuese necesario. |
| 3 | Identificador `3B1.01` en lugar de `3B2.02` | ✅ | Corregido en código y documentación; solo queda una mención en `docs/actas/Acta-06-2026-11-29.md` (acta histórica). |
| 4 | Todos los `pom.xml` en `0.1.0-SNAPSHOT` | ✅ | Paso completado: los **`12` `pom.xml`** pasan de `0.5.0-SNAPSHOT` a **`1.0.0`** en la rama `release/v1.0.0` (`#72`, `D-061`). |
| 5 | JaCoCo solo en 3 de 7 módulos | ✅ | `jacoco:check` ≥ 80 % en los 7 módulos backend y en `frontend` (PR #92). `modulo-common-interfaces` tiene JaCoCo sin `check` (solo contratos y DTOs) e `integracion-e2e` no tiene JaCoCo. |
| 6 | Sin CI en GitHub Actions | ✅ | `.github/workflows/maven.yml` (*Build con Maven*, `mvn -B verify`), en verde en `develop` y en `main`. El Ruleset exige el check `build`, 1 aprobación distinta del autor y descarta aprobaciones antiguas al hacer push (`D-044`–`D-046`). |
| 7 | PR #59 (`CU-07`) en conflicto | ✅ | Fusionada en `develop`. |
| 8 | `CU-17` desalineado (`CatalogoServiceImpl` sobre `CatalogoService`) | ✅ | PR #96 (`D-047`–`D-050`): `CatalogoConfiguracionServiceImpl` implementa `ICatalogoConfiguracionService` con MVC completo. |
| 9 | `CU-03`, `CU-09` y `CU-04` sin implementar | ✅ | Implementados (Módulo 3 al 100 %, `D-038`; `CU-04` en PR #88 y #91, `D-042`/`D-043`). |
| 10 | `CU-20` parcial (`IHceClient` sin uso) | ✅ | PR #74: `IntegracionSistemasService` y `HceClientAdapter` consumen `IHceClient`. |
| 11 | Integración E2E sin cablear | ✅ | PR #84 (`D-051`, 04/12): módulo `integracion-e2e`, `SescamWebPortalServer`, `SescamDemoApplication` y `SescamEndToEndIntegrationTest`. |
| 12 | 0 labels, 0 milestones e issues sin plantilla | ✅ | 32 labels, 5 milestones (`v0.1.0` a `v0.4.0` cerrados y `v1.0.0` abierto con `21 / 26` issues cerradas) y tablero Projects v2 público *SESCAM · Tablero Kanban PUD (3B2.02)*. Tras fusionar la `PR #132` (`#71` cerrada), quedan abiertas `5` issues finales (`#72` y `#76`–`#79`). |
| 13 | 0 artefactos `.vpp`, PlantUML, horas o manual | ✅ | `SESCAM.vpp` (`115` diagramas y especificación de los 24 CU en `PR #126`, `D-055`/`D-056`), manual de usuario HIS/RIS con capturas renovadas (`12/12`, `PR #132`), hojas `docs/imputaciones-horas-3B2.02.xlsx`/`.csv` consolidadas con los **`7 / 7`** (`240,5 h`, nota grupal `9 / 10`, **`#71` cerrada**) y las `6 / 6` capturas en `docs/imagenes/`. |
| 14 | Wiki con 5 páginas vacías y actas incompletas | ✅ | `25` páginas wiki completas (incluyendo apartado unificado de Excel, `SESCAM.vpp` y PDFs Entrega 2), actas nº 1–17 y `Autoevaluación-y-experiencia.md` completa al `100 %` (**`7 / 7` integrantes** con horas, nota individual, IA y consenso grupal `9 / 10`). |

### 0.2. Cifras actuales

- **Casos de uso:** `24` de `24` completados, con especificación textual en la wiki y en `SESCAM.vpp` (`D-056`).
- **Build:** `12` artefactos Maven (en **`1.0.0`** en `release/v1.0.0`, con `integracion-e2e`). CI en verde sobre `develop` (`7ff00af`, `PR #128`–`#132`): **650 tests, 0 fallos**, con umbrales JaCoCo cumplidos en los 8 módulos con lógica.

| Módulo | Tests | Módulo | Tests |
| :--- | ---: | :--- | ---: |
| `modulo-common-interfaces` | 3 | `modulo-usuarios-seguridad` (M5) | 126 |
| `modulo-citas-agendas` (M1) | 156 | `modulo-catalogo-configuracion` (M6) | 39 |
| `modulo-prescripcion-seguimiento` (M2) | 62 | `modulo-analitica-estadisticas` (M7) | 30 |
| `modulo-realizacion-informes-dicom` (M3) | 75 | `frontend` | 16 |
| `modulo-notificaciones-calidad` (M4) | 139 | `integracion-e2e` | 4 |

- **Modelado:** `115` diagramas en `SESCAM.vpp`: el maestro de casos de uso, 4 por cada caso de uso (96), 11 de diseño y 7 máquinas de estados. Las 6 issues de diagramas por módulo (#98–#103) están cerradas.
- **GitHub:** 86 PR registradas tras abrir `release/v1.0.0` → `main` (`PR #132` aprobada por `@marcoss66` y fusionada en `develop`, cerrando `#71`: 82 fusionadas, 3 cerradas sin fusionar y 1 PR de release en revisión); y 46 issues (41 cerradas y 5 abiertas: `#72` en *In Review* con `release/v1.0.0`, y `#76`–`#79` de Entrega 2 / `15/12`).
- **Suites de calidad ISO/IEC 25010 (`*CalidadIso25010Test`):** en M2, M3, M4 (dos suites) y M7.

### 0.3. Deuda abierta detectada

- **Recordatorio de cita (`D-057`):** `CU-13` no llama a `enviarRecordatorioCita` de `CU-02` aunque el modelo dice que lo incluye. Lo deciden los responsables del Módulo 1 con el coordinador.
- **RBAC hasta el cliente:** el portal usa las operaciones del contrato común del Módulo 2, que no reciben el usuario (`D-054`), y en el Módulo 4 la consulta, el marcado como leída y la alerta no comprueban permisos ([`docs/trazabilidad-modulo4.md`](docs/trazabilidad-modulo4.md)).
- **Calidad:** faltan las suites ISO 25010 de M1, M5 y M6 y el test de `SescamClientView`; `integracion-e2e` no tiene JaCoCo.
- **Conservación de ramas históricas (`D-058`):** Por alineación expresa con la directriz de la asignatura (*«las ramas no se borran»*), **no** se eliminan las 50 ramas fusionadas ni las ramas obsoletas al cerrar `v1.0.0` (`D-058`). Asimismo, desde el `12/12/2026` **`develop` queda configurada como rama por defecto** del repositorio con protección simétrica en `main` y `develop`.
- ✅ Resuelto desde el 05/12: `CU-01` (PR #108, #106), estudio DICOM no válido → 400 (PR #107), alerta de `CU-24` antes del aviso al paciente (PR #111, #110, `D-053`), diagramas por CU de los 7 módulos (#98–#103, `D-055`) y especificación de los 24 CU (#104, `D-056`).

### 0.4. Pendiente para la release `v1.0.0` (13/12) y la entrega final (15/12)

| Prioridad | Tarea | Issue | Responsable | Fecha objetivo |
| :---: | :--- | :---: | :--- | :---: |
| 🔴 | **Entrega 2 — Testing.** Los tres pasos de los tres problemas están terminados, todas las casillas de `#76` y `#78` están marcadas y los tests ya están en `develop` (PR #3 del P1, PR #5 del P2 y PR #5 del P3, 11/12); cada paso tiene su acta (nº 9 a nº 17). Los tres repos ya tienen en `main` el código, los tests, el enunciado y el PDF, sin `target/` (PR #4 del P1, PR #8 del P2 y PR #6 del P3, 11/12), y la issue #2 del P1 está cerrada. La memoria única (`52` págs.) y el PDF del P2 quedan actualizados en `docs/entregas/entrega-2/`. Pendiente únicamente para el `15/12`: que `@CarmenOrmeno` acepte la invitación ya enviada al P2 (en P1 y P3 ya consta como colaboradora), subir la memoria única en PDF a Moodle el 15/12, enviar el correo final a prácticas y cerrar `#76–#79`. | #76–#79 | Parejas 1 y 2, Equipo 3 y Jorge | 14/12 · 15/12 |
| ✅ | PR #126 y PR #128 fusionadas en `develop` (`23cf57e`): `SESCAM.vpp` versionado, especificación de 24 CU, actas nº 9–17, `AGENTS.md`, `D-058`, Excel de imputaciones y memoria única (`52` págs.); `#104` y `#70` cerradas. | #104 / #70 | Jorge | 12/12 |
| ✅ | PR #129 (`fix/m3-orden-consentimientos`, `D-059`) y PR #130 (`feat/portal-web-ui`, `D-060`) aprobadas por `@Neesii` y fusionadas en `develop` (`039e703` y `1b205d8`), dejando **650 tests en verde** y el rediseño clínico HIS/RIS integrado. | #68 / #71 | Jorge (+ `@Neesii`) | 12/12 |
| ✅ | Horas reales (`240,5 h`), notas individuales (`7 / 7`) y consenso grupal (`9 / 10`) consolidados y cerrados en **#71** tras aprobar `@marcoss66` y fusionar la **PR #132** (`7ff00af`). | #71 | Todo el equipo (volcado Jorge) | 12/12 |
| 🟡 | Release `v1.0.0`: rama `release/v1.0.0` creada desde `7ff00af`, **`12` `pom.xml` en `1.0.0`** (`D-061`), `v0.5.0` consolidada (`D-045`) y PR abierta a `main` (`Ref #72`). Resta `Approve`, merge a `main`, tag/Release `v1.0.0`, retrofusión a `develop` (`Closes #72`) y conservar ramas históricas (`D-058`). | #72 | Jorge (+ revisor par) | 12/12 → 13/12 |
| ✅ | Ajuste final SCMP (12/12, PR #128): creado `AGENTS.md` en raíz, generada hoja exportable `docs/imputaciones-horas-3B2.02.xlsx`/`.csv`, fijada `develop` como rama por defecto (`D-058`), imputadas horas/nota (`10/10`) y herramientas IA de Jorge en `#71` y completada la tabla ISO/IEC 25010 y evidencias en la Wiki. | #71 / #72 | Jorge | 12/12 |
| ✅ | Captura final del tablero Kanban renovada el `12/12/2026` (`docs/imagenes/tablero-kanban-github.png`: `Product Backlog 0`, `Ready 0`, `In Progress 3`, `In Review 2` con `#72`/`#76`, `Done 68` tras cerrar `#71` y `PR #132`), junto a `visual-paradigm-teamwork.png` y `portal-web-sescam.png`. | #71 / #72 | Jorge | 12/12 |
| ⚪ | Mejoras opcionales de la sección 0.3 (`D-057`, RBAC hasta el cliente, suites ISO 25010 y JaCoCo en `integracion-e2e`). | — | Responsables de módulo | Después de `v1.0.0` |

---

## 1. Resumen Ejecutivo de Salud del Proyecto (auditoría del 29/11/2026 — registro histórico)

> *A partir de aquí, y hasta el final del documento, el contenido refleja el estado del 29/11/2026. El estado vigente está en la sección 0.*

El proyecto presenta un **buen avance funcional en el núcleo backend** (**18 de 24 Casos de Uso implementados y mergeados en `origin/develop`** tras el merge de la PR #61 de CU-24, con **410/410 tests pasando en verde** en la suite Maven multimódulo), además de una reciente reestructuración física Cliente-Servidor (`modulo-common-interfaces`, `backend/`, `frontend/`, D-032). Sin embargo, de cara a la entrega final del **15 de diciembre de 2026**, existen **desviaciones críticas de Gestión de Configuración (SCMP), Calidad (ISO2) y Trazabilidad**:

### Hallazgos Críticos (Semáforo Rojo/Ámbar)
1. **Desincronización de ramas (`develop` local, `origin/develop` y `origin/main`):**
   - `develop` local está en `717d012` (PR #58), **4 commits por detrás** de `origin/develop` (`dcc0cdf`: incluye PR #60 CU-05 y PR #61 CU-24).
   - **`origin/main` está congelada desde el 28/10/2026 (`1506c0b`)** tras el *revert* de PR #18: solo contiene `README.md` y `.github/ISSUE_TEMPLATE/` (con dos archivos residuales mal ubicados: `DECISIONS.md` y `pom.xml`), **sin ninguna release ni código Java**.
   - Existe una rama remota con nombre excesivamente largo (`origin/8-cu-14-administrar-agendas-diarias-...`) que excede `MAX_PATH` en Windows y hace fallar `git fetch origin` completo sobre clones locales nuevos.
2. **Discrepancia de identificador de grupo (`3B2.02` vs `3B1.01`):**
   - El repositorio remoto se llama `jorgeeprado/2026-ISO2-3B2.02`, mientras que la carpeta local, `README.md`, `CONTEXT.md`, `DECISIONS.md`, `PLAN.md`, `pom.xml` y enlaces absolutos de la Wiki siguen referenciando **`3B1.01`** (y enlaces rotos `.../2026-ISO2-3B1.01/...`).
3. **SemVer, JaCoCo y CI/CD incompletos:**
   - Todos los `pom.xml` (11 artefactos) continúan en `0.1.0-SNAPSHOT`; **no se han publicado tags ni releases** (`v0.1.0` a `v0.4.0`) pese a que según `PLAN.md` ya deberían estar cerradas hasta `v0.4.0` (27/11/2026).
   - Solo **3 de 7 módulos** de negocio tienen `jacoco-maven-plugin:0.8.12` (umbral ≥80%) en su `pom.xml` (`modulo-citas-agendas`, `modulo-notificaciones-calidad`, `modulo-prescripcion-seguimiento`). Faltan `modulo-realizacion-informes-dicom`, `modulo-usuarios-seguridad`, `modulo-catalogo-configuracion`, `modulo-analitica-estadisticas` y `frontend`.
   - **No existe `.github/workflows/`** (0 pipelines CI/CD en GitHub Actions).
4. **Brechas funcionales y técnicas en Java (para el agente del IDE):**
   - **PR #59 (`CU-07`, `feature/CU07-seguimiento-periodico`) abierta y en estado `CONFLICTING` (`DIRTY`)**: no por la reestructuración a `backend/`, sino por solapamiento en 5 archivos de `modulo-prescripcion-seguimiento` con la PR #60 (`CU-05`, de la misma autora, mergeada el 27/11).
   - **CU-17 (`modulo-catalogo-configuracion`) desalineado**: `CatalogoServiceImpl` implementa `CatalogoService` (`PruebaDiagnosticaDTO` en un `HashMap`), **no implementa `ICatalogoConfiguracionService`** (`PruebaCatalogoDTO`, interfaz oficial que consumen `AnaliticaEstadisticasServiceImpl` y `SescamBackendGateway`), y carece de capas `persistencia`/`presentacion` y JaCoCo.
   - **3 CUs pendientes de implementar desde cero (`UnsupportedOperationException`)**: `CU-03` y `CU-09` (Jorge, Módulo 3; incluye disparar `<<extend>>` a `CU-24` e `IAuditoriaService`) y `CU-04` (Marcos, Módulo 4).
   - **1 CU parcial (`CU-20`, Carlos, Módulo 5)**: `ISsoClient` (CU-18/CU-20), `ISisAdmisionClient` (CU-12) y `IPacsClient` (CU-10) se consumen puntualmente, pero **`IHceClient` no se consume en ningún módulo**, no hay servicio/controlador/adaptadores para supervisar integraciones externas (`SUPERVISAR_CONECTORES`) y existe una rama `origin/feature/CU-20-gestionar-integracion-sistemas` creada por Inés el 04/11 que solo contiene código antiguo de `CU-10`.
   - **Integración E2E (`Iteración N`)**: `SescamBackendGateway` aún referencia `ICitasAgendasService` (que solo implementa parcialmente `AutogestionCitasServiceImpl`) y no cablea las interfaces segregadas (`GestionAgendaService`, `CitacionAdministrativaService`, `GestionListaEsperaService`, `ConsultaSolicitudesAgendasService`, `ReasignacionHuecosService`, `IAuditoriaService`).
5. **Gobernanza GitHub (Issues, Labels, Milestones, Kanban) sin estructurar:**
   - **0 etiquetas personalizadas** (solo las 10 por defecto de GitHub; la plantilla `caso-de-uso.md` referencia `caso-de-uso` y `pud` inexistentes).
   - **0 Milestones** creados (`v0.1.0`–`v1.0.0`).
   - **22 Issues totales**: 100% sin `labels` y sin `milestone`; 10 sin `assignee`; **5 Issues abiertas cuyo CU ya está mergeado** (`#8`, `#14`, `#21`, `#25`, `#40`); **5 CUs sin Issue creada** (`CU-03`, `CU-04`, `CU-09`, `CU-20`, `CU-21`) más todas las tareas transversales de Iteración 0 y N; enlaces rotos a `KevinRuedas183/ISO24-ISO2-C01` en `#25` y marcas `[cite: ...]` en `#7` y `tarea_radit.md`.
   - **GitHub Project (Kanban)**: `hasProjectsEnabled: true`, pero 0 proyectos clásicos y el token actual de `gh` carece del scope `read:project` / `project` (requiere `gh auth refresh -s project` para inspeccionar y sincronizar Projects v2).
6. **Artefactos obligatorios del enunciado ausentes en repositorio y Wiki desactualizada:**
   - **0 ficheros de modelado Visual Paradigm (`.vpp`), PlantUML/XML, hojas de imputación de horas o Manual de Usuario** en todas las ramas remotas.
   - **Wiki**: de 11 páginas, **5 son stubs vacíos** (`Planificación.md`, `Decisiones.md`, `Requisitos-y-casos-de-uso.md`, `Autoevaluación-y-experiencia.md`, `Equipo-y-roles.md`), faltan actas desde el `04/11/2026` (solo existen `Acta nº 1` y `Acta nº 2`), `Home.md` tiene enlaces rotos y `[cite: 2]`, `Gestión-de-Configuración.md` está en HTML crudo con datos desactualizados (indica "6 personas" y SemVer distinto al de `PLAN.md`), y existe una página con comillas dobles en el nombre (`🌐-Cómo-llevar-el-proyecto-"A-Gran-Escala"-sin-agobiarse-(Las-5-Reglas-de-Oro).md`) que **rompe `git clone` de la Wiki en Windows**.

---

## 2. Diagnóstico Detallado del Repositorio Local y Remoto

### 2.1. Remotos, Ramas y Sincronización
- **Remoto:** `origin -> https://github.com/jorgeeprado/2026-ISO2-3B2.02.git`
- **Estado local:** `develop` en `717d012` (*Merge PR #58*), árbol limpio, **4 commits por detrás de `origin/develop` (`dcc0cdf`)**:
  - `80d439a` `feat(modulo-2): implementacion de CU-05 consulta y seguimiento (#21)`
  - `2c9e72c` `Merge pull request #60 from jorgeeprado/feature/CU05-consulta-seguimiento`
  - `144d2a1` `feat(notificaciones): implementar CU-24 alerta por hallazgo radiológico crítico (#13)`
  - `dcc0cdf` `Merge pull request #61 from jorgeeprado/feature/CU24-alerta-hallazgo-critico`
- **Estado de `origin/main`:** Commit `1506c0b` (28/10/2026). Contiene únicamente `README.md` y `.github/ISSUE_TEMPLATE/{DECISIONS.md, caso-de-uso.md, pom.xml, tarea_radit.md}`. **No contiene código Java ni releases.**
- **Ramas locales (12):** `develop`, `main`, `feature/CU-10-registro-realizacion-pruebas`, `feature/CU-14-gestion-citas-agendas`, `feature/CU-15-gestion-listas-espera`, `feature/CU-18-gestionar-roles-permisos`, `feature/CU-19-auditar-actividades-acceso-datos`, `feature/CU-22-consentimiento-informado`, `feature/CU00-infraestructura-multimodulo`, `feature/CU16-informes-operativos-agendas`, `feature/reestructuracion-arquitectura-cliente-servidor`, `fix/alineacion-contratos-citas-catalogo`.
- **Ramas remotas (25):** Incluyen ramas ya mergeadas sin podar, dos ramas `copilot/*`, una rama de revert, la rama problemática con nombre largo `origin/8-cu-14-administrar-agendas-diarias-de-médicos-y-salas-técnicas-modulo-citas-agendas-v020---para-pedro-de-la-fuente-y-pablo-sánchez-módulo-1`, la rama activa con PR abierta `origin/feature/CU07-seguimiento-periodico`, y `origin/feature/CU-20-gestionar-integracion-sistemas` (creada el 04/11/2026 por Inés sobre PR #24, sin commits de CU-20).

### 2.2. Discrepancias `2026-ISO2-3B2.02` vs `3B1.01`
| Archivo (en `origin/develop`) | Línea(s) | Texto actual con `3B1.01` |
| :--- | :--- | :--- |
| `README.md` | L10, L33, L106 | `Grupo de Prácticas: 3B1.01`, árbol `2026-ISO2-3B1.01/`, enlace `https://github.com/jorgeeprado/2026-ISO2-3B1.01/wiki` |
| `CONTEXT.md` | L5 | `Grupo 3B1.01` |
| `DECISIONS.md` | L4 | `Equipo 3B1.01` |
| `PLAN.md` | L4 | `Equipo 3B1.01` |
| `pom.xml` | L13 | `Grupo 3B1.01` |
| Wiki `Home.md` | L12, L19 | Enlaces absolutos a `https://github.com/jorgeeprado/2026-ISO2-3B1.01/...` |
| Wiki `Actas-de-reuniones.md` | L4, L6 | Enlaces absolutos a `https://github.com/jorgeeprado/2026-ISO2-3B1.01/wiki/...` |

### 2.3. Versiones Maven (`pom.xml`), JaCoCo y Entorno de Compilación
- **Versiones actuales:** Todos los **11 archivos `pom.xml`** (`pom.xml`, `modulo-common-interfaces/pom.xml`, `backend/pom.xml`, 7 módulos `backend/*/pom.xml`, `frontend/pom.xml`) declaran `<version>0.1.0-SNAPSHOT</version>`.
- **Desfase frente a `PLAN.md`:**
  - `v0.1.0` (28/10/2026 — Hito 0 Inicio): código base en `develop`, sin tag/release ni merge a `main`.
  - `v0.2.0` (04/11/2026 — Hito 1 Oleada 1: CU-17, CU-18, CU-12, CU-14): sin release; CU-17 incompleto/desalineado.
  - `v0.3.0` (13/11/2026 — Hito 2 Bloque 1: CU-06, CU-07, CU-15, CU-13, CU-01, CU-08): sin release; CU-07 bloqueado en PR #59.
  - `v0.4.0` (27/11/2026 — Hito 3 Oleada 3: CU-22, CU-10, CU-19, CU-02, CU-09, CU-03): sin release; faltan CU-09 y CU-03.
  - `v1.0.0` (15/12/2026 — Hito Final Oleada 4 + It. N): en curso.
- **Cobertura JaCoCo (`jacoco-maven-plugin:0.8.12`, mínimo 80% instrucciones):**
  - Configurado y pasando: `modulo-citas-agendas`, `modulo-prescripcion-seguimiento`, `modulo-notificaciones-calidad`.
  - **Sin JaCoCo configurado:** `modulo-realizacion-informes-dicom`, `modulo-usuarios-seguridad`, `modulo-catalogo-configuracion`, `modulo-analitica-estadisticas`, `frontend`, `modulo-common-interfaces`.
- **Verificación real de compilación y tests (clon aislado en scratch, JDK 25 con `--release 17` y Maven 3.9.4):**
  - Nota entorno Windows local: el `java` por defecto del PATH es `JRE 1.8.0_511` y no existe `JAVA_HOME` global; compilando con el JDK de la extensión Java (`25.0.4.1`, `--release 17`), `origin/develop (dcc0cdf)` logra **`BUILD SUCCESS` con 410 tests ejecutados, 0 fallos, 0 errores, 0 omitidos**:
    - `modulo-common-interfaces`: 2 tests
    - `modulo-citas-agendas`: 150 tests (+ JaCoCo ≥80% OK)
    - `modulo-prescripcion-seguimiento`: 21 tests (+ JaCoCo ≥80% OK)
    - `modulo-realizacion-informes-dicom`: 40 tests
    - `modulo-notificaciones-calidad`: 45 tests (+ JaCoCo ≥80% OK)
    - `modulo-usuarios-seguridad`: 112 tests
    - `modulo-catalogo-configuracion`: 8 tests
    - `modulo-analitica-estadisticas`: 21 tests
    - `frontend`: 11 tests
  - *(Nota técnica para el agente del IDE: JaCoCo `0.8.12` emite avisos `Unsupported class file major version 69` si se ejecuta bajo JDK 25 en clases del sistema aunque no rompe el check; se recomienda usar JDK 17 LTS oficial según D-003 o actualizar JaCoCo solo si se requiere soporte de JDK superiores).*

### 2.4. Artefactos Obligatorios (`.vpp`, PlantUML/XML, Horas, Manual) y `.github/`
- **Visual Paradigm (`.vpp`) / PlantUML / XML / Imputación de horas / Manual de Usuario:** **0 archivos** encontrados en `origin/develop`, `origin/main` y las 25 ramas remotas.
- **`.github/workflows/`:** **Inexistente** (0 workflows de CI/CD). (En local hay un directorio no versionado `.github/modernize/java-upgrade/`).
- **`.github/ISSUE_TEMPLATE/caso-de-uso.md`:** Estructura sólida (RADIT, contratos, DoD, estimación con/sin IA), pero declara `labels: ["caso-de-uso", "pud"]` que **no existen en GitHub**.
- **`.github/ISSUE_TEMPLATE/tarea_radit.md`:** Contiene **6 marcas `[cite: 2]`** residuales (líneas 10, 13, 16, 22, 23, 24) y no asigna etiquetas base.

---

## 3. Diagnóstico Completo de GitHub (Colaboradores, PRs, Issues, Labels, Milestones, Kanban)

### 3.1. Colaboradores (8)
| Username GitHub | Permisos | Integrante / Rol esperado |
| :--- | :--- | :--- |
| `jorgeeprado` | `admin` | Jorge Prado Novillo (Coordinador / SCMP / Módulo 3) |
| `javiglr` | `write` | Javier Gómez-Lobo Ramírez (Módulo 7) |
| `carldm011` | `write` | Carlos de la Dueña Marques (Módulo 5) |
| `Neesii` | `write` | Inés Ballesteros Ontalba (Módulo 2) |
| `pedrodlafuente` | `write` | Pedro de la Fuente Pintado (Módulos 1 y 6) |
| `PabloSanchezOr` | `write` | Pablo Sánchez Orozco (Módulos 1 y 6) |
| `marcoss66` | `write` | Marcos Díaz-Pavón Romero (Módulo 4) |
| `CarmenOrmeno` | `write` | **Posible profesora de prácticas (Carmen Ormeño) — confirmar** |

### 3.2. Pull Requests (38 totales: 35 MERGED, 2 CLOSED, 1 OPEN)
- **PR #61 (`feature/CU24-alerta-hallazgo-critico -> develop`, `marcoss66`):** **YA MERGEADA** en `origin/develop` (`dcc0cdf`) el `2026-11-29T17:22:53Z`. Añade `emitirAlertaHallazgoCritico`, endpoint REST, método en `SescamBackendGateway`, D-033 y 12 nuevos tests en Módulo 4 + 1 en Frontend. Deja pendiente el punto de extensión `<<extend>>` en `CU-09`.
- **PR #59 (`feature/CU07-seguimiento-periodico -> develop`, `Neesii`):** **ABIERTA** y **`CONFLICTING` (`DIRTY`)**.
  - **Validación de build de su propia rama (`0763110`):** Compila y supera **`BUILD SUCCESS`** (396 tests en verde, 0 fallos, JaCoCo ≥80% superado en `modulo-prescripcion-seguimiento`).
  - **Causa exacta del conflicto:** **NO es por la reestructuración a `backend/`** (la rama ya parte de después de PR #58). El conflicto se produce contra **PR #60 (`CU-05`, mergeada después en `2c9e72c`)** porque ambas PRs modificaron e introdujeron independientemente los mismos **5 archivos** en `backend/modulo-prescripcion-seguimiento/`:
    1. `pom.xml` (ambas añaden `jacoco-maven-plugin:0.8.12`).
    2. `PrescripcionService.java` (CU-05 añadió `validarPaciente` en `listarSolicitudesPorPaciente`, `Collectors.toUnmodifiableList()` y desempate `.thenComparing(Prescripcion::getId)`; CU-07 validó `mesesPeriodicidad <= 0` antes de `validarSolicitud` y calculó `fechaSolicitud.plusMonths(periodicidadMeses)` en `autogenerarSiguienteCicloSeguimiento`).
    3. `PrescripcionServiceTest.java` (tests añadidos en zonas adyacentes).
    4. `PrescripcionRepositoryInMemoryTest.java` (ambas crearon el fichero nuevo independientemente: 3 tests en CU-05 vs 2 en CU-07).
    5. `PrescripcionControllerTest.java` (ambas crearon el fichero nuevo independientemente con distinta nomenclatura de métodos de test).
  - **Recomendación para el agente del IDE:** Rebasear/mergear `origin/develop` en `feature/CU07-seguimiento-periodico` conservando las validaciones/ordenaciones de CU-05, los ajustes de periodicidad de CU-07 y la unión de tests de ambas suites (`Repository` y `Controller`) manteniendo cobertura ≥80%.

### 3.3. Auditoría de las 22 Issues Existentes (7 OPEN, 15 CLOSED)
- **Labels:** 0 de 22 issues tienen etiquetas.
- **Milestones:** 0 de 22 issues tienen milestone.
- **Issues ABIERTAS cuyo CU ya está mergeado en `origin/develop` (5 a cerrar, más análisis de `#6` y `#20`):**
  1. `#8` (OPEN, `CU-14`, assignee `PabloSanchezOr`) — PR #39 mergeada el 10/11. Falta asignar también a `pedrodlafuente`, etiquetar, asignar milestone y cerrar con enlace a PR #39.
  2. `#14` (OPEN, `CU-16`, assignee `javiglr`) — PR #37 mergeada el 09/11. Etiquetar, asignar milestone y cerrar con enlace a PR #37.
  3. `#21` (OPEN, `CU-05`, **sin assignee**) — PR #60 mergeada el 27/11. Asignar a `Neesii`, corregir referencia a `IPrescripcionService`/`v1.0.0`, etiquetar, asignar milestone y cerrar con enlace a PR #60.
  4. `#25` (OPEN, `CU-10`, assignee `jorgeeprado`) — PR #24 mergeada el 04/11. Corregir enlace roto a `KevinRuedas183/ISO24-ISO2-C01/wiki`, etiquetar, asignar milestone y cerrar con enlace a PR #24.
  5. `#40` (OPEN, `CU-15`, assignees `pedrodlafuente`, `PabloSanchezOr`) — PR #41 mergeada el 10/11. Limpiar título (`[COMPONENTE/VERSIÓN] - Título breve de la tareaCU-15:...`), etiquetar, asignar milestone y cerrar con enlace a PR #41.
  6. *Caso especial `#6` (OPEN, `CU-17`, **sin assignee**)*: Aunque PR #30 se mergeó el 08/11, `CatalogoServiceImpl` no implementa `ICatalogoConfiguracionService` ni tiene `persistencia`/`presentacion` ni JaCoCo. **Propuesta:** Mantener `#6` **ABIERTA** (o reabrir/actualizar como tarea pendiente de alineación con `ICatalogoConfiguracionService`), asignarla a `pedrodlafuente` y `PabloSanchezOr`, etiquetarla y darle milestone `v0.2.0` (o `v1.0.0` de deuda técnica) hasta que el agente del IDE la alinee.
  7. *Caso especial `#20` (OPEN, `CU-07`, **sin assignee**)*: PR #59 en conflicto. **Propuesta:** Mantener `#20` **ABIERTA**, asignarla a `Neesii`, corregir interfaz (`IPrescripcionService`), etiquetar y asignar milestone `v0.3.0` hasta que el IDE resuelva PR #59.
- **Issues CERRADAS sin assignee, sin labels, sin milestone o con defectos:**
  - Sin `assignee`: `#10` (CU-06 -> `Neesii`), `#48` (CU-23 -> `PabloSanchezOr`), `#49` (CU-08 -> `PabloSanchezOr`), `#50` (CU-01 -> `PabloSanchezOr`), `#51` (Deuda técnica VSCode -> `jorgeeprado`), `#52` (Seguimiento CU-01 -> `jorgeeprado`/`PabloSanchezOr`), `#56` (CU-19 -> `carldm011`).
  - Defectos de formato/contenido: `#7` (contiene marcas `[cite: ...]`), `#13` (cerrada antes del merge final de PR #61, ahora ya mergeado en `dcc0cdf` pero sin comentario de cierre ni labels/milestone), `#48`/`#49`/`#50`/`#51`/`#52` (sin plantilla RADIT ni estimación con/sin IA).

### 3.4. Labels, Milestones y GitHub Project (Kanban)
- **Labels actuales:** Solo las 10 por defecto (`accessibility`, `bug`, `documentation`, `duplicate`, `enhancement`, `good first issue`, `help wanted`, `invalid`, `question`, `wontfix`).
- **Milestones actuales:** Ninguno (`0`).
- **GitHub Project (Kanban):** `hasProjectsEnabled: true`, 0 proyectos clásicos (`404`). No es posible consultar Projects v2 porque el token actual de `gh` (`admin:public_key`, `gist`, `read:org`, `repo`) **no tiene el scope `read:project`/`project`**.

---

## 4. Matriz Completa de Trazabilidad: 24 Casos de Uso + Iteración 0 + Iteración N

| Iteración | Caso de Uso / Hito | Módulo (`backend/...`) | Responsable | Estado Real Código (`origin/develop` `dcc0cdf`) | Issue # | PR # | Estado Gestión / Acción |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **It. 0** | **Arquitectura Multímódulo + Cliente-Servidor** | `common`, `backend`, `frontend` | Jorge Prado (coord.) | **Implementado y en `develop`** | ❌ Sin Issue | #19, #58 (Merged) | Crear Issue histórica y cerrar con #19/#58 |
| **It. 1** | **CU-17:** Catálogo de pruebas y parámetros | `modulo-catalogo-configuracion` | Pedro / Pablo | ⚠️ **Parcial / Desalineado** (usa `CatalogoService`, no `ICatalogoConfiguracionService`) | #6 (Open) | #30 (Merged) | Mantener **ABIERTA** para alinear contrato + JaCoCo; asignar a Pedro/Pablo |
| **It. 2** | **CU-18:** Gestionar roles y permisos (RBAC) | `modulo-usuarios-seguridad` | Carlos (`carldm011`) | **Implementado y en `develop`** | #7 (Closed) | #54 (Merged) | Actualizar cuerpo (quitar `[cite:]`), labels, milestone `v0.2.0` |
| **It. 3** | **CU-12:** Alta, modificación y baja lógica pacientes | `modulo-usuarios-seguridad` | Carlos (`carldm011`) | **Implementado y en `develop`** | #9 (Closed) | #45 (Merged) | Añadir labels, milestone `v0.2.0` |
| **It. 4** | **CU-14:** Administrar agendas diarias médicos/salas | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #8 (Open) | #39 (Merged) | Asignar también a `pedrodlafuente`, labels, milestone `v0.2.0` y **CERRAR** |
| **It. 5** | **CU-06:** Prescribir prueba diagnóstica puntual | `modulo-prescripcion-seguimiento` | Inés (`Neesii`) | **Implementado y en `develop`** | #10 (Closed) | #53 (Merged) | Asignar a `Neesii`, labels, milestone `v0.3.0` |
| **It. 6** | **CU-07:** Prescribir seguimiento periódico | `modulo-prescripcion-seguimiento` | Inés (`Neesii`) | 🔀 **En PR abierta con conflicto** (base en #53, refina #59) | #20 (Open) | **#59 (OPEN - CONFLICT)** | Asignar a `Neesii`, corregir plantilla, labels, milestone `v0.3.0`; IDE resuelve #59 |
| **It. 7** | **CU-15:** Gestionar listas de espera y huecos | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #40 (Open) | #41 (Merged) | Limpiar título, labels, milestone `v0.3.0` y **CERRAR** |
| **It. 8** | **CU-13:** Asignar, reprogramar y cancelar citas | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #42 (Closed) | #43 (Merged) | Añadir labels, milestone `v0.3.0` |
| **It. 9** | **CU-01:** Consultar y autogestionar citas (paciente) | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #50 (Closed) | #44 (Merged) | Asignar `PabloSanchezOr`, plantilla completa, labels, milestone `v0.3.0` |
| **It. 10** | **CU-08:** Consultar solicitudes y agendas disponibles | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #49 (Closed) | #46 (Merged) | Asignar `PabloSanchezOr`, plantilla completa, labels, milestone `v0.3.0` |
| **It. 11** | **CU-22:** Consentimiento informado y checklist | `modulo-realizacion-informes-dicom` | Jorge (`jorgeeprado`) | **Implementado y en `develop`** | #11 (Closed) | #23 (Merged) | Añadir labels, milestone `v0.4.0` |
| **It. 12** | **CU-10:** Registrar realización de prueba e incidencias | `modulo-realizacion-informes-dicom` | Jorge (`jorgeeprado`) | **Implementado y en `develop`** | #25 (Open) | #24 (Merged) | Arreglar link wiki en cuerpo, labels, milestone `v0.4.0` y **CERRAR** |
| **It. 13** | **CU-19:** Auditar actividades y accesos clínicos | `modulo-usuarios-seguridad` | Carlos (`carldm011`) | **Implementado y en `develop`** | #56 (Closed) | #55 (Merged) | Asignar a `carldm011`, labels, milestone `v0.4.0` |
| **It. 14** | **CU-02:** Emitir y consultar notificaciones (`02.1`/`02.2`) | `modulo-notificaciones-calidad` | Marcos (`marcoss66`) | **Implementado y en `develop`** | #26, #27 (Closed) | #28, #29 (Merged) | Añadir labels, milestone `v0.4.0` |
| **It. 15** | **CU-09:** Crear/consultar informes y visor DICOM | `modulo-realizacion-informes-dicom` | Jorge (`jorgeeprado`) | ❌ **Pendiente** (`UnsupportedOperationException` + falta hook CU-24) | ❌ Sin Issue | — | **CREAR Issue** para `jorgeeprado` (`v0.4.0`) |
| **It. 16** | **CU-03:** Consultar historial de pruebas realizadas | `modulo-realizacion-informes-dicom` | Jorge (`jorgeeprado`) | ❌ **Pendiente** (`UnsupportedOperationException`) | ❌ Sin Issue | — | **CREAR Issue** para `jorgeeprado` (`v0.4.0`) |
| **It. 17** | **CU-23:** Reasignación inteligente de huecos (<48h) | `modulo-citas-agendas` | Pedro / Pablo | **Implementado y en `develop`** | #48 (Closed) | #47 (Merged) | Asignar `PabloSanchezOr`, plantilla completa, labels, milestone `v1.0.0` |
| **It. 18** | **CU-24:** Alerta clínica por hallazgo crítico | `modulo-notificaciones-calidad` | Marcos (`marcoss66`) | **Implementado y en `develop`** (falta disparo desde CU-09) | #13 (Closed) | #61 (Merged) | Añadir labels, milestone `v1.0.0` y comentario trazable a PR #61 |
| **It. 19** | **CU-05:** Consultar seguimiento periódico | `modulo-prescripcion-seguimiento` | Inés (`Neesii`) | **Implementado y en `develop`** | #21 (Open) | #60 (Merged) | Asignar `Neesii`, corregir interfaz/versión, labels, milestone `v1.0.0` y **CERRAR** |
| **It. 20** | **CU-04:** Incidencias y encuestas de satisfacción | `modulo-notificaciones-calidad` | Marcos (`marcoss66`) | ❌ **Pendiente** (`UnsupportedOperationException`) | ❌ Sin Issue | — | **CREAR Issue** para `marcoss66` (`v1.0.0`) |
| **It. 21** | **CU-20:** Integración sistemas externos (SSO/HCE/PACS) | `modulo-usuarios-seguridad` | Carlos (`carldm011`) | ⚠️ **Parcial** (falta supervisión conectores y uso de `IHceClient`; rama de Inés vacía) | ❌ Sin Issue | — | **CREAR Issue** para `carldm011` (`v1.0.0`) |
| **It. 22** | **CU-11:** Estadísticas de prescripción médica | `modulo-analitica-estadisticas` | Javier (`javiglr`) | **Implementado y en `develop`** | #15 (Closed) | #36 (Merged) | Añadir labels, milestone `v1.0.0` |
| **It. 23** | **CU-16:** Informes operativos de ocupación y demoras | `modulo-analitica-estadisticas` | Javier (`javiglr`) | **Implementado y en `develop`** | #14 (Open) | #37 (Merged) | Añadir labels, milestone `v1.0.0` y **CERRAR** con PR #37 |
| **It. 24** | **CU-21:** Estadísticas globales y cuadros de mando | `modulo-analitica-estadisticas` | Javier (`javiglr`) | **Implementado y en `develop`** (incluido en PR #36) | ❌ Sin Issue | #36 (Merged) | **CREAR Issue** trazable (v1.0.0) para completar/cerrar con #36 |
| **It. N** | **Cierre:** E2E, Testing T4/T5, JaCoCo ≥80%, CI, VP, Manual, Wiki | Transversal (`all`) | Todos (coord. Jorge) | ❌ **Pendiente** (solo 3/7 módulos con JaCoCo; sin `.vpp`, sin manual, `main` vacía) | ❌ Sin Issue | — | **CREAR Issues específicas de Iteración N** (`v1.0.0`) |

---

## 5. Auditoría Detallada de la Wiki (`2026-ISO2-3B2.02.wiki.git`)

| Página en Wiki | Tamaño | Estado actual | Problemas detectados |
| :--- | :---: | :--- | :--- |
| `Home.md` | 1.889 B | Parcial / Rota | 3 marcas `[cite: 2]`; link a `3B1.01/blob/main/.github/ISSUE_TEMPLATE/DECISIONS.md`; link plural roto `Requisitos-y-casos-de-usos`; 2 ítems sin enlace (`Ficheros MD y VP`, `Imputación de horas`); link `3B1.01` a guía con comillas; texto *"PR hacia main"* ignorando `develop`. |
| `Planificación.md` | 185 B | **Stub vacío** | Solo 2 líneas de descripción; falta presupuesto (15.000 €), comparativa con/sin IA (600h vs 1.420h), releases SemVer y matriz de 24 iteraciones. |
| `Equipo-y-roles.md` | 288 B | **Stub** | Solo lista nombres y "Coordinador" en Jorge; faltan usuarios GitHub, reparto modular, roles PUD/RADIT y matriz de revisores de PRs. |
| `Decisiones.md` | 48 B | **Stub vacío** | Solo 2 líneas; falta resumen/índice de `D-001` a `D-033` y enlace correcto a `develop/DECISIONS.md`. |
| `Requisitos-y-casos-de-uso.md` | 71 B | **Stub vacío** | Solo 1 línea; faltan actores, RN-01..08, RNF-01..11, 24 CUs con trazabilidad y enlace a modelado. |
| `Autoevaluación-y-experiencia.md` | 147 B | **Stub vacío** | Solo 2 líneas; faltan los 7 bloques individuales obligatorios de autoevaluación/autocrítica y reflexión sobre el uso de IA. |
| `Actas-de-reuniones.md` | 322 B | Incompleta | Links absolutos apuntando a `3B1.01`; solo indexa 2 actas (hasta 04/11/2026). Faltan actas semanales del 11/11, 18/11, 22/11 y 29/11. |
| `Acta-nº1.md` | 2.899 B | Completa (18/10) | Revisar coherencia menor de enlaces. |
| `Acta-nº2.md` | 2.587 B | Completa (04/11) | Revisar coherencia menor de enlaces. |
| `Gestión-de-Configuración.md` | 10.507 B | HTML crudo / Desfasada | Pegada como HTML (`<html><body><!--StartFragment-->`); dice *"6 personas"* (son 7), *"un módulo Maven por iteración"* y SemVer distinto al de `PLAN.md`. |
| `🌐-Cómo-llevar-el-proyecto-"A-Gran-Escala"-sin-agobiarse-(Las-5-Reglas-de-Oro).md` | 2.878 B | **Nombre inválido Windows** | Contiene comillas `"` que **rompen `git checkout` en Windows** (`invalid path`); tono informal interno incompatible con auditoría docente. |

---

## 6. Plan de Acción Detallado para la Fase 2 (Pendiente de Confirmación)

### Paso 2.1 — Etiquetas (Labels) Estandarizadas a Crear
*(Se mantendrán las etiquetas útiles de GitHub como `bug`, `documentation`, `enhancement` y se crearán las siguientes)*:
- **Prioridad / Importancia:**
  - `prioridad:alta` (`#B60205` — Ruta crítica Bloque 1 / Core clínico / Bloqueantes)
  - `prioridad:media` (`#FBCA04` — Oleada 3/4 y mantenimiento)
  - `prioridad:baja` (`#0E8A16` — Mejoras menores / limpieza no bloqueante)
- **Módulos (9):**
  - `modulo-common`, `modulo-1`, `modulo-2`, `modulo-3`, `modulo-4`, `modulo-5`, `modulo-6`, `modulo-7`, `frontend`
- **Tipo / Metodología (5):**
  - `caso-de-uso`, `pud`, `testing-mantenimiento`, `documentacion`, `arquitectura`
- **Fases PUD (4):**
  - `fase:inicio`, `fase:elaboracion`, `fase:construccion`, `fase:transicion`

### Paso 2.2 — Milestones a Crear (5)
1. `v0.1.0 - Hito 0: Inicio y Arquitectura Base` (fecha: `2026-10-28`)
2. `v0.2.0 - Hito 1: Cimientos Maestros (Oleada 1)` (fecha: `2026-11-04`)
3. `v0.3.0 - Hito 2: Core Prescripción y Citas (Oleada 2)` (fecha: `2026-11-13`)
4. `v0.4.0 - Hito 3: Ejecución, DICOM e Informes (Oleada 3)` (fecha: `2026-11-27`)
5. `v1.0.0 - Hito Final: Valor Añadido, Analítica y Cierre` (fecha: `2026-12-15`)

### Paso 2.3 — Issues a CERRAR (5, previo enriquecimiento de assignee/labels/milestone)
1. **#8** (`CU-14`) -> Añadir `pedrodlafuente`, labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:alta`, `fase:elaboracion`], milestone `v0.2.0`, comentario trazando PR #39 (`e3fe94e`) y decisión D-011..D-016.
2. **#14** (`CU-16`) -> Labels [`caso-de-uso`, `pud`, `modulo-7`, `prioridad:media`, `fase:construccion`], milestone `v1.0.0`, comentario trazando PR #37 (`ae57d7c`).
3. **#21** (`CU-05`) -> Asignar `Neesii`, actualizar cuerpo (`IPrescripcionService`), labels [`caso-de-uso`, `pud`, `modulo-2`, `prioridad:media`, `fase:construccion`], milestone `v1.0.0`, comentario trazando PR #60 (`2c9e72c`).
4. **#25** (`CU-10`) -> Arreglar enlace roto a la Wiki, labels [`caso-de-uso`, `pud`, `modulo-3`, `prioridad:alta`, `fase:construccion`], milestone `v0.4.0`, comentario trazando PR #24 (`eee445e`).
5. **#40** (`CU-15`) -> Limpiar título, labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`, comentario trazando PR #41 (`c29a58b`).

### Paso 2.4 — Issues Existentes a ACTUALIZAR (Sin cambiar estado salvo #6/#20 que siguen OPEN)
- **Abiertas que permanecen OPEN:**
  - **#6 (`CU-17`)**: Asignar a `pedrodlafuente` y `PabloSanchezOr`, labels [`caso-de-uso`, `pud`, `modulo-6`, `prioridad:alta`, `fase:elaboracion`], milestone `v0.2.0`, añadir nota técnica indicando que PR #30 usó `CatalogoService` y falta implementar `ICatalogoConfiguracionService`, capas `persistencia`/`presentacion` y JaCoCo.
  - **#20 (`CU-07`)**: Asignar a `Neesii`, normalizar plantilla RADIT (corrigiendo `IPrescripcionService` y `SolicitudPruebaDTO`), labels [`caso-de-uso`, `pud`, `modulo-2`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`, enlazar PR #59 y advertir del conflicto con PR #60.
- **Cerradas a regularizar (assignees, labels, milestone y/o limpieza de plantilla/citas):**
  - **#7 (`CU-18`)**: Limpiar `[cite: ...]`, labels [`caso-de-uso`, `pud`, `modulo-5`, `prioridad:alta`, `fase:elaboracion`], milestone `v0.2.0`.
  - **#9 (`CU-12`)**: Labels [`caso-de-uso`, `pud`, `modulo-5`, `prioridad:alta`, `fase:elaboracion`], milestone `v0.2.0`.
  - **#10 (`CU-06`)**: Asignar `Neesii`, completar plantilla RADIT, labels [`caso-de-uso`, `pud`, `modulo-2`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`.
  - **#11 (`CU-22`)**: Labels [`caso-de-uso`, `pud`, `modulo-3`, `prioridad:alta`, `fase:construccion`], milestone `v0.4.0`.
  - **#13 (`CU-24`)**: Labels [`caso-de-uso`, `pud`, `modulo-4`, `prioridad:alta`, `fase:construccion`], milestone `v1.0.0`, añadir comentario trazando PR #61 (`dcc0cdf`) y nota del hook pendiente en `CU-09` (D-033).
  - **#15 (`CU-11`)**: Labels [`caso-de-uso`, `pud`, `modulo-7`, `prioridad:media`, `fase:construccion`], milestone `v1.0.0`.
  - **#26 (`CU-02.1`)** y **#27 (`CU-02.2`)**: Labels [`caso-de-uso`, `pud`, `modulo-4`, `prioridad:media`, `fase:construccion`], milestone `v0.4.0`.
  - **#42 (`CU-13`)**: Labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`.
  - **#48 (`CU-23`)**: Asignar `PabloSanchezOr`, completar plantilla RADIT + horas, labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:media`, `fase:construccion`], milestone `v1.0.0`.
  - **#49 (`CU-08`)**: Asignar `PabloSanchezOr`, completar plantilla RADIT + horas, labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`.
  - **#50 (`CU-01`)**: Asignar `PabloSanchezOr`, completar plantilla RADIT + horas, labels [`caso-de-uso`, `pud`, `modulo-1`, `prioridad:alta`, `fase:construccion`], milestone `v0.3.0`.
  - **#51** y **#52**: Asignar `jorgeeprado`, labels [`testing-mantenimiento`, `modulo-1`], milestone `v0.3.0`.
  - **#56 (`CU-19`)**: Asignar `carldm011`, limpiar título, labels [`caso-de-uso`, `pud`, `modulo-5`, `prioridad:alta`, `fase:construccion`], milestone `v0.4.0`.

### Paso 2.5 — Issues NUEVAS a CREAR (con plantilla oficial `.github/ISSUE_TEMPLATE/caso-de-uso.md` completa)

#### A. Resumen de las 11 Issues Nuevas (5 CUs + 6 Arquitectura/Transición)
1. **CU-09** (`@jorgeeprado`) — `modulo-3`, `v0.4.0`, `prioridad:alta` (24h sin IA / 8h con IA)
2. **CU-03** (`@jorgeeprado`) — `modulo-3`, `v0.4.0`, `prioridad:alta` (16h sin IA / 5h con IA)
3. **CU-04** (`@marcoss66`) — `modulo-4`, `v1.0.0`, `prioridad:media` (14h sin IA / 4h con IA)
4. **CU-20** (`@carldm011`) — `modulo-5`, `v1.0.0`, `prioridad:media` (20h sin IA / 6h con IA)
5. **CU-21** (`@javiglr`) — `modulo-7`, `v1.0.0`, `prioridad:media` (16h sin IA / 5h con IA; trazabilidad PR #36 + JaCoCo)
6. **It. 0 (Histórica)** (`@jorgeeprado`) — `arquitectura`, `modulo-common`, `frontend`, `v0.1.0`, `prioridad:alta` (40h con IA / 80h sin IA; cerrar con PR #19 y PR #58)
7. **It. N.1 (Integración E2E)** (`@jorgeeprado`) — `arquitectura`, `frontend`, `modulo-common`, `v1.0.0`, `prioridad:alta` (30h sin IA / 10h con IA)
8. **It. N.2 (Testing T4/T5, JaCoCo ≥80% y CI)** (`@jorgeeprado` + equipo) — `testing-mantenimiento`, `v1.0.0`, `prioridad:alta` (28h sin IA / 9h con IA)
9. **It. N.3 (Visual Paradigm `.vpp`/UML/RADIT)** (equipo) — `documentacion`, `v1.0.0`, `prioridad:alta` (36h sin IA / 14h con IA)
10. **It. N.4 (Manual de Usuario + Imputación de Horas)** (equipo) — `documentacion`, `v1.0.0`, `prioridad:alta` (24h sin IA / 8h con IA)
11. **It. N.5 (Releases SemVer y cierre `main`)** (`@jorgeeprado`) — `arquitectura`, `documentacion`, `v1.0.0`, `prioridad:alta` (12h sin IA / 4h con IA)

#### B. Cuerpos Completos con la Plantilla `.github/ISSUE_TEMPLATE/caso-de-uso.md`

##### 1) `CU-09: Crear y consultar informes clínicos y visor DICOM (modulo-realizacion-informes-dicom v0.4.0)`
- **Assignee:** `jorgeeprado` · **Labels:** `caso-de-uso`, `pud`, `modulo-3`, `prioridad:alta`, `fase:construccion` · **Milestone:** `v0.4.0`
```markdown
## 📌 Identificación del Caso de Uso e Iteración
- **Identificador:** CU-09
- **Requisito Funcional asociado:** RF-09
- **Módulo Maven:** `modulo-realizacion-informes-dicom`
- **Versión SemVer objetivo:** `v0.4.0`
- **Fase PUD:** Construcción
- **Iteración:** Iteración 15
- **Acta de reunión asociada:** [Acta nº 1](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Acta-n%C2%BA1)
- **Responsable:** @jorgeeprado

## 🎯 Objetivos y Disciplinas RADIT Involucradas
- [x] **R - Requisitos:** Redacción de borradores, consulta y firma digital de informes radiológicos vinculados a estudios DICOM.
- [x] **A - Análisis:** Flujo de estados de `EstadoInforme`, auditoría síncrona (RN-07) y extensión de alerta por hallazgo crítico (RN-06 / D-033).
- [x] **D - Diseño:** Capas MVC (`presentacion`, `dominio`, `persistencia`) y puertos `IPacsClient`, `IAuditoriaService`, `INotificacionesCalidadService` e `IHceClient`.
- [x] **I - Implementación:** Implementar `crearInforme`, `consultarInforme` y `firmarInformeDigitalmente` en `RealizacionInformesService`.
- [ ] **T - Testing (Pruebas):** Pruebas unitarias JUnit 5 y Mockito (≥ 80% cobertura con JaCoCo).

## 🔌 Contratos e Interfaces Involucrados
- **Interfaces implementadas:** `es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService`
- **Interfaces consumidas (inyección con Mocks):** `IPacsClient`, `IAuditoriaService`, `INotificacionesCalidadService`, `IHceClient`
- **DTOs utilizados:** `InformeRadiologicoDTO`, `EstadoInforme`
- **Reglas de negocio aplicadas:** RN-06, RN-07, RNF-02, RNF-03, RNF-06, RNF-09, RNF-10

## ✅ Criterios de Aceptación (Definition of Done - DoD)
- [ ] Especificación del caso de uso documentada en Visual Paradigm (campos *Project Management* cumplimentados).
- [ ] Clases implementadas en `presentacion`, `dominio`, `persistencia` sin dependencias directas a otros módulos de negocio.
- [ ] Disparo de `INotificacionesCalidadService.emitirAlertaHallazgoCritico` cuando `informe.isHallazgoCritico()` (D-033) y registro síncrono en `IAuditoriaService` (RN-07).
- [ ] Pruebas unitarias JUnit 5 + Mockito ejecutándose exitosamente (`mvn test`) con cobertura ≥ 80%.
- [ ] Pull Request abierta contra `develop` referenciando este issue y aprobada por pares.

## ⏱️ Estimación de Esfuerzo (Horas)
- **Estimación SIN usar agente de IA:** 24 horas
- **Estimación CON agente de IA (AI4SE):** 8 horas
- **Horas reales dedicadas (al cerrar el issue):** [Pendiente]
- **Desviación / Reflexión crítica:** [Pendiente al cierre]
```

##### 2) `CU-03: Consultar historial de pruebas realizadas (modulo-realizacion-informes-dicom v0.4.0)`
- **Assignee:** `jorgeeprado` · **Labels:** `caso-de-uso`, `pud`, `modulo-3`, `prioridad:alta`, `fase:construccion` · **Milestone:** `v0.4.0`
```markdown
## 📌 Identificación del Caso de Uso e Iteración
- **Identificador:** CU-03
- **Requisito Funcional asociado:** RF-03
- **Módulo Maven:** `modulo-realizacion-informes-dicom`
- **Versión SemVer objetivo:** `v0.4.0`
- **Fase PUD:** Construcción
- **Iteración:** Iteración 16
- **Acta de reunión asociada:** [Acta nº 1](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Acta-n%C2%BA1)
- **Responsable:** @jorgeeprado

## 🎯 Objetivos y Disciplinas RADIT Involucradas
- [x] **R - Requisitos:** Consulta longitudinal del historial de estudios e informes validados por paciente (accesible a `PACIENTE` y `MEDICO` por RN-05).
- [x] **A - Análisis:** Filtrado de informes validados/firmados y registro síncrono de acceso clínico (RN-07).
- [x] **D - Diseño:** Capas MVC en `modulo-realizacion-informes-dicom` consumiendo únicamente contratos comunes.
- [ ] **I - Implementación:** Implementar `consultarHistorialPruebas(String pacienteId)` en `RealizacionInformesService` y su controlador.
- [ ] **T - Testing (Pruebas):** Pruebas unitarias JUnit 5 + Mockito (≥ 80% cobertura).

## 🔌 Contratos e Interfaces Involucrados
- **Interfaces implementadas:** `es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService`
- **Interfaces consumidas (inyección con Mocks):** `IAuditoriaService`, `IUsuariosSeguridadService`
- **DTOs utilizados:** `InformeRadiologicoDTO`, `EstadoInforme`
- **Reglas de negocio aplicadas:** RN-05, RN-07, RNF-06, RNF-09, RNF-10

## ✅ Criterios de Aceptación (Definition of Done - DoD)
- [ ] Especificación en Visual Paradigm con *Project Management* cumplimentado.
- [ ] Implementación multicapa sin acoplamiento entre módulos de negocio.
- [ ] Registro síncrono de auditoría en cada lectura del historial (RN-07).
- [ ] Pruebas unitarias JUnit 5 + Mockito superando 80% de cobertura (`mvn test`).
- [ ] Pull Request abierta contra `develop`, revisada y mergeada.

## ⏱️ Estimación de Esfuerzo (Horas)
- **Estimación SIN usar agente de IA:** 16 horas
- **Estimación CON agente de IA (AI4SE):** 5 horas
- **Horas reales dedicadas (al cerrar el issue):** [Pendiente]
- **Desviación / Reflexión crítica:** [Pendiente al cierre]
```

##### 3) `CU-04: Comunicar incidencias y encuestas de satisfacción (modulo-notificaciones-calidad v1.0.0)`
- **Assignee:** `marcoss66` · **Labels:** `caso-de-uso`, `pud`, `modulo-4`, `prioridad:media`, `fase:construccion` · **Milestone:** `v1.0.0`
```markdown
## 📌 Identificación del Caso de Uso e Iteración
- **Identificador:** CU-04
- **Requisito Funcional asociado:** RF-04
- **Módulo Maven:** `modulo-notificaciones-calidad`
- **Versión SemVer objetivo:** `v1.0.0`
- **Fase PUD:** Construcción
- **Iteración:** Iteración 20
- **Acta de reunión asociada:** [Acta nº 1](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Acta-n%C2%BA1)
- **Responsable:** @marcoss66

## 🎯 Objetivos y Disciplinas RADIT Involucradas
- [x] **R - Requisitos:** Registro y consulta de incidencias asistenciales y encuestas de satisfacción del paciente.
- [x] **A - Análisis:** Validación de puntuaciones/categorías (`TipoIncidencia`) y trazabilidad con citas/usuarios.
- [x] **D - Diseño:** Extensión de capas MVC (persistencia JPA/memoria, dominio `NotificacionesCalidadService` y endpoint REST en `NotificacionController`).
- [ ] **I - Implementación:** Implementar `registrarIncidenciaOEncuesta(IncidenciaDTO)` en `NotificacionesCalidadService`.
- [ ] **T - Testing (Pruebas):** Pruebas unitarias JUnit 5, MockMvc y verificación JaCoCo ≥ 80%.

## 🔌 Contratos e Interfaces Involucrados
- **Interfaces implementadas:** `es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService`
- **Interfaces consumidas (inyección con Mocks):** Repositorio de incidencias/encuestas del módulo
- **DTOs utilizados:** `IncidenciaDTO`, `TipoIncidencia`
- **Reglas de negocio aplicadas:** RN-05, RNF-08, RNF-09, RNF-10

## ✅ Criterios de Aceptación (Definition of Done - DoD)
- [ ] Caso de uso documentado en Visual Paradigm (*Project Management* completo).
- [ ] Lógica de dominio, persistencia y controlador REST implementados sin acoplamiento a otros módulos.
- [ ] Pruebas unitarias e integración pasando (`mvn test`) con JaCoCo ≥ 80%.
- [ ] Pull Request revisada y mergeada en `develop`.

## ⏱️ Estimación de Esfuerzo (Horas)
- **Estimación SIN usar agente de IA:** 14 horas
- **Estimación CON agente de IA (AI4SE):** 4 horas
- **Horas reales dedicadas (al cerrar el issue):** [Pendiente]
- **Desviación / Reflexión crítica:** [Pendiente al cierre]
```

##### 4) `CU-20: Gestionar integración con sistemas externos SSO/HCE/PACS (modulo-usuarios-seguridad v1.0.0)`
- **Assignee:** `carldm011` · **Labels:** `caso-de-uso`, `pud`, `modulo-5`, `prioridad:media`, `fase:construccion` · **Milestone:** `v1.0.0`
```markdown
## 📌 Identificación del Caso de Uso e Iteración
- **Identificador:** CU-20
- **Requisito Funcional asociado:** RF-20
- **Módulo Maven:** `modulo-usuarios-seguridad`
- **Versión SemVer objetivo:** `v1.0.0`
- **Fase PUD:** Construcción
- **Iteración:** Iteración 21
- **Acta de reunión asociada:** [Acta nº 1](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Acta-n%C2%BA1)
- **Responsable:** @carldm011

## 🎯 Objetivos y Disciplinas RADIT Involucradas
- [x] **R - Requisitos:** Gestión, supervisión de estado y adaptadores para conectores hospitalarios externos (SSO corporativo, HCE, RIS/PACS, SisAdmision).
- [x] **A - Análisis:** Contratos de puertos (`ISsoClient`, `IHceClient`, `IPacsClient`, `ISisAdmisionClient`), tolerancia a fallos (RNF-07) y auditoría (RN-07).
- [x] **D - Diseño:** Patrón Puertos y Adaptadores en `modulo-usuarios-seguridad` para perfil `ADMIN_SISTEMA` (`SUPERVISAR_CONECTORES`).
- [ ] **I - Implementación:** Completar adaptadores simulados/conectores y servicio/controlador de supervisión e integración HCE/SSO/PACS/SisAdmision.
- [ ] **T - Testing (Pruebas):** Tests unitarios JUnit 5 + Mockito (≥ 80% cobertura + JaCoCo).

## 🔌 Contratos e Interfaces Involucrados
- **Interfaces implementadas:** `IUsuariosSeguridadService` (completar parte de integración) / contrato de supervisión de conectores
- **Interfaces consumidas (inyección con Mocks):** `ISsoClient`, `IHceClient`, `IPacsClient`, `ISisAdmisionClient`, `IAuditoriaService`
- **DTOs utilizados:** `UsuarioDTO`, `PacienteDTO`, `InformeRadiologicoDTO`
- **Reglas de negocio aplicadas:** RN-07, RNF-03, RNF-04, RNF-07, RNF-09, RNF-10

## ✅ Criterios de Aceptación (Definition of Done - DoD)
- [ ] Especificación documentada en Visual Paradigm (*Project Management* completo).
- [ ] Adaptadores/supervisión de conectores implementados cumpliendo RNF-03 y RNF-09.
- [ ] Tests unitarios con Mockito verificando respuestas válidas y tolerancia a fallos (≥ 80% cobertura).
- [ ] Pull Request abierta contra `develop` (sustituyendo la rama obsoleta `feature/CU-20-gestionar-integracion-sistemas`), revisada y mergeada.

## ⏱️ Estimación de Esfuerzo (Horas)
- **Estimación SIN usar agente de IA:** 20 horas
- **Estimación CON agente de IA (AI4SE):** 6 horas
- **Horas reales dedicadas (al cerrar el issue):** [Pendiente]
- **Desviación / Reflexión crítica:** [Pendiente al cierre]
```

##### 5) `CU-21: Generar estadísticas globales y cuadros de mando (modulo-analitica-estadisticas v1.0.0)`
- **Assignee:** `javiglr` · **Labels:** `caso-de-uso`, `pud`, `modulo-7`, `prioridad:media`, `fase:construccion` · **Milestone:** `v1.0.0`
```markdown
## 📌 Identificación del Caso de Uso e Iteración
- **Identificador:** CU-21
- **Requisito Funcional asociado:** RF-21
- **Módulo Maven:** `modulo-analitica-estadisticas`
- **Versión SemVer objetivo:** `v1.0.0`
- **Fase PUD:** Construcción
- **Iteración:** Iteración 24
- **Acta de reunión asociada:** [Acta nº 1](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Acta-n%C2%BA1)
- **Responsable:** @javiglr

## 🎯 Objetivos y Disciplinas RADIT Involucradas
- [x] **R - Requisitos:** Consolidación del cuadro de mando global para Dirección y `ADMIN_SISTEMA`.
- [x] **A - Análisis:** Agregación ponderada de métricas operativas globales (`totalSolicitudes`, ocupación, cancelaciones, espera).
- [x] **D - Diseño:** Capas MVC en `modulo-analitica-estadisticas` y exposición en `SescamBackendGateway`.
- [x] **I - Implementación:** `AnaliticaEstadisticasServiceImpl.generarCuadroMandoGlobal` y `AnaliticaEstadisticasController` (ya incluidos en PR #36).
- [ ] **T - Testing (Pruebas):** Verificar cobertura JaCoCo ≥ 80% en `backend/modulo-analitica-estadisticas/pom.xml`.

## 🔌 Contratos e Interfaces Involucrados
- **Interfaces implementadas:** `es.uclm.esi.iso2.sescam.common.interfaces.IAnaliticaEstadisticasService`
- **Interfaces consumidas (inyección con Mocks):** `ICatalogoConfiguracionService`, `IEstadisticasRepositorio`
- **DTOs utilizados:** `EstadisticaOperativaDTO`, `SolicitudPruebaDTO`
- **Reglas de negocio aplicadas:** RNF-01, RNF-09, RNF-10

## ✅ Criterios de Aceptación (Definition of Done - DoD)
- [ ] Caso de uso documentado en Visual Paradigm (*Project Management* completo).
- [x] Lógica implementada en `dominio`, `persistencia` y `presentacion` sin acoplamiento cruzado.
- [x] Pruebas unitarias pasando en `AnaliticaEstadisticasServiceImplTest` y `AnaliticaEstadisticasControllerTest` (PR #36).
- [ ] `jacoco-maven-plugin` (≥ 80%) añadido en `pom.xml` del módulo y verificado.

## ⏱️ Estimación de Esfuerzo (Horas)
- **Estimación SIN usar agente de IA:** 16 horas
- **Estimación CON agente de IA (AI4SE):** 5 horas
- **Horas reales dedicadas (al cerrar el issue):** [Completado parcialmente en PR #36; pendiente verificación JaCoCo/VP]
- **Desviación / Reflexión crítica:** [Pendiente al cierre]
```

##### 6–11) Issues Transversales de Arquitectura y Cierre (Iteración 0 e Iteración N)
Cada una se creará con la misma plantilla oficial adaptada (Objetivos RADIT, Contratos/Artefactos, Criterios DoD y Estimación de horas con/sin IA):
- **It. 0 (`Arquitectura Base y Reestructuración Cliente-Servidor v0.1.0`):** Assignee `@jorgeeprado` | Labels: `arquitectura`, `pud`, `modulo-common`, `frontend`, `prioridad:alta`, `fase:inicio` | Milestone: `v0.1.0` | Est. 80h sin IA / 40h con IA (cerrada al instante trazando PR #19 y PR #58 / D-032).
- **It. N.1 (`Integración E2E Cliente-Servidor y Gateway v1.0.0`):** Assignee `@jorgeeprado` | Labels: `arquitectura`, `pud`, `frontend`, `modulo-common`, `prioridad:alta`, `fase:transicion` | Milestone: `v1.0.0` | Est. 30h sin IA / 10h con IA (alinear `SescamBackendGateway` con todas las interfaces segregadas de Módulo 1, Módulo 2, Módulo 3, Módulo 5 y Módulo 6 + ensamblado E2E).
- **It. N.2 (`Testing T4/T5, Cobertura JaCoCo >= 80% global y CI v1.0.0`):** Assignee `@jorgeeprado` | Labels: `testing-mantenimiento`, `pud`, `prioridad:alta`, `fase:transicion` | Milestone: `v1.0.0` | Est. 28h sin IA / 9h con IA (añadir JaCoCo ≥80% a los 5 módulos restantes, tests de integración E2E con Mockito y workflow `.github/workflows/maven.yml`).
- **It. N.3 (`Modelado Visual Paradigm .vpp y exportación UML/RADIT v1.0.0`):** Assignee `@jorgeeprado` | Labels: `documentacion`, `pud`, `prioridad:alta`, `fase:transicion` | Milestone: `v1.0.0` | Est. 36h sin IA / 14h con IA (subir `.vpp` maestro, rellenar *Project Management* de los 24 CUs y exportar diagramas a la Wiki).
- **It. N.4 (`Manual de Usuario e Imputación de Horas del equipo v1.0.0`):** Assignee `@jorgeeprado` | Labels: `documentacion`, `pud`, `prioridad:alta`, `fase:transicion` | Milestone: `v1.0.0` | Est. 24h sin IA / 8h con IA (manual por los 4 roles y hojas de horas reales vs estimadas).
- **It. N.5 (`Liberación SemVer v0.1.0-v1.0.0 y merge release a main`):** Assignee `@jorgeeprado` | Labels: `arquitectura`, `documentacion`, `pud`, `prioridad:alta`, `fase:transicion` | Milestone: `v1.0.0` | Est. 12h sin IA / 4h con IA (actualizar versiones en los 11 `pom.xml`, crear `release/v1.0.0`, tags SemVer y PR validada a `main`).

### Paso 2.6 — GitHub Project (Kanban)
- Una vez otorgado el scope `project` al token (`gh auth refresh -s project`), localizar o crear el Project v2 del repositorio y sincronizar todas las issues en 5 columnas (`Backlog`, `Ready`, `In Progress`, `In Review`, `Done`) según su estado real.

### Paso 2.7 — Actuaciones en la Wiki
1. Renombrar/eliminar `🌐-Cómo-llevar-el-proyecto-"A-Gran-Escala"-sin-agobiarse-(Las-5-Reglas-de-Oro).md` quitando las comillas `"` (p. ej. `Guia-Buenas-Practicas-y-Flujo-Git.md` con tono profesional o eliminarla si es borrador interno — **confirmar**).
2. Reescribir `Home.md` como guía de lectura limpia sin `[cite: 2]`, sin links a `3B1.01`, sin links rotos y enlazando a todas las secciones reales.
3. Redactar/completar `Equipo-y-roles.md`, `Planificación.md`, `Decisiones.md`, `Requisitos-y-casos-de-uso.md` (tabla trazable de los 24 CUs + código + issues + PRs), `Gestión-de-Configuración.md` (convertida a Markdown limpio, corrigiendo "7 personas", arquitectura `common`/`backend`/`frontend` y SemVer alineado con `PLAN.md`), `Actas-de-reuniones.md` (índice actualizado con borradores de actas faltantes para revisar fechas con el equipo) y `Autoevaluación-y-experiencia.md` (plantilla con 7 bloques nominales listos).

### Paso 2.8 — Ajustes Menores de Documentación en el Repositorio (Sin tocar Java de negocio)
- Limpiar `.github/ISSUE_TEMPLATE/tarea_radit.md` (quitar los 6 `[cite: 2]` y añadir etiquetas válidas).
- Verificar `.github/ISSUE_TEMPLATE/caso-de-uso.md` (las etiquetas `caso-de-uso` y `pud` quedarán válidas al crearlas).
- Actualizar referencias `3B1.01` -> `3B2.02` (si se confirma) en `README.md`, `CONTEXT.md`, `DECISIONS.md`, `PLAN.md` y enlaces a la Wiki.
- Eliminar ficheros residuales `.github/ISSUE_TEMPLATE/DECISIONS.md` y `.github/ISSUE_TEMPLATE/pom.xml` de `main` cuando se realice la liberación formal vía PR.

---

## 7. Preguntas de Confirmación Requeridas Antes de Pasar a Fase 2

1. **Identificador oficial del grupo:** El repositorio se llama `2026-ISO2-3B2.02`, pero todos los documentos y el directorio local dicen `3B1.01`. ¿Confirmas que el grupo oficial actual es **`3B2.02`** y deseas actualizar todas las referencias (`README.md`, `CONTEXT.md`, `DECISIONS.md`, `PLAN.md`, `pom.xml` y Wiki) a `3B2.02`?
2. **Cuenta de la profesora de prácticas:** El usuario `CarmenOrmeno` aparece como colaborador con permiso `write`. ¿Es ella la profesora de prácticas obligatoria o falta algún otro usuario docente?
3. **Permiso `project` para el Kanban:** El token actual de `gh` no incluye el scope `read:project`/`project`. ¿Ejecutarás `gh auth refresh -s project` antes de la Fase 2, o prefieres que omita la sincronización automática del Project si no se concede el scope?
4. **Resolución de PR #59 (`CU-07`) y `CU-17`/`CU-20`:** ¿Confirmas que **no toque código Java ni resuelva el conflicto de la PR #59** (dejándolo íntegramente al agente paralelo del IDE usando este `DIAGNOSTICO_SESCAM.md`), y que yo gestione únicamente Issues, Labels, Milestones, Wiki y documentación Markdown?
5. **Documento de Wiki con comillas (`Las-5-Reglas-de-Oro`):** ¿Prefieres que lo renombre a `Guia-Buenas-Practicas-y-Flujo-Git.md` con tono técnico/académico formal o que lo elimine de la Wiki?
6. **Fechas de Actas faltantes:** Desde el `04/11/2026` (Acta nº 2) hay hitos reales verificables en Git: entrega Bloque 1 (`13/11`), oleadas 2-3 (`10-18/11`), reestructuración Cliente-Servidor (`22/11`) y cierre PRs #60/#61 (`27-29/11`). ¿Te parece bien que genere borradores trazables de `Acta-nº3.md` a `Acta-nº6.md` con las fechas reales de commits/PRs para que luego reviséis asistentes?
7. **Issue #6 (`CU-17`) y nuevo Issue `CU-21`:** ¿Confirmas mantener `#6` abierta hasta alinear `CatalogoServiceImpl` con `ICatalogoConfiguracionService`, y crear el Issue de `CU-21` (cerrándolo tras añadir JaCoCo al Módulo 7 o dejándolo abierto para la verificación de cobertura)?


---

## 8. Registro Final de Ejecución de la Fase 2 (Completada el 29/11/2026)

> **Estado:** **FASE 2 COMPLETADA** (gestión GitHub, documentación Markdown y Wiki completa).  
> **Rama `origin/develop` actual:** `c494e9a` (sincronizada con `develop` local tras el merge de la PR #73).  
> **Nota para el agente paralelo del IDE:** No se ha modificado ningún archivo Java ni `pom.xml`, ni se ha tocado la PR #59 (`CU-07`).

### 8.1. Etiquetas (21) y Milestones (5) Creados
- **Etiquetas creadas:**
  - Prioridad: `prioridad:alta`, `prioridad:media`, `prioridad:baja`
  - Módulos: `modulo-common`, `modulo-1`, `modulo-2`, `modulo-3`, `modulo-4`, `modulo-5`, `modulo-6`, `modulo-7`, `frontend`
  - Tipo/Metodología: `caso-de-uso`, `pud`, `testing-mantenimiento`, `documentacion`, `arquitectura`
  - Fases PUD: `fase:inicio`, `fase:elaboracion`, `fase:construccion`, `fase:transicion`
- **Milestones creados:**
  - `#1` `v0.1.0 - Hito 0: Inicio y Arquitectura Base` (`2026-10-28`)
  - `#2` `v0.2.0 - Hito 1: Cimientos Maestros (Oleada 1)` (`2026-11-04`)
  - `#3` `v0.3.0 - Hito 2: Core Prescripción y Citas (Oleada 2)` (`2026-11-13`)
  - `#4` `v0.4.0 - Hito 3: Ejecución, DICOM e Informes (Oleada 3)` (`2026-11-27`)
  - `#5` `v1.0.0 - Hito Final: Valor Añadido, Analítica y Cierre` (`2026-12-15`)

### 8.2. Resumen de Issues Regularizadas y Nuevas (Total: 33 — 21 Cerradas, 12 Abiertas)

#### Issues Cerradas con Trazabilidad Completa (21)
- **Cerradas ahora con comentario a PR/commit:** `#8` (`CU-14` -> PR #39), `#14` (`CU-16` -> PR #37, ya cerrada y enriquecida), `#21` (`CU-05` -> PR #60), `#25` (`CU-10` -> PR #24, enlace Wiki corregido), `#40` (`CU-15` -> PR #41, título limpiado), `#67` (`It. 0` creada y cerrada -> PR #19 y PR #58).
- **Previamente cerradas y regularizadas (assignees, labels, milestone y limpieza):** `#7` (`CU-18`, sin `[cite:]`), `#9` (`CU-12`), `#10` (`CU-06`, `@Neesii`), `#11` (`CU-22`), `#13` (`CU-24`, comentario trazando PR #61 `dcc0cdf`), `#15` (`CU-11`), `#26` (`CU-02.1`), `#27` (`CU-02.2`), `#42` (`CU-13`), `#48` (`CU-23`, `@PabloSanchezOr`, `@pedrodlafuente`), `#49` (`CU-08`), `#50` (`CU-01`), `#51` y `#52` (`@jorgeeprado`/`@PabloSanchezOr`), `#56` (`CU-19`, `@carldm011`, título normalizado).

#### Issues Abiertas Activas (12 — Hoja de Ruta para el IDE y el Equipo)
| Issue # | Título / Alcance | Responsable(s) | Milestone | Acción Técnica Pendiente (IDE / Equipo) |
| :-: | :--- | :--- | :---: | :--- |
| **#6** | `CU-17: Configurar catálogo de pruebas y parámetros` | `@pedrodlafuente`, `@PabloSanchezOr` | `v0.2.0` | Alinear `CatalogoServiceImpl` a `ICatalogoConfiguracionService` (`PruebaCatalogoDTO`), capas `persistencia`/`presentacion` y JaCoCo ≥80% |
| **#20** | `CU-07: Prescribir seguimiento periódico` | `@Neesii` | `v0.3.0` | Resolver conflictos de **PR #59** contra `develop` (`PR #60`) manteniendo tests y JaCoCo ≥80% |
| **#62** | `CU-09: Crear/consultar informes clínicos y visor DICOM` | `@jorgeeprado` | `v0.4.0` | Implementar en `RealizacionInformesService` + auditoría `CU-19` + disparo `<<extend>>` a `CU-24` (D-033) |
| **#63** | `CU-03: Consultar historial de pruebas realizadas` | `@jorgeeprado` | `v0.4.0` | Implementar `consultarHistorialPruebas` + auditoría `CU-19` |
| **#64** | `CU-04: Comunicar incidencias y encuestas de satisfacción` | `@marcoss66` | `v1.0.0` | Implementar `registrarIncidenciaOEncuesta` + controlador REST + tests |
| **#65** | `CU-20: Gestionar integración externa (SSO/HCE/PACS)` | `@carldm011` | `v1.0.0` | Implementar supervisión de conectores (`SUPERVISAR_CONECTORES`), adaptadores e integración `IHceClient` (ignorar rama vacía antigua) |
| **#66** | `CU-21: Generar estadísticas globales y cuadros de mando` | `@javiglr` | `v1.0.0` | Código ya en PR #36; añadir `jacoco-maven-plugin` (≥80%) a Módulo 7 y validar VP para cerrar |
| **#68** | `It. N.1: Integración E2E Cliente-Servidor y Gateway` | `@jorgeeprado` | `v1.0.0` | Cablear `SescamBackendGateway` con interfaces segregadas y tests E2E |
| **#69** | `It. N.2: Testing T4/T5, JaCoCo >= 80% global y CI` | `@jorgeeprado` | `v1.0.0` | Añadir JaCoCo ≥80% a Módulos 3, 5, 6, 7 y `frontend`; crear `.github/workflows/maven.yml` |
| **#70** | `It. N.3: Modelado Visual Paradigm (.vpp) y UML/RADIT` | Los 7 integrantes | `v1.0.0` | Subir `.vpp` maestro, completar *Project Management* de los 24 CUs y exportar diagramas |
| **#71** | `It. N.4: Manual de Usuario e Imputación de Horas` | Los 7 integrantes | `v1.0.0` | Redactar Manual por roles, imputación de horas y autoevaluación en Wiki |
| **#72** | `It. N.5: Liberación SemVer (v0.1.0-v1.0.0) y merge a main` | `@jorgeeprado` | `v1.0.0` | Actualizar `<version>` en los 11 `pom.xml`, crear `release/v1.0.0` y PR hacia `main` |

### 8.3. Documentación del Repositorio Actualizada (`PR #73` mergeada en `origin/develop` `c494e9a`)
- `README.md`, `CONTEXT.md`, `DECISIONS.md`, `PLAN.md`: grupo actualizado `3B1.01` → `3B2.02` y enlace Wiki corregido (`README.md` actualizado también a `D-001..33`).
- `.github/ISSUE_TEMPLATE/tarea_radit.md`: eliminadas las 6 marcas `[cite: 2]` y añadida la etiqueta `pud`.

### 8.4. Wiki Completa Publicada (`2026-ISO2-3B2.02.wiki.git`, commit `214026e`)
- **15 páginas verificadas** (clonación limpia comprobada en Windows sin errores de rutas):
  - `Home.md` (guía de lectura limpia sin `[cite: 2]`, enlaces `develop` y `3B2.02`), `Equipo-y-roles.md`, `Planificación.md`, `Requisitos-y-casos-de-uso.md` (matriz trazable de 24 CUs + It. 0/N), `Decisiones.md` (`D-001`..`D-033`), `Gestión-de-Configuración.md` (Markdown limpio, 7 integrantes, SemVer alineado), `Actas-de-reuniones.md`, `Acta-nº1.md`, `Acta-nº2.md`, borradores `Acta-nº3.md` (`13/11`), `Acta-nº4.md` (`18/11`), `Acta-nº5.md` (`22/11`), `Acta-nº6.md` (`29/11`), `Autoevaluación-y-experiencia.md` (7 bloques nominales) y `Guia-Buenas-Practicas-y-Flujo-Git.md` (renombrada desde el archivo con comillas `"` que rompía Windows).

### 8.5. Sincronización Manual Recomendada para el Tablero Kanban (GitHub Projects v2)
El token CLI actual no dispone del scope `read:project` / `project`. En la interfaz web del proyecto Kanban de GitHub, organiza las tarjetas así:
- **Done (21):** `#7, #8, #9, #10, #11, #13, #14, #15, #21, #25, #26, #27, #40, #42, #48, #49, #50, #51, #52, #56, #67`
- **In Review (1):** `#20` (`CU-07` — PR #59 abierta pendiente de resolver conflictos)
- **In Progress (2):** `#6` (`CU-17` — pendiente de alinear contrato) y `#66` (`CU-21` — código en `develop`, pendiente JaCoCo/VP)
- **Ready (4):** `#62` (`CU-09`), `#63` (`CU-03`), `#64` (`CU-04`), `#65` (`CU-20`)
- **Backlog / Iteración N (5):** `#68`, `#69`, `#70`, `#71`, `#72`
