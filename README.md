# Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica (SESCAM)

[![Build con Maven](https://github.com/jorgeeprado/2026-ISO2-3B2.02/actions/workflows/maven.yml/badge.svg?branch=develop)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/actions/workflows/maven.yml)
[![Java](https://img.shields.io/badge/Java-17%20LTS-orange.svg)](pom.xml)
[![Maven](https://img.shields.io/badge/Build-Maven%203.8%2B-blue.svg)](pom.xml)
[![JaCoCo](https://img.shields.io/badge/JaCoCo-Coverage%20%E2%89%A5%2080%25-brightgreen.svg)](.github/workflows/maven.yml)
[![Architecture](https://img.shields.io/badge/Architecture-Client--Server%20SOLID-green.svg)](CONTEXT.md)
[![Methodology](https://img.shields.io/badge/Methodology-PUD%20%7C%20SDD-purple.svg)](PLAN.md)

Proyecto de curso de **Ingeniería del Software II (Curso 2026/27)**  
Grado en Ingeniería Informática — **Escuela Superior de Informática (UCLM, Ciudad Real)** · **Grupo 3B2.02**

> **Accesos rápidos:** [📚 Wiki del Proyecto](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki) · [🚀 Entregables Clave (Excel, VPP y PDFs)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Entregables-Clave-Excel-VPP-PDFs) · [📝 Especificación de los 24 CU (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso) · [📦 Entregas y Evidencias (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Entregas-y-Evidencias) · [📐 Diagramas UML (`docs/diagramas/`)](docs/diagramas/README.md) · [📁 Entregas PDF (`docs/entregas/`)](docs/entregas/README.md) · [🖼️ Galería (`docs/imagenes/`)](docs/imagenes/README.md) · [📋 Tablero Kanban](https://github.com/users/jorgeeprado/projects/1/views/1) · [🧪 Parte Testing — Entrega 2 (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing)

---

## 📊 Estado del proyecto (12/12/2026)

- **Casos de uso:** los `24` están implementados, probados e integrados en `develop`. Su especificación (actores, precondiciones, flujo principal, flujos alternativos y postcondiciones) está en la wiki, en [Especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso), y en la descripción de cada caso de uso de `SESCAM.vpp`.
- **Build y pruebas:** `12` artefactos Maven: en `main` (`v1.0.0`, `PR #133`) fijados en `1.0.0` con **`650` tests**; en `develop`, padre y `modulo-notificaciones-calidad` en **`1.1.0-SNAPSHOT`** (`PR #136` RBAC M4, **`655` tests**) y los módulos de negocio restantes en **`1.0.1-SNAPSHOT`** (`D-063`, `PR #137`), alcanzando **`814` tests** al integrar `PR #138` (`+159` casos parametrizados `@CsvSource`). Cumple JaCoCo (≥ 80 %) en los 7 módulos backend y en `frontend`.

  | Módulo | Tests | Módulo | Tests |
  | :--- | ---: | :--- | ---: |
  | `modulo-common-interfaces` | 3 | `modulo-usuarios-seguridad` (M5) | 126 |
  | `modulo-citas-agendas` (M1) | 156 | `modulo-catalogo-configuracion` (M6) | 39 |
  | `modulo-prescripcion-seguimiento` (M2) | 62 | `modulo-analitica-estadisticas` (M7) | 30 |
  | `modulo-realizacion-informes-dicom` (M3) | 75 | `frontend` | 16 |
  | `modulo-notificaciones-calidad` (M4) | 139 | `integracion-e2e` | 4 |

- **Portal Web clínico HIS/RIS (`http://127.0.0.1:8080`):** interfaz web renovada en `frontend/src/main/resources/portal/` (`index.html`, `portal.css`, `portal.js` y activos en `/assets/img/`) con banda fija de paciente activo (`PAC-1`, `PAC-2` y consulta de censo `CIP-CENSO-7788`), flujo completo de consentimientos `RN-04`, visor DICOM TAC/RX con ajuste W/L y zoom, guardarraíl `X-Portal-Rol` (`D-060`) y orden cronológico determinista de firmas en M3 (`D-059`).
- **Modelado:** `115` diagramas en `SESCAM.vpp` (Visual Paradigm 18.1, Teamwork): el maestro de casos de uso, 4 diagramas por cada caso de uso (casos de uso, análisis BCE, diseño MVC y secuencia), 11 de diseño y 7 máquinas de estados. Todos los `.png` de [`docs/diagramas/`](docs/diagramas/README.md) son exportaciones de VP.
- **Versiones:** `main` (rama por defecto, `D-062`) publicada en **`v1.0.0`** (`12` artefactos en `1.0.0` vía `PR #133`, consolidando [`v0.4.0`](https://github.com/jorgeeprado/2026-ISO2-3B2.02/releases/tag/v0.4.0) y [#72](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/72)); `develop` avanza en `-SNAPSHOT` modular (`D-063`: padre y M4 en `1.1.0-SNAPSHOT`, resto en `1.0.1-SNAPSHOT`), con trazabilidad de inicio real, horas reales (`D-064`) y `Acta nº 18` (`14/12/2026`). Entrega final: `15/12/2026`.
- **Entrega 2 (Testing):** memoria única en PDF (`52` páginas, lista para subir a Moodle), ZIP completo y PDF de cada problema en [`docs/entregas/entrega-2/`](docs/entregas/entrega-2/README.md) y [Parte Testing](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing), más PRs `hotfix -> main` en P1 (`#5`), P2 (`#9`) y P3 (`#8`) con informes Surefire/JaCoCo y CSV en `docs/paso2/`.
- **Cierre actual (`14/12–15/12`):** ✅ **`7 / 7`** imputaciones reales (`240,5 h`), notas individuales y valoración grupal (`9 / 10`) cerradas en `#71` (`PR #132`), liberación `v1.0.0` consolidada en `main` (`#72` cerrada) y **`46 / 46` issues cerradas** (`#76`–`#79` cerradas). En revisión tras la retroalimentación de Carmen (`14/12/2026`): `PR #137` (`D-063`, `D-064`) y `PR #138` (`+159` pruebas parametrizadas); queda únicamente fusionar ambas PR en `develop`, cerrar las PR `hotfix -> main` en Testing (`P1 #5`, `P2 #9`, `P3 #8`), subir el PDF único a Moodle y enviar el correo de entrega el `15/12`. El detalle está en [`DIAGNOSTICO_SESCAM.md`](DIAGNOSTICO_SESCAM.md) §0.

---

## 👥 Equipo de Trabajo y Reparto de Módulos

| Integrante | Rol en Equipo | Módulo Asignado | Casos de Uso |
| :--- | :--- | :--- | :--- |
| **Jorge Prado Novillo** | **Coordinador (SCMP / PRs / SemVer) y Desarrollador** | [`modulo-realizacion-informes-dicom`](backend/modulo-realizacion-informes-dicom) (Módulo 3) | `CU-03`, `CU-09`, `CU-10`, `CU-22` |
| **Javier Gómez-Lobo Ramírez** | Desarrollador | [`modulo-analitica-estadisticas`](backend/modulo-analitica-estadisticas) (Módulo 7) | `CU-11`, `CU-16`, `CU-21` |
| **Carlos de la Dueña Marques** | Desarrollador | [`modulo-usuarios-seguridad`](backend/modulo-usuarios-seguridad) (Módulo 5) | `CU-12`, `CU-18`, `CU-19`, `CU-20` |
| **Pablo Sánchez Orozco** | Desarrollador | [`modulo-citas-agendas`](backend/modulo-citas-agendas) (M1) y [`modulo-catalogo-configuracion`](backend/modulo-catalogo-configuracion) (M6) | `CU-01`, `CU-08`, `CU-13`, `CU-14`, `CU-15`, `CU-23`, `CU-17` |
| **Pedro de la Fuente Pintado** | Desarrollador | [`modulo-citas-agendas`](backend/modulo-citas-agendas) (M1) y [`modulo-catalogo-configuracion`](backend/modulo-catalogo-configuracion) (M6) | `CU-01`, `CU-08`, `CU-13`, `CU-14`, `CU-15`, `CU-23`, `CU-17` |
| **Inés Ballesteros Ontalba** | Desarrolladora | [`modulo-prescripcion-seguimiento`](backend/modulo-prescripcion-seguimiento) (Módulo 2) | `CU-05`, `CU-06`, `CU-07` |
| **Marcos Díaz-Pavón Romero** | Desarrollador | [`modulo-notificaciones-calidad`](backend/modulo-notificaciones-calidad) (Módulo 4) | `CU-02`, `CU-04`, `CU-24` |

---

## 🏛️ Estructura del Repositorio (Código Java separado de Documentación)

El código fuente sigue estrictamente la **arquitectura Cliente-Servidor (RNF-11)** en módulos Maven desacoplados, mientras que todo el modelado UML, entregas PDF y capturas visuales se organizan de forma independiente bajo [`docs/`](docs/README.md):

```text
2026-ISO2-3B2.02/
├── pom.xml                                <-- Reactor Maven multimódulo (Java 17 LTS, JUnit 5, JaCoCo ≥ 80%)
├── .github/workflows/maven.yml            <-- CI GitHub Actions ("Build con Maven": mvn -B verify en PRs)
├── AGENTS.md                              <-- Reglas de contexto y calidad para agentes de IA (D-037, D-058)
├── CONTEXT.md                             <-- Reglas de negocio (RN-01..08) y RNF ISO/IEC 25010 (RNF-01..11)
├── DECISIONS.md                           <-- Registro ADR (D-001..D-058) y Prompt Maestro SDD
├── PLAN.md                                <-- Planificación PUD, estimación económica, Fin Previsto/Real e hitos SemVer
├── docs/imputaciones-horas-3B2.02.xlsx    <-- Hoja de imputaciones de horas, fechas y versiones (#71) (+ .csv)
├── DIAGNOSTICO_SESCAM.md                  <-- Auditoría técnica integral SCMP y trazabilidad
│
├── modulo-common-interfaces/              <-- CONTRATOS COMPARTIDOS (DTOs, Enums, Puertos e Interfaces)
├── backend/                               <-- SERVIDOR (7 módulos de negocio MVC independientes)
│   ├── modulo-citas-agendas/                  <-- M1: Citas, Agendas y Lista de Espera
│   ├── modulo-prescripcion-seguimiento/       <-- M2: Prescripción y Seguimiento Periódico
│   ├── modulo-realizacion-informes-dicom/     <-- M3: Consentimiento, Realización, Informes y Visor DICOM
│   ├── modulo-notificaciones-calidad/         <-- M4: Notificaciones, Incidencias y Alertas Críticas
│   ├── modulo-usuarios-seguridad/             <-- M5: Usuarios, RBAC, Auditoría e Integración
│   ├── modulo-catalogo-configuracion/         <-- M6: Catálogo de Pruebas y Parámetros
│   └── modulo-analitica-estadisticas/         <-- M7: Analítica Operativa y Cuadros de Mando
├── frontend/                              <-- CLIENTE (Gateway desacoplado y Portal Web HTTP sobre contratos comunes)
├── integracion-e2e/                       <-- COMPOSICIÓN E2E (ensamblado Cliente-Servidor, demostrador web y pruebas E2E)
│
└── docs/                                  <-- DOCUMENTACIÓN, MODELADO Y EVIDENCIAS (separado del código)
    ├── diagramas/                             <-- Modelado UML: SESCAM.vpp (115 diagramas) + .puml + .png exportados de VP
    │   ├── SESCAM.vpp                         <-- Proyecto de Visual Paradigm 18.1 (copia del último Team > Commit)
    │   ├── 00-casos-uso/                      <-- Diagrama maestro de 24 CDUs y 8 actores
    │   ├── 01-diseno/                         <-- 11 diagramas globales y modulares sobre clases reales
    │   ├── 02-estados/                        <-- 7 máquinas de estados de dominio (EstadoCita..EstadoSolicitudCambio)
    │   ├── modulo-citas-agendas/              <-- 24 diagramas del Módulo 1 (CU-01, CU-08, CU-13, CU-14, CU-15, CU-23)
    │   ├── modulo-prescripcion-seguimiento/   <-- 12 diagramas del Módulo 2 (CU-05, CU-06, CU-07)
    │   ├── modulo-realizacion-informes-dicom/ <-- 16 diagramas del Módulo 3 (CU-03, CU-09, CU-10, CU-22)
    │   ├── modulo-notificaciones-calidad/     <-- 12 diagramas del Módulo 4 (CU-02, CU-04, CU-24)
    │   ├── modulo-usuarios-seguridad/         <-- 16 diagramas del Módulo 5 (CU-12, CU-18, CU-19, CU-20)
    │   ├── modulo-catalogo-configuracion/     <-- 4 diagramas del Módulo 6 (CU-17)
    │   └── modulo-analitica-estadisticas/     <-- 12 diagramas del Módulo 7 (CU-11, CU-16, CU-21)
    ├── entregas/                              <-- PDF de las entregas (entrega-1/ y entrega-2/) y memoria de la Entrega 2
    ├── manual/                                <-- Manual de usuario del Portal Web por perfil, con capturas
    ├── imagenes/                              <-- Capturas visuales del Portal Web, CI, Kanban y JaCoCo
    └── actas/                                 <-- Actas definitivas: coordinación (nº 1–8) y equipos de la Entrega 2 (nº 9–17)
```

> **Regla arquitectónica clave (`RNF-09`):** ningún módulo de negocio depende de clases concretas de otro módulo ni del cliente `frontend`. Toda comunicación intermodular pasa exclusivamente por interfaces y DTOs definidos en [`modulo-common-interfaces`](modulo-common-interfaces), permitiendo pruebas aisladas con Mockito (`RNF-10`) y arquitectura MVC en tres capas (`presentacion`, `dominio`, `persistencia`).

---

## 📐 Vistas Clave del Modelado UML (`Visual Paradigm 18.1` + PlantUML)

El proyecto maestro [`SESCAM.vpp`](docs/diagramas/SESCAM.vpp) (Visual Paradigm 18.1, Teamwork) contiene `115` diagramas: `59` de clases (24 de análisis BCE, 24 de diseño MVC y 11 de diseño), `25` de casos de uso, `24` de secuencia y `7` máquinas de estados. Sus fuentes `.puml` y sus imágenes `.png` están en [`docs/diagramas/`](docs/diagramas/README.md), y cada caso de uso lleva en VP su especificación textual y la pestaña *Project Management* completa (#70, #98–#104).

### Casos de Uso del Sistema (24 CDUs · 8 Actores · Herencia `RN-05`)

![Diagrama maestro de Casos de Uso SESCAM](docs/diagramas/00-casos-uso/casos-de-uso-sescam.png)

### Arquitectura Cliente-Servidor y Contratos (`modulo-common-interfaces`)

![Diagrama global de arquitectura Cliente-Servidor SESCAM](docs/diagramas/01-diseno/01-diseno-global-arquitectura.png)

<details>
<summary><strong>🔄 Ver ejemplos: máquinas de estados y diagramas por caso de uso (clic para desplegar)</strong></summary>

- **Máquinas de Estados ([`docs/diagramas/02-estados/`](docs/diagramas/02-estados/README.md)):** modela los `7` enums de estado reales (`EstadoCita`, `EstadoSolicitud`, `EstadoInforme`, `EstadoTurno`, `EstadoEntradaEspera`, `EstadoEnvio`, `EstadoSolicitudCambio`).
- **Diagramas por caso de uso:** cada uno de los `24` CU tiene 4 diagramas (casos de uso, clases de análisis `BCE`, clases de diseño `MVC` y secuencia) en la carpeta de su módulo, con un `README` que los enlaza. Abajo, como ejemplo, la secuencia de `CU-09` del Módulo 3.

#### Vista previa — Ciclo de vida de `EstadoInforme` (`CU-09` / `CU-03`)

![Máquina de estados de EstadoInforme](docs/diagramas/02-estados/03-estado-informe-radiologico.png)

#### Vista previa — Secuencia `CU-09`: Borrador, Visor DICOM, Firma, HCE Resiliente y Alerta Crítica `CU-24`

![Diagrama de secuencia de CU-09](docs/diagramas/modulo-realizacion-informes-dicom/cu09-secuencia-informe-visor-alerta.png)

</details>

---

## 📦 Entregas Oficiales y Evidencias Visuales (`docs/`)

| Carpeta | Propósito | Índice / Guía |
| :--- | :--- | :--- |
| **`docs/imputaciones-horas-3B2.02.xlsx`** | Hoja Excel oficial de horarios (`Inicio`, `Fin Previsto`, `Fin Real`), versiones e imputaciones (`#71`) + [`.csv`](docs/imputaciones-horas-3B2.02.csv) | [Entregables Clave (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Entregables-Clave-Excel-VPP-PDFs) |
| **`docs/entregas/entrega-1/`** | Entrega oficial `ET.01`: [`ISOFT2-26-27-ET.01-2026-ISO2-3B2.02.pdf`](docs/entregas/entrega-1/ISOFT2-26-27-ET.01-2026-ISO2-3B2.02.pdf) | [docs/entregas/entrega-1/README.md](docs/entregas/entrega-1/README.md) |
| **`docs/entregas/entrega-2/`** | Memoria única PDF ([`Testing.pdf`](docs/entregas/entrega-2/ISO2-2026-Grupo3B2.02-Testing.pdf), `52` págs. Moodle), [`.zip`](docs/entregas/entrega-2/ISO2-2026-Grupo3B2.02-Testing.zip) y PDFs [`P1`](docs/entregas/entrega-2/ISO2-2026-Grupo3B2.02-Testing-P1.pdf) · [`P2`](docs/entregas/entrega-2/ISO2-2026-Grupo3B2.02-Testing-P2.pdf) · [`P3`](docs/entregas/entrega-2/ISO2-2026-Grupo3B2.02-Testing-P3.pdf) | [docs/entregas/entrega-2/README.md](docs/entregas/entrega-2/README.md) |
| **`docs/manual/`** | Manual de usuario del Portal Web HIS/RIS por perfil, con `6` capturas renovadas el `12/12/2026` | [docs/manual/manual-usuario-sescam.md](docs/manual/manual-usuario-sescam.md) |
| **`docs/imagenes/`** | Evidencias visuales subidas (`CI`, `JaCoCo`, `Ruleset`, `Kanban`, `Visual Paradigm`, `Portal Web` actualizado el `12/12`) | [docs/imagenes/README.md](docs/imagenes/README.md) |
| **`docs/diagramas/`** | Proyecto completo [`SESCAM.vpp`](docs/diagramas/SESCAM.vpp) (`13,59 MB`, `115` diagramas) + fuentes `.puml` y `.png` | [docs/diagramas/README.md](docs/diagramas/README.md) |

<details>
<summary><strong>🖼️ Ver capturas de CI, Cobertura JaCoCo, Ruleset, Tablero Kanban y Portal Web (clic para desplegar)</strong></summary>

![CI GitHub Actions en verde](docs/imagenes/github-actions-ci-verde.png)

| Cobertura JaCoCo (Módulo 3) | Protección de ramas (`Ruleset`) |
| :---: | :---: |
| ![JaCoCo Módulo 3](docs/imagenes/jacoco-cobertura-resumen.png) | ![Ruleset GitHub](docs/imagenes/ruleset-ramas-protegidas.png) |

![Tablero Kanban GitHub Projects](docs/imagenes/tablero-kanban-github.png)

![Portal Web clínico HIS/RIS SESCAM con visor DICOM, informe crítico firmado y alerta al médico](docs/imagenes/portal-web-sescam.png)

</details>

---

## 🛠️ Compilación, Tests y Verificación Continua (`CI`)

El proyecto requiere **Java 17 LTS** y **Apache Maven 3.8+**. El workflow automático [`.github/workflows/maven.yml`](.github/workflows/maven.yml) (*Build con Maven*) ejecuta en cada `push` y `Pull Request` hacia `develop` y `main`:

```bash
# Compilación, ejecución completa de tests JUnit 5 y validación de umbrales JaCoCo (≥ 80 %)
mvn -B verify
```

Otros comandos útiles en local:

```bash
# Solo compilación del reactor multimódulo
mvn -B compile

# Generación de paquetes JAR y verificación sin prompts
mvn -B clean verify

# Suite E2E (incluye prueba real del servidor web HTTP y arranque --smoke)
mvn -pl integracion-e2e -am test -Dtest=SescamEndToEndIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false
```

Los reportes locales se generan automáticamente tras `mvn verify` en:
- **Surefire (JUnit 5):** `<módulo>/target/surefire-reports/`
- **JaCoCo (`0.8.12`):** `<módulo>/target/site/jacoco/index.html` y `jacoco.csv`

### 🌐 Cómo arrancar el Portal Web Cliente-Servidor (`http://127.0.0.1:8080`)

La demostración completa Cliente + 7 módulos backend está integrada en `develop` desde la **[PR #84](https://github.com/jorgeeprado/2026-ISO2-3B2.02/pull/84)** (`#68`, `D-051`, ciclo `v1.0.0`):

1. **Desde tu IDE (Eclipse / VS Code / IntelliJ — recomendado):**
   - Ejecuta `mvn compile` (o deja que el IDE compile el proyecto Maven).
   - Abre [`SescamDemoApplication.java`](integracion-e2e/src/main/java/es/uclm/esi/iso2/sescam/integracion/SescamDemoApplication.java) y pulsa **Run** (`main`).
   - Abre en tu navegador **[`http://127.0.0.1:8080`](http://127.0.0.1:8080)**.

2. **Desde PowerShell (Windows, Java 17+):**
```powershell
mvn clean compile
$cp = "integracion-e2e\target\classes;frontend\target\classes;modulo-common-interfaces\target\classes;backend\modulo-citas-agendas\target\classes;backend\modulo-prescripcion-seguimiento\target\classes;backend\modulo-realizacion-informes-dicom\target\classes;backend\modulo-notificaciones-calidad\target\classes;backend\modulo-usuarios-seguridad\target\classes;backend\modulo-catalogo-configuracion\target\classes;backend\modulo-analitica-estadisticas\target\classes"
java -cp $cp es.uclm.esi.iso2.sescam.integracion.SescamDemoApplication --port=8080
```
*(En Linux/Mac cambia `;` por `:` en `$cp`. Para comprobación rápida sin dejar el puerto abierto, usa `--smoke`. Tienes el recorrido funcional completo y los datos precargados en la Wiki: **[Demo Web y Guía de Ejecución](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Demo-Web-y-Ejecucion)**).*

📖 **[Manual de usuario del Portal Web](docs/manual/manual-usuario-sescam.md):** guía paso a paso de los 4 perfiles, recorrido de demostración de 5 minutos, API JSON, mensajes de error y limitaciones conocidas.

---

## 🌿 Flujo de Trabajo en Git, Ruleset y Reglas de PR (`D-044`–`D-046`)

1. **Ramas protegidas (`main` y `develop`):** el Ruleset del repositorio exige **1 aprobación por pares distinta del autor**, *Dismiss stale approvals* y check obligatorio **`build`** en verde (*Build con Maven*).
2. **Ramas de trabajo:** se crean desde `develop` con prefijo semántico (`feature/CUXX-...`, `fix/...`, `docs/...`, `hotfix/...`).
3. **Plantilla obligatoria de PR (`.github/pull_request_template.md`):** cada PR documenta resumen, **uso de IA**, **revisión humana realizada**, verificaciones ejecutadas y enlace trazable al issue (`Closes #N` o `Ref #N`).
4. **Releases SemVer (`D-045`, `D-061`, `D-063`):** línea de entrega **`v1.0.0`** publicada en `main` (`PR #133`, `#72`), mientras `develop` utiliza versiones `-SNAPSHOT` propias por módulo (`1.1.0-SNAPSHOT` en padre y M4 tras `PR #136`; `1.0.1-SNAPSHOT` en el resto); las versiones `v0.1.0`–`v0.3.0` y `v0.5.0` quedan registradas como desviación/decisión documental en `DECISIONS.md`.

---

## 📚 Índice Documental

- [**CONTEXT.md**](CONTEXT.md) — Dominio SESCAM, actores, reglas de negocio (`RN-01`..`RN-08`) y RNF (`RNF-01`..`RNF-11`).
- [**AGENTS.md**](AGENTS.md) — Contexto, reglas arquitectónicas, ISO/IEC 25010 y verificación CI para agentes de IA.
- [**DECISIONS.md**](DECISIONS.md) — Registro completo de decisiones arquitectónicas (`D-001`..`D-064`) y Prompt Maestro SDD.
- [**PLAN.md**](PLAN.md) — Planificación PUD, iteraciones, costes, hitos SemVer, `Fin Previsto`/`Fin Real` y estado real.
- [**`docs/imputaciones-horas-3B2.02.xlsx`**](docs/imputaciones-horas-3B2.02.xlsx) ([`.csv`](docs/imputaciones-horas-3B2.02.csv)) — Hoja de imputación de horas reales por iteración, CU e integrante (`#71`).
- [**DIAGNOSTICO_SESCAM.md**](DIAGNOSTICO_SESCAM.md) — Auditoría integral SCMP, cobertura y trazabilidad de los `24` casos de uso.
- [**docs/README.md**](docs/README.md) — Índice general de documentación, modelado UML, entregas y evidencias visuales.
- [**docs/manual/manual-usuario-sescam.md**](docs/manual/manual-usuario-sescam.md) — Manual de usuario del Portal Web por perfil (`PACIENTE`, `MEDICO`, `ADMINISTRATIVO_ADMISION`, `ADMIN_SISTEMA`).
- [**docs/actas/README.md**](docs/actas/README.md) — Actas oficiales de reuniones: coordinación (`Acta nº 1` a `Acta nº 8`) y reuniones de cada pareja o trío de la Entrega 2 (`Acta nº 9` a `Acta nº 17`).
- [**Wiki del Proyecto SESCAM**](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki) — Páginas vivas de seguimiento, [especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso), informes Surefire/JaCoCo (`S.04.02`), guía de ejecución web, entregas y autoevaluación del equipo.
