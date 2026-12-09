# Diagramas de Análisis y Diseño — Módulo 2 (`modulo-prescripcion-seguimiento`)

> **Autora:** Inés Ballesteros Ontalba (`@Neesii`) · **Versión:** `v0.5.0` · **Fecha:** 09/12/2026 · **Issue:** `#99` · **ADR:** `D-054`

Modelado por caso de uso e iteración PUD (`CU-05`, `CU-06` y `CU-07`) con la misma estructura que el resto de módulos: casos de uso, clases de análisis BCE, clases de diseño MVC y secuencia. Los diagramas describen el código de la rama, incluidos el control de acceso RBAC (`RNF-05`) y la auditoría síncrona (`RN-07` / `RNF-06`) añadidos en `D-054`.

| Caso de Uso | Iteración PUD | Casos de Uso | Análisis (`BCE`) | Diseño (`MVC`) | Secuencia |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **`CU-05`** Consultar información de seguimiento periódico | **It. 19** | [`cu05-casos-uso`](cu05-casos-uso.png) · [`.puml`](cu05-casos-uso.puml) | [`cu05-clases-analisis`](cu05-clases-analisis.png) · [`.puml`](cu05-clases-analisis.puml) | [`cu05-clases-mvc`](cu05-clases-mvc.png) · [`.puml`](cu05-clases-mvc.puml) | [`secuencia`](cu05-secuencia-consultar-seguimiento.png) · [`.puml`](cu05-secuencia-consultar-seguimiento.puml) |
| **`CU-06`** Prescribir prueba diagnóstica puntual | **It. 5** | [`cu06-casos-uso`](cu06-casos-uso.png) · [`.puml`](cu06-casos-uso.puml) | [`cu06-clases-analisis`](cu06-clases-analisis.png) · [`.puml`](cu06-clases-analisis.puml) | [`cu06-clases-mvc`](cu06-clases-mvc.png) · [`.puml`](cu06-clases-mvc.puml) | [`secuencia`](cu06-secuencia-prescribir-prueba.png) · [`.puml`](cu06-secuencia-prescribir-prueba.puml) |
| **`CU-07`** Prescribir seguimiento periódico automatizado (`RN-03`) | **It. 6** | [`cu07-casos-uso`](cu07-casos-uso.png) · [`.puml`](cu07-casos-uso.puml) | [`cu07-clases-analisis`](cu07-clases-analisis.png) · [`.puml`](cu07-clases-analisis.puml) | [`cu07-clases-mvc`](cu07-clases-mvc.png) · [`.puml`](cu07-clases-mvc.puml) | [`secuencia`](cu07-secuencia-prescribir-seguimiento.png) · [`.puml`](cu07-secuencia-prescribir-seguimiento.puml) |

Colores por capa, como en los diseños `01`–`11`: azul presentación (`#D6EAF8`), amarillo interfaces (`#FFF2CC`), verde dominio (`#D5E8D4`) y rosa persistencia (`#FCE4D6`).

Cada `.puml` lleva en su primera línea los metadatos de fase, iteración, versión, módulo, autora, fecha, issue y ADR.

## Visual Paradigm

Los `12` diagramas están en `SESCAM.vpp` (Teamwork) desde el 09/12/2026: se importaron por XML (`File > Import > XML`) a partir de estos `.puml`, reutilizando los casos de uso del diagrama maestro, los actores y las clases de diseño que ya existían en el proyecto. Los `.png` de esta carpeta son exportaciones de Visual Paradigm (Issue `#99`, `#70`).

El diagrama de diseño [`06-diseno-mod02-prescripcion-seguimiento.png`](../01-diseno/06-diseno-mod02-prescripcion-seguimiento.png) también está al día con `D-054`: incluye `IPrescripcionAutorizadaService` y los métodos de RBAC y auditoría de `PrescripcionService`.
