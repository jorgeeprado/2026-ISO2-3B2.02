# Diagramas de Análisis y Diseño — Módulo 7 (`modulo-analitica-estadisticas`)

Modelado por caso de uso e iteración PUD (`CU-11`, `CU-16` y `CU-21`), alineado con Visual Paradigm (`SESCAM.vpp`) y con la misma estructura que el resto de módulos (casos de uso, clases de análisis BCE, clases de diseño MVC y secuencia):

| Caso de Uso | Iteración PUD | Casos de Uso | Análisis (`BCE`) | Diseño (`MVC`) | Secuencia |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **`CU-11`** Consultar estadísticas de prescripción médica | **It. 22** | [`cu11-casos-uso`](cu11-casos-uso.png) · [`.puml`](cu11-casos-uso.puml) | [`cu11-clases-analisis`](cu11-clases-analisis.png) · [`.puml`](cu11-clases-analisis.puml) | [`cu11-clases-mvc`](cu11-clases-mvc.png) · [`.puml`](cu11-clases-mvc.puml) | [`cu11-secuencia-estadisticas-prescripcion`](cu11-secuencia-estadisticas-prescripcion.png) · [`.puml`](cu11-secuencia-estadisticas-prescripcion.puml) |
| **`CU-16`** Informes operativos de ocupación, demoras y cancelaciones | **It. 23** | [`cu16-casos-uso`](cu16-casos-uso.png) · [`.puml`](cu16-casos-uso.puml) | [`cu16-clases-analisis`](cu16-clases-analisis.png) · [`.puml`](cu16-clases-analisis.puml) | [`cu16-clases-mvc`](cu16-clases-mvc.png) · [`.puml`](cu16-clases-mvc.puml) | [`cu16-secuencia-informe-operativo`](cu16-secuencia-informe-operativo.png) · [`.puml`](cu16-secuencia-informe-operativo.puml) |
| **`CU-21`** Estadísticas globales y cuadro de mando (`RNF-05`, `D-040`) | **It. 24** | [`cu21-casos-uso`](cu21-casos-uso.png) · [`.puml`](cu21-casos-uso.puml) | [`cu21-clases-analisis`](cu21-clases-analisis.png) · [`.puml`](cu21-clases-analisis.puml) | [`cu21-clases-mvc`](cu21-clases-mvc.png) · [`.puml`](cu21-clases-mvc.puml) | [`cu21-secuencia-cuadro-mando-global`](cu21-secuencia-cuadro-mando-global.png) · [`.puml`](cu21-secuencia-cuadro-mando-global.puml) |

Contrato implementado: `IAnaliticaEstadisticasService` (`modulo-common-interfaces`) mediante `AnaliticaEstadisticasServiceImpl`. Decisiones relacionadas: `D-039` (umbral JaCoCo), `D-040` (RBAC del cuadro global) y `D-041` (diagramas PlantUML versionados).
