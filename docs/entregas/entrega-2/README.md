# Entrega 2 — Parte Testing (`docs/entregas/entrega-2/`)

> **Enunciado:** *Ingeniería del Software 2 — Segundo ejercicio de teoría* (T2, v1.1) · **Fecha límite:** martes `15/12/2026`
> **Seguimiento:** páginas [Parte Testing](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing) y [Entregables Clave (Excel, VPP y PDFs)](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Entregables-Clave-Excel-VPP-PDFs) de la wiki e issues [#76](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/76) (Pareja 1), [#77](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/77) (Pareja 2), [#78](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/78) (Equipo 3) y [#79](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/79) (entrega del coordinador) · **Estado a:** 12/12/2026

Esta carpeta guarda una copia de los tres documentos teóricos (Paso 2), de la memoria única de Teoría 2 y del ZIP de respaldo. El código de cada problema no va aquí, sino en su propio repositorio.

## Qué se entrega

El 15/12 el coordinador sube **una sola vez** a la tarea de Moodle (*«Subir Trabajo Teoría 2»*) un único fichero: la memoria única **[`ISO2-2026-Grupo3B2.02-Testing.pdf`](ISO2-2026-Grupo3B2.02-Testing.pdf)** (52 páginas, tal como precisaron los profesores el 08/12 y el 11/12). Además se conserva el paquete completo [`ISO2-2026-Grupo3B2.02-Testing.zip`](ISO2-2026-Grupo3B2.02-Testing.zip) con todo el material generado en la rotación:

- **[`ISO2-2026-Grupo3B2.02-Testing.pdf`](ISO2-2026-Grupo3B2.02-Testing.pdf), la memoria única (52 páginas).** Tiene una portada con los 7 componentes y su usuario de GitHub, el reparto de pasos con las fechas de entrega y las actas nº 9 a 17, los repositorios y el enunciado, la descripción en prosa del código y de las respuestas a los supuestos abiertos de los 3 problemas junto al resumen y explicación del diseño de casos de prueba, los resultados del Paso 3 con los fallos encontrados y el uso de la IA de los nueve pasos (actualizado con Claude Opus y Sonnet declarados por el Equipo 3 en `#78` y la aclaración de Pablo Sánchez en `#77`). Los anexos I, II y III son las tres resoluciones completas.
- **`resoluciones/`:** los tres PDF del Paso 2 sueltos.
- **`material/`:** los CSV, los scripts y el modelo PICT del Paso 2 de los problemas 2 y 3 (en el 1 las tablas van en el propio PDF).
- **`LEEME.txt`:** qué hay en cada carpeta y los enlaces a los repositorios.

## Reparto (Tabla 1 del enunciado)

| Problema | Paso 1 · Implementa el programa (Maven, rama `develop`) | Paso 2 · Diseña los casos de prueba (PDF) | Paso 3 · JUnit + Surefire + JaCoCo ≥ 80 % (rama `hotfix`) |
| :--- | :--- | :--- | :--- |
| **P1** · Coste de un aparcamiento | Pareja 1 (Jorge y Carlos) | Pareja 2 (Pedro y Pablo) | Equipo 3 (Javier, Marcos e Inés) |
| **P2** · Tipología de beca | Pareja 2 (Pedro y Pablo) | Equipo 3 (Javier, Marcos e Inés) | Pareja 1 (Jorge y Carlos) |
| **P3** · Riego de invernaderos | Equipo 3 (Javier, Marcos e Inés) | Pareja 1 (Jorge y Carlos) | Pareja 2 (Pedro y Pablo) |

## Repositorios y documentos

| Problema | Repositorio en GitHub | Documento teórico (Paso 2) | Estado a 11/12 |
| :--- | :--- | :--- | :--- |
| **P1** | [`ISO2-2026-Grupo3B2.02-Testing-P1`](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1) ([wiki](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P1.pdf`](ISO2-2026-Grupo3B2.02-Testing-P1.pdf) (Pareja 2) | ✅ Pasos 1, 2 y 3: 538 tests, 100 % de instrucciones y de ramas en JaCoCo ([informe](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/wiki/Informe-de-pruebas)) · tests en `develop` con la [PR #3](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/pull/3) y en `main` con la [PR #4](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/pull/4) (11/12); [issue #2](https://github.com/jorgeeprado/ISO2-2026-Grupo3B2.02-Testing-P1/issues/2) cerrada |
| **P2** | [`ISO2-2026-Grupo3B2.02-Testing-P2`](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2) ([wiki](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P2.pdf`](ISO2-2026-Grupo3B2.02-Testing-P2.pdf) (Equipo 3) | ✅ Pasos 1, 2 y 3: 490 tests, 97 % de instrucciones y 100 % de ramas en JaCoCo ([informe](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/wiki/Informe-de-pruebas)) · tests en `develop` con la [PR #5](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/pull/5); enunciado, PDF revisado y README con el uso de IA con la [PR #7](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/pull/7) (11/12); en `main` con la [PR #8](https://github.com/PabloSanchezOr/ISO2-2026-Grupo3B2.02-Testing-P2/pull/8) (11/12) |
| **P3** | [`ISO2-2026-Grupo3B2.02-Testing-P3`](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3) ([wiki](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/wiki)) | [`ISO2-2026-Grupo3B2.02-Testing-P3.pdf`](ISO2-2026-Grupo3B2.02-Testing-P3.pdf) (Pareja 1) | ✅ Pasos 1, 2 y 3: 403 tests, 100 % de instrucciones y de ramas en JaCoCo ([informe](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/wiki/Informe-de-pruebas)) · tests en `develop` con la [PR #5](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/pull/5) y PDF revisado con la [PR #7](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/pull/7) (11/12); en `main` con la [PR #6](https://github.com/Neesii/ISO2-2026-Grupo3B2.02-Testing-P3/pull/6) (11/12) |

Cada repositorio se comparte con los 7 integrantes, contiene el enunciado en `docs/enunciado/` y tiene una wiki con el enlace a su PDF, qué equipo hizo cada paso y el informe de Surefire y JaCoCo. La profesora de prácticas (`CarmenOrmeno`) ya figura como colaboradora en el P1 y en el P3; en el P2 su propietario, Pablo Sánchez, ya le envió la invitación (pendiente de aceptación, `#77`).

## Calendario del grupo

| Fecha | Hito |
| :--- | :--- |
| 07/12 | Paso 1 terminado: los tres repositorios creados y compartidos, con el programa en `develop` |
| 10/12 | Paso 2 terminado: los tres PDF enlazados en la wiki de su repositorio |
| 14/12 | Paso 3 terminado: tests en `hotfix`, cobertura ≥ 80 % e informe en la wiki de cada repositorio |
| 15/12 | El coordinador sube al Campus Virtual (Moodle) la memoria única (`ISO2-2026-Grupo3B2.02-Testing.pdf`, 52 págs.) y envía el correo final a prácticas |

## Contenido de esta carpeta

- `ISO2-2026-Grupo3B2.02-Testing.pdf`: la memoria única (52 páginas), que se sube a Moodle ([#79](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/79)).
- `ISO2-2026-Grupo3B2.02-Testing.zip`: archivo de respaldo con la memoria, las tres resoluciones y el material de apoyo del Paso 2.
- `ISO2-2026-Grupo3B2.02-Testing-P1.pdf`, `ISO2-2026-Grupo3B2.02-Testing-P2.pdf` y `ISO2-2026-Grupo3B2.02-Testing-P3.pdf`: copias de las resoluciones del Paso 2 en `docs/` de cada repositorio.
  - Las del P2 y el P3 se revisaron el 11/12.
  - **P2:** portada con nombres completos, usuarios de GitHub y enlaces, y página de uso de IA actualizada con la declaración del Equipo 3 (`Claude Opus y Sonnet`, `#78`) y la aclaración de Pablo Sánchez (`#77`); las páginas 2 a 11 del Equipo 3 no cambian.
  - **P3:** apartado 11 de uso de IA, usuarios de GitHub en la portada y una página vacía menos; los apartados 0 a 10 no cambian.

> No subir el PDF al Campus Virtual supone un «no presentado» para todo el grupo, y no crear las wikis o no enlazarlas desde el repositorio principal supone un 0 en esta parte de la práctica.
