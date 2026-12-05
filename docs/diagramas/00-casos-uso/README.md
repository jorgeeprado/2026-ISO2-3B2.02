# Diagrama Maestro de Casos de Uso SESCAM (`00-casos-uso/`)

![Diagrama Maestro de Casos de Uso SESCAM](casos-de-uso-sescam.png)

- **Fuente PlantUML:** [`casos-de-uso-sescam.puml`](casos-de-uso-sescam.puml)
- **Modelo origen:** Diagrama `Casos de Usos SESCAM` en `SESCAM.vpp` (Visual Paradigm 18.1), con los 24 casos de uso (`CU-01`–`CU-24`), especificaciones HTML/RADIT, etiquetas de Project Management (*Phase, Iteration, Status, Author*), herencia `Médico -> Paciente` (`RN-05`), `12` relaciones `<<include>>` y `2` `<<extend>>`.
- **Leyenda de estado en `develop`:**
  - Azul claro (`#D6EAF8`): Casos de uso implementados y verificados en CI (`23` CUs, incluido `CU-17` tras la PR `#96`).
  - Amarillo (`#FFF2CC`): `CU-01`, que estaba parcial cuando se exportó el diagrama (04/12). Se cerró el 05/12 con la PR `#108` (#106) y pasará a azul en la próxima exportación desde Visual Paradigm.
