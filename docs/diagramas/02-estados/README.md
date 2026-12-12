# Máquinas de Estados del Dominio SESCAM (`02-estados/`)

Esta carpeta documenta las **7 máquinas de estados reales** identificadas en las enumeraciones y servicios de dominio de `develop` (`SESCAM.vpp` + PlantUML), superando la cobertura parcial inicial (donde únicamente se consideraban 3 estados) e incluyendo también `EstadoTurno`, `EstadoEntradaEspera`, `EstadoEnvio` (`D-009`/`D-043`) y `EstadoSolicitudCambio` (`CU-01`/`RN-02`):

| # | Enum / Entidad | Módulo(s) | Archivo PlantUML | Imagen PNG | Estados del enum |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **01** | `EstadoCita` | `common` / Módulo 1 & 7 | [`01-estado-cita.puml`](01-estado-cita.puml) | [`01-estado-cita.png`](01-estado-cita.png) | `SOLICITADA`, `PROGRAMADA`, `CONFIRMADA`, `REALIZADA`, `CANCELADA`, `REPROGRAMADA` |
| **02** | `EstadoSolicitud` | `common` / Módulo 1, 2 & 7 | [`02-estado-solicitud-prueba.puml`](02-estado-solicitud-prueba.puml) | [`02-estado-solicitud-prueba.png`](02-estado-solicitud-prueba.png) | `PENDIENTE_CITACION`, `CITADA`, `EN_CURSO`, `COMPLETADA`, `CANCELADA` |
| **03** | `EstadoInforme` | `common` / Módulo 3 | [`03-estado-informe-radiologico.puml`](03-estado-informe-radiologico.puml) | [`03-estado-informe-radiologico.png`](03-estado-informe-radiologico.png) | `BORRADOR`, `PENDIENTE_FIRMA`, `FIRMADO`, `ENMENDADO` |
| **04** | `EstadoTurno` | `common` / Módulo 1 (`CU-14`) | [`04-estado-turno-agenda.puml`](04-estado-turno-agenda.puml) | [`04-estado-turno-agenda.png`](04-estado-turno-agenda.png) | `LIBRE`, `OCUPADO`, `BLOQUEADO` |
| **05** | `EstadoEntradaEspera` | `common` / Módulo 1 (`CU-15`) | [`05-estado-entrada-espera.puml`](05-estado-entrada-espera.puml) | [`05-estado-entrada-espera.png`](05-estado-entrada-espera.png) | `EN_ESPERA`, `CITADA`, `RETIRADA` |
| **06** | `EstadoEnvio` | Módulo 4 (`CU-02`, `CU-24`) | [`06-estado-envio-notificacion.puml`](06-estado-envio-notificacion.puml) | [`06-estado-envio-notificacion.png`](06-estado-envio-notificacion.png) | `PENDIENTE`, `ENVIADA`, `PARCIAL`, `FALLIDA` |
| **07** | `EstadoSolicitudCambio` | Módulo 1 (`CU-01` / `RN-02`) | [`07-estado-solicitud-cambio.puml`](07-estado-solicitud-cambio.puml) | [`07-estado-solicitud-cambio.png`](07-estado-solicitud-cambio.png) | `PENDIENTE`, `ACEPTADA`, `RECHAZADA` |
