# Diagramas de Análisis y Diseño — Módulo 2 (`modulo-prescripcion-seguimiento`)

> **Autora:** Inés Ballesteros Ontalba (`@Neesii`) · **Versión:** `v0.5.0` · **Fecha:** 09/12/2026 · **Issue:** `#99` · **ADR:** `D-054`

Modelado por caso de uso e iteración PUD (`CU-05`, `CU-06` y `CU-07`) con la misma estructura que el resto de módulos: casos de uso, clases de análisis BCE, clases de diseño MVC y secuencia. Los diagramas describen el código de la rama, incluidos el control de acceso RBAC (`RNF-05`) y la auditoría síncrona (`RN-07` / `RNF-06`) añadidos en `D-054`.

| Caso de Uso | Iteración PUD | Casos de Uso | Análisis (`BCE`) | Diseño (`MVC`) | Secuencia |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **`CU-05`** Consultar información de seguimiento periódico | **It. 19** | [`cu05-casos-uso.puml`](cu05-casos-uso.puml) | [`cu05-clases-analisis.puml`](cu05-clases-analisis.puml) | [`cu05-clases-mvc.puml`](cu05-clases-mvc.puml) | [`cu05-secuencia-consultar-seguimiento.puml`](cu05-secuencia-consultar-seguimiento.puml) |
| **`CU-06`** Prescribir prueba diagnóstica puntual | **It. 5** | [`cu06-casos-uso.puml`](cu06-casos-uso.puml) | [`cu06-clases-analisis.puml`](cu06-clases-analisis.puml) | [`cu06-clases-mvc.puml`](cu06-clases-mvc.puml) | [`cu06-secuencia-prescribir-prueba.puml`](cu06-secuencia-prescribir-prueba.puml) |
| **`CU-07`** Prescribir seguimiento periódico automatizado (`RN-03`) | **It. 6** | [`cu07-casos-uso.puml`](cu07-casos-uso.puml) | [`cu07-clases-analisis.puml`](cu07-clases-analisis.puml) | [`cu07-clases-mvc.puml`](cu07-clases-mvc.puml) | [`cu07-secuencia-prescribir-seguimiento.puml`](cu07-secuencia-prescribir-seguimiento.puml) |

Colores por capa, como en los diseños `01`–`11`: azul presentación (`#D6EAF8`), amarillo interfaces (`#FFF2CC`), verde dominio (`#D5E8D4`) y rosa persistencia (`#FCE4D6`).

Cada `.puml` lleva en su primera línea los metadatos de fase, iteración, versión, módulo, autora, fecha, issue y ADR.

## Importación en Visual Paradigm 18.1

Los `.puml` son la fuente versionada. Visual Paradigm no los importa directamente, así que los 12 diagramas se cargan en `SESCAM.vpp` con un fichero XML nativo de VP generado a partir de ellos, el mismo procedimiento (`ImportXML`) que usaron los demás módulos. Ese fichero no está en el repositorio: está en la carpeta del cliente Teamwork, `teamwork_client/projects/SESCAM/importar-modulo2/`.

1. Abrir `SESCAM.vpp` desde el cliente Teamwork y hacer `Team > Update` antes de importar.
2. `Project > Import > XML...` y seleccionar `modulo2-cu05-cu06-cu07.xml`. Si aparece la casilla `Import project properties`, desmarcarla.
3. Comprobar en el *Diagram Navigator* los diagramas `cu05-*`, `cu06-*` y `cu07-*`.
4. Exportar los `.png` (`Export > Image`) a esta misma carpeta con el mismo nombre que el `.puml`, y hacer `Team > Commit`.

Qué hace la importación:

- Reutiliza por identificador los actores, casos de uso, estereotipos y clases `es.uclm.esi.iso2.sescam...` que ya existen en el proyecto: no crea duplicados, no modifica los diagramas de otros módulos (solo el `06` del Módulo 2) y puede repetirse sin efectos.
- Crea los paquetes de análisis `Analisis_Modulo2_BCE/Analisis_CU05`, `Analisis_CU06` y `Analisis_CU07`, con el mismo criterio que el Módulo 5.
- Actualiza el diagrama global `06. Diseño - Módulo 2 Prescripción y Seguimiento` con `IPrescripcionAutorizadaService`, `IAuditoriaService` y sus relaciones, igual que `01-diseno/06-diseno-mod02-prescripcion-seguimiento.puml`.
- Añade la interfaz `IPrescripcionAutorizadaService` en `prescripcion/dominio`, actualiza los miembros de `PrescripcionService` y `PrescripcionController`, y renombra `guardarNuevaPrescripcion` a `construirNuevaPrescripcion` (`D-054`).

En la misma carpeta hay un `modulo2-cu05-cu06-cu07.xmi` (XMI 2.1) para `Project > Import > XMI...`. No debe usarse sobre `SESCAM.vpp`: el importador XMI reescribe las operaciones de las interfaces comunes, pierde los tipos genéricos (`List<...>`) de 37 operaciones y crea clases auxiliares (`java.util.List`, `LocalDateTime`). Solo sirve para un proyecto vacío o para otra herramienta UML.

Los 12 `.png` de esta carpeta y `01-diseno/06-diseno-mod02-prescripcion-seguimiento.png` se exportaron desde Visual Paradigm 18.1 después de importar `modulo2-cu05-cu06-cu07.xml` en una copia de `SESCAM.vpp` (09/12/2026).
