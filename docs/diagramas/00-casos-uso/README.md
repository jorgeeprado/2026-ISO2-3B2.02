# Diagrama Maestro de Casos de Uso SESCAM (`00-casos-uso/`)

![Diagrama Maestro de Casos de Uso SESCAM](casos-de-uso-sescam.png)

- **Fuente PlantUML:** [`casos-de-uso-sescam.puml`](casos-de-uso-sescam.puml)
- **Modelo origen:** Diagrama `Casos de Usos SESCAM` en [`SESCAM.vpp`](../SESCAM.vpp) (Visual Paradigm 18.1), con los 24 casos de uso (`CU-01`–`CU-24`), su especificación (descripción, precondiciones y postcondiciones, `D-056`), etiquetas de Project Management (*Phase, Iteration, Status, Author*), herencia `Médico -> Paciente` (`RN-05`), `12` relaciones `<<include>>` y `2` `<<extend>>`.
- **PNG exportado desde Visual Paradigm** el 11/12/2026 (Teamwork, rev. 23), en RGB con fondo blanco.
- **Leyenda:** los 24 casos de uso están implementados en `develop` y verificados en la CI (647 tests).
  - Azul claro (`#D6EAF8`): 23 casos de uso.
  - Cian claro (`#C0FFFF`): `CU-01`. Hasta el 04/12 iba en amarillo porque estaba parcial; se cerró el 05/12 con la PR `#108` (#106) y el 11/12 se recoloreó en VP. El tono distinto no indica ningún estado pendiente.
- **Especificación textual de cada caso de uso:** [wiki · Especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso).
