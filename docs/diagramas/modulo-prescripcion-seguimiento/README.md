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

1. Abrir `SESCAM.vpp` desde el cliente Teamwork y hacer `Team > Update` antes de importar.
2. `Tools > Code > Instant Reverse / Import PlantUML` (o `File > Import > PlantUML`) y seleccionar los `.puml` de esta carpeta.
3. Mover los diagramas importados al paquete del Módulo 2 y comprobar que los estereotipos `<<boundary>>`, `<<control>>` y `<<entity>>` se conservan.
4. Exportar los `.png` (`Export > Image`) a esta misma carpeta con el mismo nombre que el `.puml`, y hacer `Team > Commit`.

**Pendiente:** los `.png` todavía no están generados. También hay que regenerar `01-diseno/06-diseno-mod02-prescripcion-seguimiento.png`, porque su `.puml` se actualizó en `D-054`.
