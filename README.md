# Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica (SESCAM)

[![Build and Test](https://img.shields.io/badge/Build-Maven%203.8+-blue.svg)](pom.xml)
[![Java](https://img.shields.io/badge/Java-17%20LTS-orange.svg)](pom.xml)
[![Architecture](https://img.shields.io/badge/Architecture-Multimodule%20SOLID-green.svg)](CONTEXT.md)
[![Methodology](https://img.shields.io/badge/Methodology-PUD%20%7C%20SDD-purple.svg)](PLAN.md)

Proyecto de curso de **Ingeniería del Software II (Curso 2026/27)**  
Grado en Ingeniería Informática — **Escuela Superior de Informática (UCLM, Ciudad Real)**  
**Grupo de Prácticas:** 3B2.02  

---

## 👥 Equipo de Trabajo y Reparto de Módulos

| Integrante | Rol en Equipo | Módulo Asignado | Casos de Uso |
| :--- | :--- | :--- | :--- |
| **Jorge Prado Novillo** | **Coordinador (SCMP / PRs / SemVer) y Desarrollador** | `modulo-realizacion-informes-dicom` (Módulo 3) | CU-03, CU-09, CU-10, CU-22 |
| **Javier Gómez-Lobo Ramírez** | Desarrollador | `modulo-analitica-estadisticas` (Módulo 7) | CU-11, CU-16, CU-21 |
| **Carlos de la Dueña Marques** | Desarrollador | `modulo-usuarios-seguridad` (Módulo 5) | CU-12, CU-18, CU-19, CU-20 |
| **Pablo Sánchez Orozco** | Desarrollador | `modulo-citas-agendas` (Módulo 1) & `modulo-catalogo-configuracion` (Módulo 6) | CU-01, CU-08, CU-13, CU-14, CU-15, CU-23, CU-17 |
| **Pedro de la Fuente Pintado** | Desarrollador | `modulo-citas-agendas` (Módulo 1) & `modulo-catalogo-configuracion` (Módulo 6) | CU-01, CU-08, CU-13, CU-14, CU-15, CU-23, CU-17 |
| **Inés Ballesteros Ontalba** | Desarrolladora | `modulo-prescripcion-seguimiento` (Módulo 2) | CU-05, CU-06, CU-07 |
| **Marcos Díaz-Pavón Romero** | Desarrollador | `modulo-notificaciones-calidad` (Módulo 4) | CU-02, CU-04, CU-24 |

---

## 🏛️ Arquitectura del Software (Spec-Driven Development)

El sistema está diseñado bajo el principio de **máxima cohesión y mínimo acoplamiento** exigido por la asignatura, estructurado bajo una **arquitectura Cliente-Servidor (RNF-11)** en módulos Maven:

```
2026-ISO2-3B2.02/
├── pom.xml (Parent POM con dependencias y gestión centralizada de los bloques Maven)
├── CONTEXT.md (Guardarraíl: dominio SESCAM, actores, reglas RN-01..08, RNF ISO 25010)
├── DECISIONS.md (Guardarraíl: ADRs D-001..D-051, Gobierno SCMP y Prompt Maestro SDD)
├── PLAN.md (Guardarraíl: planificación PUD de 24 iteraciones, fechas reales y releases SemVer)
├── DIAGNOSTICO_SESCAM.md (Auditoría técnica y trazabilidad de entregas Bloque 1 y 2)
│
├── docs/
│   └── actas/                      <-- ACTAS DEFINITIVAS (Validadas por el Coordinador)
│
├── modulo-common-interfaces/       <-- CONTRATOS COMPARTIDOS (DTOs, Enums, Interfaces de Servicios)
│
├── backend/                        <-- SERVIDOR (Contenedor de los 7 módulos de negocio)
│   ├── modulo-citas-agendas/           <-- Módulo 1 (Pedro y Pablo)
│   ├── modulo-prescripcion-seguimiento/<-- Módulo 2 (Inés)
│   ├── modulo-realizacion-informes-dicom/ <-- Módulo 3 (Jorge)
│   ├── modulo-notificaciones-calidad/  <-- Módulo 4 (Marcos)
│   ├── modulo-usuarios-seguridad/      <-- Módulo 5 (Carlos)
│   ├── modulo-catalogo-configuracion/  <-- Módulo 6 (Pedro y Pablo)
│   └── modulo-analitica-estadisticas/  <-- Módulo 7 (Javier)
│
├── frontend/                       <-- CLIENTE (Gateway desacoplado, Portal Web HTTP y UI multiplataforma)
└── integracion-e2e/                <-- COMPOSICIÓN E2E (Ensamblado Cliente-Servidor, demostrador Web y pruebas E2E)
```

> ⚠️ **Regla de oro arquitectónica (RNF-09):**  
> Ningún módulo de negocio puede depender de clases concretas de otro módulo. Los 7 módulos de negocio dependen **únicamente** de `modulo-common-interfaces`. Toda llamada entre módulos se realiza mediante inyección de interfaces, permitiendo tests unitarios aislados con **Mocks/Stubs de Mockito (RNF-10)**.

Cada módulo de negocio implementa la arquitectura multicapa (Patrón MVC):
- `...modulo.presentacion`: Controladores de vista, endpoints REST o consola.
- `...modulo.dominio`: Lógica de negocio, entidades del módulo e implementación de interfaces.
- `...modulo.persistencia`: DAOs y repositorios de datos.

---

## 🛠️ Compilación y Ejecución

El proyecto utiliza **Java 17 LTS** y **Apache Maven**:

```bash
# Compilar todo el proyecto multimódulo
mvn clean compile

# Ejecutar todas las pruebas unitarias
mvn test

# Empaquetar artefactos JAR
mvn clean package

# Verificar la suite E2E (incluye prueba real del servidor web HTTP y arranque --smoke)
mvn -pl integracion-e2e test -Dtest=SescamEndToEndIntegrationTest
```

### 🌐 Cómo arrancar el Portal Web Cliente-Servidor (`http://127.0.0.1:8080`)

La demostración completa Cliente + 7 Módulos Backend se incorpora a partir de la **[PR #84](https://github.com/jorgeeprado/2026-ISO2-3B2.02/pull/84)** (`#68`, ciclo `v1.0.0`):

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

---

## 🌿 Flujo de Trabajo en Git (Git Flow)

1. **Ramas principales:**
   - `main`: Código de producción estable (restringido, solo merges vía PR validados).
   - `develop`: Rama principal de integración y desarrollo continuo.
2. **Ramas de funcionalidad (Feature branches):**
   - Se crean siempre a partir de `develop`:
     ```bash
     git checkout develop
     git pull origin develop
     git checkout -b feature/CUXX-descripcion-corta
     ```
3. **Commits trazables:**
   - Cada commit debe referenciar el Issue correspondiente en GitHub:
     ```bash
     git commit -m "feat(modulo-3): especificacion de interfaces para CU-09 (#14)"
     ```
4. **Pull Requests (PR) y Gobierno SemVer (`D-036`, `D-044`–`D-046`):**
   - Una vez finalizada la tarea y verificados compilación, tests y cobertura en CI (`mvn -B verify` vía `.github/workflows/maven.yml`) y el **Prompt Maestro SDD (`D-037`)**, se sube la rama y se abre una PR contra `develop` para revisión y aprobación obligatoria por un compañero distinto del autor.
   - Versionado actual: **`main` en `v0.4.0`** (cierre de Oleada 3) y **`develop` en `0.5.0-SNAPSHOT`** (camino a `v0.5.0` y `v1.0.0`).

---

## 📚 Documentación y Enlaces Clave
- [CONTEXT.md](CONTEXT.md): Contexto y reglas del negocio hospitalario.
- [DECISIONS.md](DECISIONS.md): Justificación técnica de decisiones arquitectónicas (`D-001`..`D-051`) y Prompt Maestro SDD.
- [PLAN.md](PLAN.md): Planificación temporal, estado real en `develop`, costes, releases SemVer y matriz RADIT.
- [DIAGNOSTICO_SESCAM.md](DIAGNOSTICO_SESCAM.md): Auditoría integral de configuración y trazabilidad.
- [docs/actas/](docs/actas/README.md): Actas definitivas validadas por el Coordinador (listas para sincronizar con la Wiki).
- [Wiki del Proyecto](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki): Actas de reuniones, seguimiento y guías.
