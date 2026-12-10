# Entrega 2 — Parte Testing (`docs/entregas/entrega-2/`)

> **Enunciado:** *Ingeniería del Software 2 — Segundo ejercicio de teoría* (T2, v1.1) · **Fecha límite:** martes `15/12/2026`
> **Seguimiento:** página [Parte Testing](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing) de la wiki e issues [#76](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/76) (Pareja 1), [#77](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/77) (Pareja 2), [#78](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/78) (Equipo 3) y [#79](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/79) (entrega del coordinador) · **Estado a:** 10/12/2026

Esta carpeta guarda una copia de los tres documentos teóricos (Paso 2) y del ZIP que el coordinador sube al Campus Virtual. El código de cada problema no va aquí, sino en su propio repositorio.

## Reparto (Tabla 1 del enunciado)

| Problema | Paso 1 · Implementa el programa (Maven, rama `develop`) | Paso 2 · Diseña los casos de prueba (PDF) | Paso 3 · JUnit + Surefire + JaCoCo ≥ 80 % (rama `hotfix`) |
| :--- | :--- | :--- | :--- |
| **P1** · Coste de un aparcamiento | Pareja 1 (Jorge y Carlos) | Pareja 2 (Pedro y Pablo) | Equipo 3 (Javier, Marcos e Inés) |
| **P2** · Tipología de beca | Pareja 2 (Pedro y Pablo) | Equipo 3 (Javier, Marcos e Inés) | Pareja 1 (Jorge y Carlos) |
| **P3** · Riego de invernaderos | Equipo 3 (Javier, Marcos e Inés) | Pareja 1 (Jorge y Carlos) | Pareja 2 (Pedro y Pablo) |

## Repositorios y documentos

| Problema | Repositorio en GitHub | Documento teórico (Paso 2) | Estado a 10/12 |
| :--- | :--- | :--- | :--- |
| **P1** | [`ISO2-2026-Grupo3B2.02-Testing-P1`](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1) ([wiki](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P1.pdf`](ISO2-2026-Grupo3B2.02-Testing-P1.pdf) (Pareja 2) | ✅ Pasos 1 y 2 · ⏳ Paso 3 del Equipo 3, hasta el 14/12 |
| **P2** | [`ISO2-2026-Grupo3B2.02-Testing-P2`](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2) ([wiki](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P2.pdf`](ISO2-2026-Grupo3B2.02-Testing-P2.pdf) (Equipo 3) | ✅ Pasos 1, 2 y 3: 490 tests, 97 % de instrucciones y 100 % de ramas en JaCoCo |
| **P3** | [`ISO2-2026-Grupo3B2.02-Testing-P3`](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3) ([wiki](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P3.pdf`](ISO2-2026-Grupo3B2.02-Testing-P3.pdf) (Pareja 1) | ✅ Pasos 1 y 2 · ⏳ Paso 3 de la Pareja 2, hasta el 14/12 |

Cada repositorio se comparte con los 7 integrantes y con la profesora de prácticas, contiene el enunciado y tiene una wiki con el enlace a su PDF, qué equipo hizo cada paso y el informe de Surefire y JaCoCo.

## Calendario del grupo

| Fecha | Hito |
| :--- | :--- |
| 07/12 | Paso 1 terminado: los tres repositorios creados y compartidos, con el programa en `develop` |
| 10/12 | Paso 2 terminado: los tres PDF enlazados en la wiki de su repositorio |
| 14/12 | Paso 3 terminado: tests en `hotfix`, cobertura ≥ 80 % e informe en la wiki de cada repositorio |
| 15/12 | El coordinador sube el ZIP con los tres PDF al Campus Virtual |

## Contenido de esta carpeta

- `ISO2-2026-Grupo3B2.02-Testing-P1.pdf`, `ISO2-2026-Grupo3B2.02-Testing-P2.pdf` y `ISO2-2026-Grupo3B2.02-Testing-P3.pdf`: copias idénticas de las que están en `docs/` de la rama `develop` de cada repositorio. La del P1 entra con la PR #124.
- El ZIP entregado en el Campus Virtual (`.gitignore` permite `*.zip` dentro de `docs/entregas/`).

> No subir el PDF al Campus Virtual supone un «no presentado» para todo el grupo, y no crear las wikis o no enlazarlas desde el repositorio principal supone un 0 en esta parte de la práctica.
