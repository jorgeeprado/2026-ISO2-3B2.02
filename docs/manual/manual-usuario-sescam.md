# Manual de usuario — Portal Web SESCAM · Radiodiagnóstico e Imagen Médica

| | |
| :--- | :--- |
| **Versión del sistema** | `develop` @ `8063308` (11/12/2026). Las capturas son de `667a6a5` (04/12, integración E2E de la PR #84); las pantallas del portal no han cambiado desde entonces |
| **Fecha** | 04/12/2026 · revisado el 11/12/2026 |
| **Issue** | [#71](https://github.com/jorgeeprado/2026-ISO2-3B2.02/issues/71) — Manual de usuario (Transición, `v1.0.0`) |
| **Código de referencia** | [`SescamWebPortalServer`](../../frontend/src/main/java/es/uclm/esi/iso2/sescam/frontend/ui/SescamWebPortalServer.java), [`SescamClientView`](../../frontend/src/main/java/es/uclm/esi/iso2/sescam/frontend/ui/SescamClientView.java), [`SescamBackendGateway`](../../frontend/src/main/java/es/uclm/esi/iso2/sescam/frontend/client/SescamBackendGateway.java), [`SescamDemoApplication`](../../integracion-e2e/src/main/java/es/uclm/esi/iso2/sescam/integracion/SescamDemoApplication.java), [`SescamApplicationBootstrap`](../../integracion-e2e/src/main/java/es/uclm/esi/iso2/sescam/integracion/SescamApplicationBootstrap.java) |

> Todo lo que describe este manual se ha comprobado ejecutando el portal real sobre `develop`: las capturas son de esa ejecución y los mensajes de error son los que devuelve el sistema. Cuando una opción del menú todavía no tiene pantalla en el portal se indica expresamente (ver §6 y §10).

## Índice
1. [Qué es el portal y para quién es](#1-qué-es-el-portal-y-para-quién-es)
2. [Requisitos](#2-requisitos)
3. [Arrancar y detener el portal](#3-arrancar-y-detener-el-portal)
4. [La pantalla del portal](#4-la-pantalla-del-portal)
5. [Datos de demostración precargados](#5-datos-de-demostración-precargados)
6. [Guía por perfil](#6-guía-por-perfil)
7. [Recorrido completo de demostración (5 minutos)](#7-recorrido-completo-de-demostración-5-minutos)
8. [Uso avanzado: API JSON del portal](#8-uso-avanzado-api-json-del-portal)
9. [Mensajes de error](#9-mensajes-de-error)
10. [Limitaciones conocidas de esta versión](#10-limitaciones-conocidas-de-esta-versión)
11. [Comprobación automática](#11-comprobación-automática)
12. [Referencias](#12-referencias)

---

## 1. Qué es el portal y para quién es

El Portal Web SESCAM es la capa cliente del sistema de gestión del Servicio de Radiodiagnóstico (arquitectura cliente-servidor con acceso web, `RNF-11`). Desde una única página se recorren las operaciones principales de los **cuatro perfiles** del sistema:

| Perfil | Quién lo usa | Para qué |
| :--- | :--- | :--- |
| `PACIENTE` | Ciudadano con pruebas prescritas | Consultar sus citas, informes y notificaciones |
| `MEDICO` | Médico prescriptor o radiólogo | Prescribir pruebas, firmar informes y recibir alertas críticas |
| `ADMINISTRATIVO_ADMISION` | Personal de admisión | Gestionar agendas, listas de espera y citas |
| `ADMIN_SISTEMA` | Administrador del servicio | Catálogo de pruebas, auditoría y cuadro de mando |

El portal no guarda nada por sí mismo: cada botón llama a la API JSON del propio portal, que delega en `SescamBackendGateway`, la fachada que conecta con los 7 módulos del backend.

```mermaid
flowchart LR
    U["Usuario\n(navegador)"] -->|"botones / formularios"| P["Portal Web\nhttp://127.0.0.1:8080"]
    P -->|"JSON /api/*"| G["SescamBackendGateway"]
    G --> M["7 módulos del backend\n(citas, prescripción, informes,\nnotificaciones, usuarios,\ncatálogo, analítica)"]
```

## 2. Requisitos

| Requisito | Versión | Comprobación |
| :--- | :--- | :--- |
| JDK | 17 o superior | `java -version` |
| Maven | 3.8 o superior | `mvn -version` |
| Navegador | Cualquiera actual (Chrome, Edge, Firefox) | — |
| Puerto libre | `8080` por defecto (configurable) | — |

No hace falta base de datos ni conexión a Internet: los datos se guardan en memoria y los sistemas externos del hospital (SSO, admisión, PACS e HCE) están simulados.

## 3. Arrancar y detener el portal

Todos los comandos se ejecutan desde la raíz del repositorio.

### Opción A — Desde el IDE (recomendada)
1. Compila el proyecto: `mvn compile` (o deja que el IDE importe el proyecto Maven).
2. Abre `integracion-e2e/src/main/java/es/uclm/esi/iso2/sescam/integracion/SescamDemoApplication.java`.
3. Ejecuta su método `main` (**Run**).
4. En la consola aparece:
   ```text
   SESCAM Portal Web activo en: http://127.0.0.1:8080 (Ctrl+C para detener)
   ```
5. Abre **http://127.0.0.1:8080** en el navegador.

### Opción B — Desde la terminal

**Windows (PowerShell):**
```powershell
mvn clean compile
$cp = "integracion-e2e\target\classes;frontend\target\classes;modulo-common-interfaces\target\classes;backend\modulo-citas-agendas\target\classes;backend\modulo-prescripcion-seguimiento\target\classes;backend\modulo-realizacion-informes-dicom\target\classes;backend\modulo-notificaciones-calidad\target\classes;backend\modulo-usuarios-seguridad\target\classes;backend\modulo-catalogo-configuracion\target\classes;backend\modulo-analitica-estadisticas\target\classes"
java -cp $cp es.uclm.esi.iso2.sescam.integracion.SescamDemoApplication --port=8080
```

**Linux / macOS:**
```bash
mvn clean compile
CP="integracion-e2e/target/classes:frontend/target/classes:modulo-common-interfaces/target/classes:backend/modulo-citas-agendas/target/classes:backend/modulo-prescripcion-seguimiento/target/classes:backend/modulo-realizacion-informes-dicom/target/classes:backend/modulo-notificaciones-calidad/target/classes:backend/modulo-usuarios-seguridad/target/classes:backend/modulo-catalogo-configuracion/target/classes:backend/modulo-analitica-estadisticas/target/classes"
java -cp "$CP" es.uclm.esi.iso2.sescam.integracion.SescamDemoApplication --port=8080
```

### Opciones de arranque

| Opción | Efecto |
| :--- | :--- |
| *(sin opciones)* | Arranca en el puerto `8080` y queda a la espera |
| `--port=NNNN` | Arranca en el puerto indicado (por ejemplo `--port=8081`) |
| `--smoke` | Modo humo: arranca en un puerto libre aleatorio, imprime `SESCAM Demo Portal arrancado correctamente en modo humo: http://127.0.0.1:NNNNN` y se cierra solo. Sirve para comprobar que todo está bien cableado sin dejar nada abierto |

### Detener el portal
Pulsa **Ctrl+C** en la consola (o **Stop** en el IDE). Al detenerlo se pierden todos los datos creados durante la sesión; al volver a arrancar se cargan de nuevo los datos de demostración (§5).

### Si no arranca
| Síntoma | Causa | Solución |
| :--- | :--- | :--- |
| `java.net.BindException: Address already in use: bind` | El puerto ya está ocupado (otro portal abierto u otra aplicación) | Cierra la otra instancia o usa `--port=8081` |
| `ClassNotFoundException: ...SescamDemoApplication` | No se ha compilado o falta alguna carpeta en el classpath | Ejecuta `mvn clean compile` y copia el classpath completo |
| El navegador no carga la página desde otro equipo | El portal solo escucha en `127.0.0.1` | Ábrelo en el mismo equipo donde se ejecuta |

## 4. La pantalla del portal

![Pantalla inicial del portal con el perfil PACIENTE](img/manual-01-inicio-paciente.png)

La página tiene una **cabecera** y **cuatro paneles**:

| Zona | Contenido | Casos de uso |
| :--- | :--- | :--- |
| **Cabecera** | Selector **Perfil** con los cuatro roles. Al cambiarlo se recarga el menú del primer panel | `CU-18`, `RN-05` |
| **Panel 1 · Menú Activo y Catálogo** | Lista de opciones que corresponden al perfil elegido y botón **Ver Catálogo de Pruebas** | `CU-17`, `CU-18` |
| **Panel 2 · Prescribir Prueba y Lista de Espera** | Campo *ID Paciente*, selector de prioridad (`URGENTE`, `PREFERENTE`, `ORDINARIO`) y botones **Prescribir TAC Cráneo** y **Ver Lista Espera** | `CU-06`, `CU-15` |
| **Panel 3 · Agendas, Citas e Informes DICOM** | Botones **Turnos SALA-TAC-1**, **Firmar Informe Crítico (CU-09 + CU-24)** e **Historial PAC-1 (CU-03)** | `CU-14`, `CU-09`, `CU-24`, `CU-03` |
| **Panel 4 · Alertas, Auditoría RN-07 y Cuadro de Mando** | Botones **Alertas MED-1**, **Log Auditoría (RN-07)** y **Cuadro de Mando (CU-21)** | `CU-02`, `CU-19`, `CU-21` |

Debajo de los botones de cada panel hay un **recuadro oscuro de resultados**: muestra la respuesta del sistema en formato JSON. Cada pulsación sustituye el contenido anterior de ese recuadro.

> **Importante:** el selector **Perfil** cambia el menú que se muestra, pero no inicia sesión ni oculta botones. Los botones de los paneles 2 a 4 actúan siempre con las identidades de demostración `MED-1`, `RAD-1` y `ADMIN-1` (§10).

## 5. Datos de demostración precargados

Al arrancar, `SescamApplicationBootstrap.seedDemoData()` carga estos datos:

**Usuarios**

| ID | Usuario | Rol | Observaciones |
| :--- | :--- | :--- | :--- |
| `PAC-1` | `paciente1` | `PACIENTE` | Lucía Gómez Ruiz · CIP `CIP-CLM-0001` |
| `PAC-2` | `paciente2` | `PACIENTE` | Mateo Ruiz Pérez · CIP `CIP-CLM-0002` |
| `MED-1` | `dr.garcia` | `MEDICO` | Médico prescriptor que usan los botones del portal |
| `RAD-1` | `dr.rad` | `MEDICO` | Radiólogo que firma los informes |
| `ADM-1` | `admision1` | `ADMINISTRATIVO_ADMISION` | — |
| `ADMIN-1` | `admin.sescam` | `ADMIN_SISTEMA` | Identidad con la que se pide el cuadro de mando |

**Catálogo de pruebas activas**

| ID | Código | Nombre | Modalidad | Duración | Contraste | Consentimiento | Preparación |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `TAC-CRANEO` | `TAC-01` | TAC Craneal con Contraste | TAC | 30 min | Sí | Sí | Ayuno 4 h y analítica renal |
| `RX-TORAX` | `RX-01` | Radiografía de Tórax PA/Lat | RX | 15 min | No | No | Sin preparación previa |

**Agenda**: franja `AG-TAC-MANANA` en la sala `SALA-TAC-1` para **el día siguiente al arranque**, de 09:00 a 11:00, con cuatro turnos de 30 minutos. Los turnos se identifican como `AG-TAC-MANANA#09:00`, `AG-TAC-MANANA#09:30`, `AG-TAC-MANANA#10:00` y `AG-TAC-MANANA#10:30`.

**Analítica**: una solicitud (`SOL-DEMO-1`) y una cita realizada (`CITA-DEMO-1`) de ejemplo para que el cuadro de mando tenga datos.

La lista de espera, las citas, los informes y las notificaciones empiezan **vacíos**: se llenan con lo que hagas en el portal.

## 6. Guía por perfil

Cada perfil tiene su propio menú (definido en `SescamClientView`). Las tablas indican, para cada opción, el caso de uso que la implementa y **dónde se puede usar en esta versión**:

- **Portal**: hay un botón en la página.
- **API**: no hay botón, pero se puede llamar a la API del portal (§8).
- **Backend**: la operación existe en el sistema (`SescamBackendGateway`) y está probada con tests, pero todavía no tiene pantalla ni ruta web.

### 6.1 Paciente (`PACIENTE`)

| Opción del menú | CU | Dónde |
| :--- | :---: | :--- |
| 1. Mis Citas y Solicitudes | `CU-01` | **API**: `GET /api/citas?pacienteId=PAC-1` y `GET /api/prescripciones?pacienteId=PAC-1` |
| 2. Firma de Consentimiento y Checklist de Seguridad | `CU-22` | **Backend**: `firmarConsentimiento` |
| 3. Mis Informes e Imágenes Diagnósticas | `CU-03` | **Portal**: botón **Historial PAC-1 (CU-03)** |
| 4. Mis Notificaciones y Recordatorios | `CU-02` | **API**: `GET /api/notificaciones?usuarioId=PAC-1` |
| 5. Encuestas de Calidad e Incidencias | `CU-04` | **Backend**: `reportarIncidenciaOEncuesta` |

**Consultar mis informes (CU-03)**
1. Pulsa **Historial PAC-1 (CU-03)** en el panel 3.
2. El recuadro muestra los informes firmados del paciente `PAC-1` (identificador, estudio DICOM, hallazgos, si es crítico y estado `FIRMADO`). Si todavía no se ha firmado ninguno, aparece una lista vacía `[]`.

**Consultar mis notificaciones (CU-02)**
Cuando un radiólogo firma un informe del paciente, este recibe la notificación `INFORME_DISPONIBLE` ("Informe radiológico disponible"). Se consulta con `GET /api/notificaciones?usuarioId=PAC-1` (el botón **Alertas MED-1** del portal muestra solo las del médico).

**Consultar mis citas (CU-01)**
Una vez que admisión ha asignado una cita (§6.3), `GET /api/citas?pacienteId=PAC-1` devuelve la cita con su fecha y hora y el estado `PROGRAMADA`.

### 6.2 Médico (`MEDICO`)

| Opción del menú | CU | Dónde |
| :--- | :---: | :--- |
| 1. Prescribir Prueba Radiológica | `CU-06` | **Portal**: botón **Prescribir TAC Cráneo** |
| 2. Prescribir Seguimiento Periódico | `CU-07` | **Backend**: `prescribirSeguimientoPeriodico` |
| 3. Visor de Estudios DICOM e Informes | `CU-09` | **Portal**: botones **Firmar Informe Crítico** e **Historial PAC-1** |
| 4. Registro de Realización Técnica | `CU-10` | **Backend**: `registrarRealizacionPrueba` |
| 5. Emisión de Alertas por Hallazgo Crítico | `CU-24` | **Portal**: se emite al firmar un informe crítico; se ve con **Alertas MED-1** |
| 6. Cuadro de Estadísticas Clínicas | `CU-11` | **Backend**: `consultarEstadisticasMedico` |
| 7. Mis Citas Personales (Herencia Paciente RN-05) | `CU-01` | **API**: `GET /api/citas?pacienteId=<id>`, solo si el médico también está dado de alta como paciente (en los datos de demostración no lo está) |

Además, el médico puede consultar sus solicitudes (`CU-08`) con `GET /api/prescripciones?medicoId=MED-1`.

**Prescribir una prueba (CU-06) y enviarla a la lista de espera (CU-15)**
1. Elige el perfil **MEDICO** en la cabecera.
2. En el panel 2 escribe el identificador del paciente (`PAC-1` o `PAC-2`).
3. Elige la prioridad: `URGENTE`, `PREFERENTE` u `ORDINARIO`.
4. Pulsa **Prescribir TAC Cráneo**. El portal prescribe un TAC craneal (`TAC-CRANEO`) a nombre de `MED-1` y lo inscribe directamente en la lista de espera.
5. El recuadro muestra la respuesta: el identificador de la solicitud (`PRES-…`), el estado `PENDIENTE_CITACION`, la prioridad y `estadoListaEspera: EN_ESPERA`.

![Perfil MEDICO: menú, catálogo y prescripción URGENTE](img/manual-02-medico-prescripcion.png)

Si el paciente no existe, el sistema responde `No existe el paciente con identificador: …` y no se crea nada.

**Firmar un informe con hallazgo crítico (CU-09 + CU-24)**
1. Pulsa **Firmar Informe Crítico (CU-09 + CU-24)** en el panel 3.
2. El sistema, en un solo paso:
   - valida el estudio DICOM `1.2.840.10008.DEMO.1` en el PACS (simulado);
   - crea el informe del paciente `PAC-1` con el hallazgo "Hemorragia subdural aguda" y lo firma digitalmente a nombre del radiólogo `RAD-1`;
   - lo publica en la historia clínica electrónica (HCE, simulada);
   - envía una **alerta prioritaria** al médico prescriptor `MED-1` y una notificación de informe disponible al paciente.
3. El recuadro muestra el informe con `hallazgoCritico: true` y `estado: FIRMADO`.
4. Pulsa **Alertas MED-1** (panel 4) para ver la alerta: tipo `ALERTA_HALLAZGO_CRITICO`, título "ALERTA PRIORITARIA: hallazgo radiológico crítico".

![Informe crítico firmado y alerta recibida por MED-1](img/manual-04-informe-critico-alerta.png)

Cada pulsación crea un informe nuevo; todos aparecen después en **Historial PAC-1**.

### 6.3 Administrativo de admisión (`ADMINISTRATIVO_ADMISION`)

| Opción del menú | CU | Dónde |
| :--- | :---: | :--- |
| 1. Asignación y Reprogramación de Citas | `CU-13` | **API**: `POST /api/citas/asignar` (asignar). Reprogramar y cancelar: **Backend** |
| 2. Administración de Agendas Diarias | `CU-14` | **Portal**: botón **Turnos SALA-TAC-1** |
| 3. Gestión de Listas de Espera y Prioridades | `CU-15` | **Portal**: botón **Ver Lista Espera** |
| 4. Reasignación Inteligente de Huecos (<48h) | `CU-23` | **Backend**: `reasignarHuecoLiberado` |
| 5. Gestión de Altas y Bajas de Pacientes | `CU-12` | **Backend**: `registrarPaciente` |
| 6. Informes Operativos de Demoras y Ocupación | `CU-16` | **Backend**: `obtenerInformeDemoras` |

**Consultar la lista de espera (CU-15)**
1. Pulsa **Ver Lista Espera** en el panel 2.
2. Aparecen las solicitudes de TAC craneal pendientes de cita, con paciente, prioridad y estado `EN_ESPERA`. Se ordenan por prioridad clínica y, a igual prioridad, por orden de llegada (`RN-01`).

![Lista de espera tras una prescripción URGENTE](img/manual-03-lista-espera.png)

**Consultar la agenda de la sala (CU-14)**
1. Pulsa **Turnos SALA-TAC-1** en el panel 3.
2. Aparecen los turnos del día siguiente: hora de inicio y fin, estado (`LIBRE` u `OCUPADO`) y, si está ocupado, la cita que lo ocupa.

![Perfil ADMINISTRATIVO_ADMISION: menú y turnos de SALA-TAC-1](img/manual-06-administrativo-agenda.png)

**Asignar una cita a una solicitud en espera (CU-13)**
Esta operación no tiene botón; se hace con la API (§8). Necesitas el identificador de la solicitud (`PRES-…`, lo da la prescripción o la lista de espera) y el del turno:

```bash
curl -X POST -d "solicitudId=PRES-xxxx&turnoId=AG-TAC-MANANA%2309:00" http://127.0.0.1:8080/api/citas/asignar
```

- El carácter `#` del turno se escribe `%23`.
- En Windows PowerShell usa `curl.exe` en lugar de `curl`.
- Respuesta: la cita creada (`CITA-000001`, fecha y hora del turno, estado `PROGRAMADA`). A partir de ese momento el turno aparece `OCUPADO` en la agenda y la solicitud sale de la lista de espera.
- Si la solicitud no es la primera de la lista de espera, la regla `RN-01` obliga a justificarlo: añade `&motivo=...`. Sin motivo, el sistema responde `Asignar a una solicitud que no es la primera candidata (RN-01) exige motivo`.

### 6.4 Administrador del sistema (`ADMIN_SISTEMA`)

| Opción del menú | CU | Dónde |
| :--- | :---: | :--- |
| 1. Catálogo de Pruebas y Protocolos | `CU-17` | **Portal**: botón **Ver Catálogo de Pruebas** (consulta). Alta y modificación: **Backend** (`guardarTipoPrueba`) |
| 2. Administración de Usuarios y Roles RBAC | `CU-18` | **Backend**: `autenticar`, `verificarAcceso` |
| 3. Auditoría Médico-Legal de Accesos (Inmutable) | `CU-19` | **Portal**: botón **Log Auditoría (RN-07)** |
| 4. Supervisión de Conectores Hospitalarios (HCE/PACS) | `CU-20` | Sin pantalla. En esta versión los conectores están simulados |
| 5. Cuadro de Mando y Estadísticas Globales | `CU-21` | **Portal**: botón **Cuadro de Mando (CU-21)** |

**Consultar el catálogo (CU-17)**
Pulsa **Ver Catálogo de Pruebas** (panel 1). Muestra las pruebas activas con código, nombre, modalidad, duración y si requieren contraste (§5).

**Revisar la auditoría de accesos (CU-19, RN-07)**
Pulsa **Log Auditoría (RN-07)** (panel 4). Cada traza indica quién (`usuarioId`), sobre qué paciente, qué acción y sobre qué recurso, con fecha y hora. Acciones habituales:

| Acción | Cuándo se registra |
| :--- | :--- |
| `CREACION` | Alta de un paciente o creación de un informe |
| `LECTURA` / `LECTURA_HCE` | Consulta de la historia clínica o de antecedentes en la HCE |
| `FIRMA` | Firma digital de un informe |
| `VERIFICACION_RBAC_OK` / `VERIFICACION_RBAC_DENIED` | Comprobación de permisos antes de un acceso a datos clínicos |

Las trazas no se pueden modificar ni borrar desde el sistema. Para ver solo las de un paciente: `GET /api/auditoria?pacienteId=PAC-2`.

**Consultar el cuadro de mando (CU-21)**
Pulsa **Cuadro de Mando (CU-21)** (panel 4). Muestra los indicadores globales: total de solicitudes, tiempo medio de espera en días, citas programadas, realizadas y canceladas, porcentaje de cancelaciones, ocupación de agendas y solicitudes pendientes en lista de espera.

![Perfil ADMIN_SISTEMA: catálogo, historial y cuadro de mando](img/manual-05-admin-cuadro-mando.png)

El cuadro de mando exige el permiso `EXPORTAR_ESTADISTICAS`: el portal lo pide como `ADMIN-1`. Si se pide con otro usuario (`GET /api/cuadro-mando?usuarioId=PAC-1`) el sistema responde **403** `Acceso denegado: el usuario [PAC-1] no tiene permiso EXPORTAR_ESTADISTICAS`.

## 7. Recorrido completo de demostración (5 minutos)

Recorrido pensado para enseñar el sistema en la presentación final. Parte de un portal recién arrancado.

| Paso | Perfil | Acción | Resultado esperado |
| :---: | :--- | :--- | :--- |
| 1 | `PACIENTE` | Abre http://127.0.0.1:8080 | Menú de 5 opciones del paciente |
| 2 | `MEDICO` | Cambia el perfil y pulsa **Ver Catálogo de Pruebas** | Menú de 7 opciones; catálogo con `RX-TORAX` y `TAC-CRANEO` |
| 3 | `MEDICO` | `PAC-1`, prioridad `URGENTE`, **Prescribir TAC Cráneo** | Solicitud `PENDIENTE_CITACION`, `EN_ESPERA` |
| 4 | `MEDICO` | `PAC-2`, prioridad `ORDINARIO`, **Prescribir TAC Cráneo** | Segunda solicitud en espera |
| 5 | `ADMINISTRATIVO_ADMISION` | **Ver Lista Espera** | `PAC-1` (URGENTE) delante de `PAC-2` (ORDINARIO) |
| 6 | `ADMINISTRATIVO_ADMISION` | **Turnos SALA-TAC-1** | 4 turnos `LIBRE` de 09:00 a 11:00 |
| 7 | `ADMINISTRATIVO_ADMISION` | Asigna el turno de 09:00 a la solicitud de `PAC-1` (§6.3) | Cita `PROGRAMADA`; el turno pasa a `OCUPADO` y `PAC-1` sale de la lista |
| 8 | `MEDICO` | **Firmar Informe Crítico (CU-09 + CU-24)** | Informe `FIRMADO` con `hallazgoCritico: true` |
| 9 | `MEDICO` | **Alertas MED-1** | Alerta `ALERTA_HALLAZGO_CRITICO` |
| 10 | `PACIENTE` | **Historial PAC-1 (CU-03)** | El informe recién firmado |
| 11 | `ADMIN_SISTEMA` | **Log Auditoría (RN-07)** | Trazas `CREACION`, `FIRMA`, `LECTURA` y verificaciones RBAC |
| 12 | `ADMIN_SISTEMA` | **Cuadro de Mando (CU-21)** | Indicadores globales |

## 8. Uso avanzado: API JSON del portal

Todas las rutas devuelven JSON. Las peticiones `POST` envían los datos como formulario (`application/x-www-form-urlencoded`). Si un parámetro no se envía, se usa el valor por defecto de la tabla.

| Método y ruta | Parámetros (valor por defecto) | Respuesta correcta |
| :--- | :--- | :--- |
| `GET /` | — | Página HTML del portal |
| `GET /api/health` | — | `{"status":"UP","servicio":"SESCAM Portal Radiodiagnostico"}` |
| `GET /api/menu` | `rol` (`PACIENTE`) | Opciones de menú del rol |
| `GET /api/catalogo` | — | Pruebas activas del catálogo |
| `GET /api/prescripciones` | `pacienteId`; si no se indica, `medicoId` (`MED-1`) | Solicitudes del paciente o del médico |
| `POST /api/prescripciones` | `pacienteId` (`PAC-1`), `medicoId` (`MED-1`), `tipoPruebaId` (`TAC-CRANEO`), `prioridad` (`PREFERENTE`), `indicacion`, `justificacion` | **201**: solicitud creada e inscrita en lista de espera |
| `GET /api/agendas` | `tipo` `SALA` o `MEDICO` (`SALA`), `recursoId` (`SALA-TAC-1`), `fecha` `AAAA-MM-DD` (mañana) | Turnos del recurso ese día |
| `GET /api/lista-espera` | `tipoPruebaId` (`TAC-CRANEO`) | Entradas en espera, ordenadas según `RN-01` |
| `GET /api/citas` | `solicitudId`; si no se indica, `pacienteId` (`PAC-1`) | Citas de la solicitud o del paciente |
| `POST /api/citas/asignar` | `solicitudId` y `turnoId` (obligatorios), `motivo` | **201**: cita creada |
| `POST /api/informes/firmar` | `pacienteId` (`PAC-1`), `medicoPrescriptorId` (`MED-1`), `radiologoId` (`RAD-1`), `studyInstanceUID` (`1.2.840.10008.1`), `hallazgos`, `conclusion`, `critico` (`false`), `citaId` (`CITA-DEMO`) | **201**: informe creado y firmado |
| `GET /api/historial` | `pacienteId` (`PAC-1`) | Informes firmados del paciente |
| `GET /api/notificaciones` | `usuarioId` (`MED-1`) | Notificaciones y alertas del usuario |
| `GET /api/auditoria` | `pacienteId` (opcional) | Trazas de auditoría |
| `GET /api/cuadro-mando` | `usuarioId` (`ADMIN-1`) | Indicadores globales |

**Ejemplos** (en Windows PowerShell escribe `curl.exe`):

```bash
# Prescribir una radiografía de tórax ORDINARIA para PAC-2
curl -X POST -d "pacienteId=PAC-2&tipoPruebaId=RX-TORAX&prioridad=ORDINARIO" http://127.0.0.1:8080/api/prescripciones

# Agenda de la sala para una fecha concreta (en la demo solo hay turnos el día siguiente al arranque)
curl "http://127.0.0.1:8080/api/agendas?tipo=SALA&recursoId=SALA-TAC-1&fecha=2026-12-05"

# Firmar un informe NO crítico
curl -X POST --data-urlencode "pacienteId=PAC-2" --data-urlencode "studyInstanceUID=1.2.840.10008.DEMO.2" --data-urlencode "hallazgos=Sin hallazgos relevantes" http://127.0.0.1:8080/api/informes/firmar
```

## 9. Mensajes de error

Cuando algo falla, el recuadro de resultados (o la respuesta de la API) muestra `{"error":"<mensaje>"}` con uno de estos códigos:

| Código | Significado | Ejemplos reales |
| :---: | :--- | :--- |
| **400** | Datos no válidos o regla de negocio incumplida | `No existe el paciente con identificador: PAC-99` · `La solicitud NOEXISTE no está en espera o no es compatible con el turno …` · `Asignar a una solicitud que no es la primera candidata (RN-01) exige motivo` · `No enum constant …RolUsuario.ENFERMERO` (rol inexistente) · `El StudyInstanceUID [INVALIDO-1] no existe o no es válido en el servidor PACS` (estudio DICOM no válido, PR #107) |
| **403** | El usuario no tiene permiso | `Acceso denegado: el usuario [PAC-1] no tiene permiso EXPORTAR_ESTADISTICAS` |
| **404** | La ruta no existe | `Ruta no encontrada` |
| **405** | Método incorrecto (por ejemplo, abrir en el navegador una ruta que solo admite `POST`) | `Metodo no permitido` |
| **500** | Error interno no previsto | `{"error":"Error interno"}` o el mensaje de la excepción. En el recorrido de este manual no aparece ninguno |

## 10. Limitaciones conocidas de esta versión

1. **Sin inicio de sesión.** El selector **Perfil** solo cambia el menú mostrado. Los botones actúan con identidades fijas (`MED-1`, `RAD-1`, `ADMIN-1`) y el TAC craneal es la única prueba que se puede prescribir desde un botón (con la API se puede elegir cualquier prueba del catálogo). El control de permisos (RBAC) sí se aplica en el backend: por ejemplo, el cuadro de mando rechaza a usuarios sin permiso (§6.4).
2. **Opciones del menú sin pantalla.** Las marcadas como **Backend** en §6 (consentimiento, seguimiento periódico, realización técnica, estadísticas del médico, reprogramación y cancelación de citas, reasignación de huecos, altas de pacientes, informe de demoras, gestión de usuarios y conectores) están implementadas y probadas, pero el portal todavía no las expone.
3. **Datos en memoria.** Se pierden al detener el portal.
4. **Agenda solo para mañana.** La única franja precargada es la del día siguiente al arranque; cualquier otra fecha devuelve una lista vacía.
5. **Cuadro de mando sobre datos de ejemplo.** Los indicadores se calculan con los datos analíticos precargados (§5); en esta versión las prescripciones y citas hechas en el portal no los actualizan.
6. **Sistemas externos simulados.** SSO, admisión (SIS), PACS e HCE son simulaciones en memoria. El PACS simulado rechaza los `StudyInstanceUID` vacíos o que empiezan por `INVALIDO`.
7. **Acceso local.** El portal solo escucha en `127.0.0.1`.
8. **Sin recordatorio de cita.** Al asignar una cita no se envía el recordatorio de `CU-02` (`D-057`); en el buzón del paciente solo aparecen los avisos de informe disponible.

Ya no son limitaciones: desde el 05/12, un estudio DICOM no válido devuelve 400 en lugar de 500 (PR #107), y `GET /api/citas?pacienteId=` usa directamente `listarCitasPorPaciente` del Módulo 1, que ya recorre las solicitudes del paciente (PR #108, #106).

## 11. Comprobación automática

```bash
# Solo la suite End-to-End: 7 módulos reales, servidor HTTP, estudio DICOM no válido (400) y modo --smoke (4 tests)
mvn -pl integracion-e2e -am test -Dtest=SescamEndToEndIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false

# Verificación completa del proyecto: compilación, todos los tests y umbrales de cobertura JaCoCo
mvn -B verify
```

## 12. Referencias
- [README del proyecto](../../README.md) — compilación y estructura del repositorio.
- Wiki: [Demo Web y Guía de Ejecución](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Demo-Web-y-Ejecucion).
- [`docs/wiki-matriz-24-cdu.md`](../wiki-matriz-24-cdu.md) — matriz de los 24 casos de uso.
- [`CONTEXT.md`](../../CONTEXT.md) — reglas de negocio (`RN-01`…`RN-08`).
- [`DIAGNOSTICO_SESCAM.md`](../../DIAGNOSTICO_SESCAM.md) — estado del proyecto y deuda abierta.
