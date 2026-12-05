# Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica (SESCAM)

[![Build con Maven](https://github.com/jorgeeprado/2026-ISO2-3B2.02/actions/workflows/maven.yml/badge.svg?branch=develop)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/actions/workflows/maven.yml)
[![Java](https://img.shields.io/badge/Java-17%20LTS-orange.svg)](pom.xml)
[![Maven](https://img.shields.io/badge/Build-Maven%203.8%2B-blue.svg)](pom.xml)
[![JaCoCo](https://img.shields.io/badge/JaCoCo-Coverage%20%E2%89%A5%2080%25-brightgreen.svg)](.github/workflows/maven.yml)
[![Architecture](https://img.shields.io/badge/Architecture-Client--Server%20SOLID-green.svg)](CONTEXT.md)
[![Methodology](https://img.shields.io/badge/Methodology-PUD%20%7C%20SDD-purple.svg)](PLAN.md)

Proyecto de curso de **Ingeniería del Software II (Curso 2026/27)**  
Grado en Ingeniería Informática — **Escuela Superior de Informática (UCLM, Ciudad Real)** · **Grupo 3B2.02**

> **Accesos rápidos:** [📚 Wiki del Proyecto](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki) · [📦 Entregas y Evidencias (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Entregas-y-Evidencias) · [📐 Diagramas UML (`docs/diagramas/`)](docs/diagramas/README.md) · [📁 Entregas PDF (`docs/entregas/`)](docs/entregas/README.md) · [🖼️ Galería (`docs/imagenes/`)](docs/imagenes/README.md) · [📋 Tablero Kanban](https://github.com/users/jorgeeprado/projects/1/views/1) · [🧪 Parte Testing — Entrega 2 (Wiki)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing)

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
├── CONTEXT.md                             <-- Reglas de negocio (RN-01..08) y RNF ISO/IEC 25010 (RNF-01..11)
├── DECISIONS.md                           <-- Registro ADR (D-001..D-052) y Prompt Maestro SDD
├── PLAN.md                                <-- Planificación PUD, estimación económica e hitos SemVer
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
    ├── diagramas/                             <-- Modelado UML (.puml + .png exportados de SESCAM.vpp)
    │   ├── 00-casos-uso/                      <-- Diagrama maestro de 24 CDUs y 8 actores
    │   ├── 01-diseno/                         <-- 11 diagramas globales y modulares sobre clases reales
    │   ├── 02-estados/                        <-- 7 máquinas de estados de dominio (EstadoCita..EstadoSolicitudCambio)
    │   ├── modulo-realizacion-informes-dicom/ <-- 16 diagramas de Módulo 3 (CU-22, CU-10, CU-09, CU-03)
    │   ├── modulo-analitica-estadisticas/     <-- 12 diagramas .puml de Módulo 7 (CU-11, CU-16, CU-21)
    │   └── modulo-notificaciones-calidad/     <-- 12 diagramas .puml/.png de Módulo 4 (CU-02, CU-24, CU-04)
    ├── entregas/                              <-- Documentación PDF y ZIP oficial (entrega-1/ y entrega-2/)
    ├── manual/                                <-- Manual de usuario del Portal Web por perfil, con capturas
    ├── imagenes/                              <-- Capturas visuales del Portal Web, CI, Kanban y JaCoCo
    └── actas/                                 <-- Actas definitivas de coordinación (Acta nº 1 a nº 8)
```

> **Regla arquitectónica clave (`RNF-09`):** ningún módulo de negocio depende de clases concretas de otro módulo ni del cliente `frontend`. Toda comunicación intermodular pasa exclusivamente por interfaces y DTOs definidos en [`modulo-common-interfaces`](modulo-common-interfaces), permitiendo pruebas aisladas con Mockito (`RNF-10`) y arquitectura MVC en tres capas (`presentacion`, `dominio`, `persistencia`).

---

## 📐 Vistas Clave del Modelado UML (`Visual Paradigm 18.1` + PlantUML)

El proyecto maestro `SESCAM.vpp` (Visual Paradigm 18.1, Teamwork) contiene `35` diagramas, con sus fuentes `.puml` y sus imágenes `.png` en [`docs/diagramas/`](docs/diagramas/README.md). Los diagramas por caso de uso de los módulos 4 y 7 están en `.puml` y faltan por importar en Visual Paradigm ([#100](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/100), [#103](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/103)).

### Casos de Uso del Sistema (24 CDUs · 8 Actores · Herencia `RN-05`)

![Diagrama maestro de Casos de Uso SESCAM](docs/diagramas/00-casos-uso/casos-de-uso-sescam.png)

### Arquitectura Cliente-Servidor y Contratos (`modulo-common-interfaces`)

![Diagrama global de arquitectura Cliente-Servidor SESCAM](docs/diagramas/01-diseno/01-diseno-global-arquitectura.png)

<details>
<summary><strong>🔄 Ver avance Fase 2: 7 Máquinas de Estados del Dominio y 16 Diagramas del Módulo 3 (clic para desplegar)</strong></summary>

- **Máquinas de Estados ([`docs/diagramas/02-estados/`](docs/diagramas/02-estados/README.md)):** modela los `7` enums de estado reales (`EstadoCita`, `EstadoSolicitud`, `EstadoInforme`, `EstadoTurno`, `EstadoEntradaEspera`, `EstadoEnvio`, `EstadoSolicitudCambio`).
- **Módulo 3 completo ([`docs/diagramas/modulo-realizacion-informes-dicom/`](docs/diagramas/modulo-realizacion-informes-dicom/README.md)):** `16` diagramas (`CU-22`, `CU-10`, `CU-09`, `CU-03`) cubriendo Casos de Uso, Clases de Análisis (`BCE`), Clases de Diseño (`MVC`) y Secuencia.

#### Vista previa — Ciclo de vida de `EstadoInforme` (`CU-09` / `CU-03`)

![Máquina de estados de EstadoInforme](docs/diagramas/02-estados/03-estado-informe-radiologico.png)

#### Vista previa — Secuencia `CU-09`: Borrador, Visor DICOM, Firma, HCE Resiliente y Alerta Crítica `CU-24`

![Diagrama de secuencia de CU-09](docs/diagramas/modulo-realizacion-informes-dicom/cu09-secuencia-informe-visor-alerta.png)

</details>

---

## 📦 Entregas Oficiales y Evidencias Visuales (`docs/`)

| Carpeta | Propósito | Índice / Guía |
| :--- | :--- | :--- |
| **`docs/entregas/entrega-1/`** | Entrega oficial `ET.01`: [`ISOFT2-26-27-ET.01-2026-ISO2-3B2.02.pdf`](docs/entregas/entrega-1/ISOFT2-26-27-ET.01-2026-ISO2-3B2.02.pdf) | [docs/entregas/entrega-1/README.md](docs/entregas/entrega-1/README.md) |
| **`docs/entregas/entrega-2/`** | Entregables PDF y paquete ZIP de la **Entrega 2 — Testing** (`15/12/2026`) | [docs/entregas/entrega-2/README.md](docs/entregas/entrega-2/README.md) |
| **`docs/manual/`** | Manual de usuario del Portal Web por perfil, con capturas reales | [docs/manual/manual-usuario-sescam.md](docs/manual/manual-usuario-sescam.md) |
| **`docs/imagenes/`** | Evidencias visuales subidas (`CI`, `JaCoCo`, `Ruleset`, `Kanban`, `Portal Web`) | [docs/imagenes/README.md](docs/imagenes/README.md) |
| **`docs/diagramas/`** | Inventario completo de modelado UML (`.vpp` / `.puml` / `.png`) | [docs/diagramas/README.md](docs/diagramas/README.md) |

<details>
<summary><strong>🖼️ Ver capturas de CI, Cobertura JaCoCo, Ruleset, Tablero Kanban y Portal Web (clic para desplegar)</strong></summary>

![CI GitHub Actions en verde](docs/imagenes/github-actions-ci-verde.png)

| Cobertura JaCoCo (Módulo 3) | Protección de ramas (`Ruleset`) |
| :---: | :---: |
| ![JaCoCo Módulo 3](docs/imagenes/jacoco-cobertura-resumen.png) | ![Ruleset GitHub](docs/imagenes/ruleset-ramas-protegidas.png) |

![Tablero Kanban GitHub Projects](docs/imagenes/tablero-kanban-github.png)

![Portal Web SESCAM con informe crítico firmado y alerta al médico](docs/imagenes/portal-web-sescam.png)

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
4. **Releases SemVer (`D-045`):** versión estable actual en `main` **`v0.4.0`** (`develop` en **`0.5.0-SNAPSHOT`** rumbo a `v1.0.0`; `v0.1.0`–`v0.3.0` quedaron consolidadas y registradas como desviación documental en `DECISIONS.md`).

---

## 📚 Índice Documental

- [**CONTEXT.md**](CONTEXT.md) — Dominio SESCAM, actores, reglas de negocio (`RN-01`..`RN-08`) y RNF (`RNF-01`..`RNF-11`).
- [**DECISIONS.md**](DECISIONS.md) — Registro completo de decisiones arquitectónicas (`D-001`..`D-052`) y Prompt Maestro SDD.
- [**PLAN.md**](PLAN.md) — Planificación PUD, iteraciones, costes, hitos SemVer y estado real.
- [**DIAGNOSTICO_SESCAM.md**](DIAGNOSTICO_SESCAM.md) — Auditoría integral SCMP, cobertura y trazabilidad de los `24` casos de uso.
- [**docs/README.md**](docs/README.md) — Índice general de documentación, modelado UML, entregas y evidencias visuales.
- [**docs/manual/manual-usuario-sescam.md**](docs/manual/manual-usuario-sescam.md) — Manual de usuario del Portal Web por perfil (`PACIENTE`, `MEDICO`, `ADMINISTRATIVO_ADMISION`, `ADMIN_SISTEMA`).
- [**docs/actas/README.md**](docs/actas/README.md) — Actas oficiales de reuniones (`Acta nº 1` a `Acta nº 8`).
- [**Wiki del Proyecto SESCAM**](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki) — Páginas vivas de seguimiento, informes Surefire/JaCoCo (`S.04.02`), guía de ejecución web y entregas.
