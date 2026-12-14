# `AGENTS.md` — Contexto, Reglas y Guardarraíles de Agentes de IA (`SESCAM` · Grupo `3B2.02`)

> **Proyecto:** Sistema de Gestión Radiológica del SESCAM (`jorgeeprado/2026-ISO2-3B2.02`) · **Asignatura:** Ingeniería del Software II (UCLM)  
> **Coordinación SCMP:** Jorge Prado Novillo (`@jorgeeprado`) · **Actualizado:** `12/12/2026`

Este fichero define las reglas obligatorias de contexto, arquitectura, calidad y flujo Git para cualquier agente de IA que asista en el repositorio, siguiendo la política *man-in-the-loop* (`D-037`).

---

## 1. Documentos fuente obligatorios antes de tocar código

Antes de proponer cambios, diseña y verifica siempre contra los guardarraíles del proyecto:

1. [**`CONTEXT.md`**](CONTEXT.md) — Actores, `24` Casos de Uso, reglas de negocio (`RN-01`..`RN-08`), mapa de módulos y Requisitos No Funcionales ISO/IEC 25010 (`RNF-01`..`RNF-11`).
2. [**`DECISIONS.md`**](DECISIONS.md) — Registro completo de decisiones arquitectónicas y de proceso (`D-001`..`D-064`) y **Prompt Maestro SDD (`D-037`)**.
3. [**`PLAN.md`**](PLAN.md) — Planificación PUD, iteraciones, `Fin Previsto` vs `Fin Real`, seguimiento de `#71` y hoja exportable [`docs/imputaciones-horas-3B2.02.xlsx`](docs/imputaciones-horas-3B2.02.xlsx).

---

## 2. Reglas de Arquitectura (No negociables)

- **Arquitectura Cliente-Servidor (`RNF-11`, `D-032`):** El cliente (`frontend/sescam-cliente-gui`) y el servidor (`backend/`) están separados físicamente y se comunican únicamente mediante los contratos de `common/modulo-common-interfaces`.
- **Cero dependencias entre módulos backend (`RNF-09`):** Los `7` módulos de negocio (`modulo-citas-agendas`, `modulo-prescripcion-seguimiento`, `modulo-realizacion-informes-dicom`, `modulo-notificaciones-calidad`, `modulo-usuarios-seguridad`, `modulo-catalogo-configuracion`, `modulo-analitica-estadisticas`) dependen exclusivamente de `modulo-common-interfaces` (además de sus librerías de test), nunca de la implementación ni de las entidades internas de otro módulo.
- **Integración transversal (`RNF-07`, `D-034`, `D-053`, `D-054`):** Inyectar interfaces por constructor, propagar fallos de auditoría cuando proceda y aislar envíos secundarios o sistemas externos para evitar estados inconsistentes.

---

## 3. Calidad ISO/IEC 25010 y Verificación Local Obligatoria

El proyecto prioriza y verifica de forma automatizada tres características de ISO/IEC 25010:

1. **Seguridad · Confidencialidad y No Repudio (`RNF-05`, `RNF-06`, `RN-07`):** Control RBAC por operación y registro de auditoría en entorno hospitalario (`SecurityException` y pruebas automatizadas de autorización).
2. **Fiabilidad · Tolerancia a fallos (`RNF-07`, `D-034`, `D-053`):** Resiliencia ante caídas de integraciones externas (HCE, PACS, mensajería) verificada con dobles/mocks que simulan fallo sin bloquear ni corromper la operación principal.
3. **Adecuación Funcional / Mantenibilidad · Corrección y Modularidad (`RNF-09`, `RNF-10`):** Casos límite cubiertos con JUnit, verificación arquitectónica de `0` dependencias cruzadas y cobertura JaCoCo **≥ 80 %** en los módulos con lógica.

Antes de dar por válida cualquier modificación:

```bash
mvn -B clean verify
```

- Entorno requerido: **JDK 17** (`Temurin 17`). En la validación sobre `release/v1.0.0` (versión Maven **`1.0.0`**, partida desde `develop` `7ff00af` tras `PR #132`) pasan **`650` tests** (`0` fallos, `0` errores, `0` omitidos) y **8 de 8** checks de JaCoCo.

---

## 4. Flujo Git, Rulesets y Trazabilidad de PRs (`D-044`–`D-046`, `D-058`, `D-062`)

- **Rama por defecto (`D-062`):** **`main`**, con la release `v1.0.0` publicada (desde el 12/12/2026; antes fue `develop`, `D-058`). Todas las ramas de trabajo (`feature/CUXX-...`, `fix/...`, `docs/...`) parten de `develop` y vuelven a `develop` mediante Pull Request (al abrir la PR hay que elegir `develop` como base). **`main`** recibe únicamente ramas `release/vX.Y.Z` o `hotfix/...`.
- **Conservación de ramas (`D-058`):** **Las ramas no se borran** tras el merge para preservar el historial completo de auditoría (exige usar nombres cortos de rama para evitar `MAX_PATH` en Windows).
- **Protección activa (Ruleset `Proteger main y develop`):** Ni `develop` ni `main` admiten push directo. Toda PR requiere:
  - Check **`build`** (`.github/workflows/maven.yml`) en verde.
  - **1 aprobación por pares** distinta del autor (*Dismiss stale pull request approvals when new commits are pushed* activo).
- **Plantilla obligatoria ([`.github/pull_request_template.md`](.github/pull_request_template.md)):** Toda PR debe detallar **qué hizo la IA**, **qué revisaron los humanos**, la verificación ejecutada y el enlace a la issue (`Closes #N` / `Ref #N`).
- **Higiene de commits y atribución:** No añadir líneas automáticas de coautoría o firma de IA (`Co-Authored-By`, `Generated with...`) en mensajes de commit ni comentarios de GitHub; declarar siempre el uso real de IA dentro de la sección específica de la PR o en la wiki (`Autoevaluación-y-experiencia`).

---

## 5. Modelado UML y Documentación Viva

- El modelo oficial reside en Visual Paradigm `18.1` ([`docs/diagramas/SESCAM.vpp`](docs/diagramas/SESCAM.vpp), `115` diagramas) con fuentes `.puml` y `.png` exportados por módulo en `docs/diagramas/`.
- Todo artefacto relevante debe estar referenciado y enlazado desde la [Wiki oficial del proyecto](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki).
