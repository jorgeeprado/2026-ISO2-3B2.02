# DECISIONS.md · Registro de Decisiones de Arquitectura y Diseño (ADR)

> **Asignatura:** Ingeniería del Software II (Curso 2026/27) — UCLM  
> **Equipo 3B2.02:** Jorge Prado, Javier Gómez-Lobo, Carlos de la Dueña, Pablo Sánchez, Marcos Díaz-Pavón, Inés Ballesteros, Pedro de la Fuente  
> **Enfoque Metodológico:** Spec-Driven Development (SDD) & Architecture-Centric Unified Process  

---

### D-001 · Herramientas y Agentes de IA para Soporte al Desarrollo
- **Fecha:** 13/10/2026 · **Iteración:** 0 (Fase de Inicio) · **Acta asociada:** Acta nº 1
- **Contexto:** Necesidad de seleccionar el entorno y agentes de IA para el desarrollo asistido (AI4SE) sin caer en el antipatrón del *vibe coding*, garantizando el rol del alumno como ingeniero auditor (*man-in-the-loop*).
- **Decisión:** VS Code con GitHub Copilot Chat (licencia académica UCLM) y Antigravity / Gemini CLI para modelado y revisión guiada por guardarraíles Markdown.
- **Alternativas consideradas:** Eclipse clásico sin IA (mayor coste de codificación manual); OpenCode (menor integración inicial con repositorios institucionales).
- **Motivo / Justificación:** Maximizar la productividad en tareas repetitivas y generación de tests conservando el control determinista de la arquitectura.
- **Consecuencias:** Coste de licencias 0 € para el proyecto. Obligación de mantener `CONTEXT.md` y `DECISIONS.md` actualizados como contexto persistente de los agentes.

---

### D-002 · Descomposición Arquitectónica Multimódulo Maven y Módulo de Interfaces
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Se requiere estructurar el sistema para 7 integrantes sin acoplamiento cruzado y cumpliendo el RNF-09. La propuesta P2 proponía 21 micro-módulos y P3 proponía 4 paquetes monolith.
- **Decisión:** Arquitectura de **8 submódulos Maven**: 1 módulo transversal de contratos (`modulo-common-interfaces`) y 7 módulos cohesivos de negocio.
- **Regla estricta:** Ningún módulo de negocio puede incluir en su `pom.xml` dependencias hacia otro módulo de negocio. Todos dependen únicamente de `modulo-common-interfaces`.
- **Alternativas consideradas:** Monolito en un único módulo Maven (alto riesgo de colisiones Git y dependencias circulares); 21 micro-módulos (excesiva sobreingeniería y fragmentación).
- **Motivo / Justificación:** Principio de Inversión de Dependencias (DIP) de SOLID. Permite desarrollo y pruebas unitarias 100% aisladas con Mocks/Stubs.
- **Consecuencias:** Modificaciones de contratos intermodulares deben pactarse y versionarse en `modulo-common-interfaces` antes de su uso.

---

### D-003 · Stack Tecnológico Base: Java 17 LTS, Maven y JUnit 5
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Selección de la versión del lenguaje, motor de construcción y framework de pruebas.
- **Decisión:** Java 17 LTS, Apache Maven 3.8+, JUnit Jupiter 5.10.2 y Mockito 5.11.0.
- **Alternativas consideradas:** Java 21 (posibles incompatibilidades con entornos de laboratorio antiguos); Java 8 (obsoleto).
- **Motivo / Justificación:** Cumplimiento de las directrices del claustro de profesores y compatibilidad completa con Visual Paradigm y herramientas de testing automatizado.
- **Consecuencias:** Código compatible con cualquier IDE (Eclipse, VS Code, IntelliJ IDEA). Cobertura obligatoria $\ge 80\%$ en lógica de negocio (RNF-10).

---

### D-004 · Correspondencia 1 RF : 1 Caso de Uso : 1 Iteración PUD
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Definición de la granularidad de la planificación del Proceso Unificado de Desarrollo para el Bloque 1.
- **Decisión:** Mapeo estricto y unívoco **1 Requisito Funcional = 1 Caso de Uso = 1 Iteración** (24 Casos de Uso en total: 21 del enunciado + 3 de valor añadido).
- **Alternativas consideradas:** Agrupar varios RFs en casos de uso compuestos (dificulta la trazabilidad y la imputación de costes por iteración).
- **Motivo / Justificación:** Facilita la trazabilidad directa entre la memoria teórica, los Issues en GitHub, el tablero Kanban y los commits.
- **Consecuencias:** 24 iteraciones intermedias entre la Iteración 0 (Infraestructura base) y la Iteración N (Integración y transición final).

---

### D-005 · Separación de la Citación Administrativa y Autogestión del Paciente (RN-02)
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Definir los límites de responsabilidad en la asignación de agendas para evitar confusiones de rol.
- **Decisión:** Mantener estrictamente separados `CU-01` (Autogestionar citas por el paciente, con carácter de solicitud) y `CU-13` (Gestionar citas definitivamente por el personal administrativo).
- **Motivo / Justificación:** Regla de negocio RN-02: solo el personal de Admisión tiene potestad legal y organizativa para consolidar huecos, reprogramaciones y cancelaciones.
- **Consecuencias:** El paciente solicita modificaciones que quedan en estado pendiente hasta la resolución del administrativo.

---

### D-006 · Herencia Funcional del Rol Médico respecto al Paciente (RN-05)
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Un facultativo también es usuario del servicio de salud y puede requerir atención médica radiológica personal.
- **Decisión:** En el modelo de seguridad RBAC (`IUsuariosSeguridadService`), el rol `MEDICO` hereda jerárquicamente las capacidades del rol `PACIENTE`.
- **Motivo / Justificación:** Simplifica el modelo de casos de uso y evita duplicación de cuentas o interfaces independientes para facultativos que son pacientes.
- **Consecuencias:** Todo caso de uso accesible por `PACIENTE` (CU-01 a CU-05, CU-22) es accesible de facto por `MEDICO` cuando actúa en calidad de usuario final.

---

### D-007 · Inmutabilidad y Sincronía del Log de Auditoría Clínica (RN-07 / RNF-06)
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Requisitos legales de protección de datos sanitarios (RGPD, LOPDGDD y ENS).
- **Decisión:** El registro de accesos en `IAuditoriaService` se realiza de forma **síncrona** en cada operación clínica (lectura de DICOM, redacción de informes) y la tabla de auditoría carece de operaciones de modificación (`UPDATE`) o borrado (`DELETE`).
- **Motivo / Justificación:** Garantizar el no repudio absoluto y la trazabilidad médico-legal de inspecciones a historias clínicas.
- **Consecuencias:** Casos de uso como CU-09 (Informes/DICOM) ejecutan un `<<include>>` mandatorio a CU-19 (Auditar acceso).

---

### D-008 · Bloqueo de Realización por Consentimiento y Seguridad Validado (RN-04 / CU-22)
- **Fecha:** 18/10/2026 · **Iteración:** 0 · **Acta asociada:** Acta nº 1
- **Contexto:** Riesgos clínicos graves derivados del uso de contrastes yodados (anafilaxia, daño renal) y campos magnéticos de RM (marcapasos o implantes férricos).
- **Decisión:** La ejecución técnica de pruebas en `IRealizacionInformesService` (`CU-10`) incluye obligatoriamente (`<<include>>`) la verificación del cuestionario de seguridad y consentimiento firmado (`CU-22`).
- **Motivo / Justificación:** Bloqueo sistemático a nivel de capa de dominio si `consentimientoPrevioValidado == false`.
- **Consecuencias:** Evita negligencias médicas y cumple los estándares de seguridad asistencial hospitalaria.

---

### D-009 · Despacho desacoplado y estados de notificación (CU-02.1)
- **Fecha:** 07/11/2026 · **Iteración:** 14 · **Responsable:** Marcos Díaz-Pavón Romero
- **Contexto:** Los recordatorios e informes deben despacharse por más de un canal sin dependencias directas de los módulos de citación o informes.
- **Decisión:** `NotificacionesCalidadService` recibe canales mediante `ICanalNotificacion`, trabaja únicamente con IDs y DTOs comunes y registra los estados `PENDIENTE`, `ENVIADA`, `PARCIAL` o `FALLIDA`. Se intentan todos los canales configurados; cualquier fallo se persiste y se propaga como `NotificacionDispatchException`.
- **Motivo / Justificación:** Inversión de dependencias y trazabilidad explícita de entregas parciales o fallidas.
- **Consecuencias:** El repositorio en memoria sirve como adaptador inicial; los canales reales y una persistencia duradera requieren adaptadores de infraestructura posteriores.

### D-010 · Consulta y persistencia de notificaciones (CU-02.2)
- **Fecha:** 07/11/2026 · **Iteración:** 15
- **Contexto:** CU-02.2 requiere consulta REST filtrada por usuario, fecha y estado de lectura, además de persistir el marcado como leído.
- **Decisión:** El módulo expone la API con Spring Web y usa Spring Data JPA como adaptador de persistencia. H2 se limita a las pruebas; la aplicación integradora configura su datasource. `INotificacionRepository` conserva la abstracción de dominio y el adaptador en memoria se mantiene para pruebas unitarias. El identificador numérico de persistencia se expone aparte del identificador público `String` ya existente.
- **Motivo / Justificación:** Cumplir el contrato de CU-02.2 sin romper la compatibilidad del DTO utilizado por CU-02.1.
- **Consecuencias:** La aplicación integradora debe configurar el datasource de producción y al menos un canal de notificación para habilitar el envío; sin canales, las consultas siguen disponibles y los envíos fallan explícitamente.

### D-011 · Reutilización de `AgendaMedicaDTO` como franja y tipo de recurso separado (CU-14)
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-14 gestiona agendas de médicos y salas. `AgendaMedicaDTO` ya representa una franja (recurso, fecha, horas, intervalo) y lo consume CU-16 (`modulo-analitica-estadisticas`); añadirle un campo cambiaría su constructor canónico y rompería otro módulo.
- **Decisión:** La franja es `AgendaMedicaDTO` sin modificar; su campo `idMedico` se interpreta como identificador de recurso. El tipo viaja aparte en el nuevo enum `TipoRecurso { MEDICO, SALA }` y se persiste junto a la franja (`FranjaRegistro`). Los métodos heredados de `AgendaService` (`crearAgenda`, `listarAgendasPorMedico`) asumen `MEDICO`.
- **Motivo / Justificación:** Reutilizar el DTO existente sin duplicar conceptos (un `FranjaAgendaDTO` nuevo) ni romper CU-16 (añadir `tipoRecurso` al record).
- **Consecuencias:** Un mismo identificador puede usarse como médico y como sala sin colisión. Si se versiona `AgendaMedicaDTO`, el tipo podría integrarse en él.

### D-012 · Contratos de CU-14 separados por cliente (ISP) y generación de turnos
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** La administración de agendas (Admisión) y la reserva de huecos que hará la citación (CU-13) tienen clientes distintos.
- **Decisión:** Se añaden a `modulo-common-interfaces` `GestionAgendaService extends AgendaService` (franjas, consulta de agenda, bloqueos), `DisponibilidadAgendaService` (huecos libres, `obtenerTurno`, `ocuparTurno`, `liberarTurno`), `TurnoAgendaDTO` y `EstadoTurno { LIBRE, OCUPADO, BLOQUEADO }`, sin prefijo `I` como `AgendaService`/`CitaService`. `AgendaServiceImpl` implementa ambas. Cada franja genera ⌊(fin − inicio) / intervalo⌋ turnos (mismo cálculo de capacidad que CU-16); los minutos sobrantes no generan turno y una franja que no admite al menos un turno se rechaza. El identificador del turno es determinista: `idAgenda + "#" + HH:mm`.
- **Motivo / Justificación:** Principio de segregación de interfaces y coherencia con las métricas de ocupación de CU-16.
- **Consecuencias:** CU-13 dependerá solo de `DisponibilidadAgendaService`.

### D-013 · Prohibición de solapes por recurso y fecha
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-14 exige que no existan franjas solapadas de un mismo recurso en una misma fecha.
- **Decisión:** Dos franjas del mismo `TipoRecurso`, recurso y fecha no pueden solaparse. Los intervalos son semiabiertos `[inicio, fin)`, por lo que franjas contiguas (09:00–10:00 y 10:00–11:00) son válidas. Se valida en alta, modificación y `crearAgenda`. Se lanza `IllegalArgumentException` para datos inválidos o identificadores inexistentes e `IllegalStateException` para conflictos de negocio (solape, estado de turno incompatible).
- **Motivo / Justificación:** Usar excepciones estándar evita crear excepciones compartidas nuevas en `modulo-common-interfaces`.
- **Consecuencias:** Los clientes distinguen errores de entrada y conflictos de negocio por el tipo de excepción.

### D-014 · Integridad entre agenda y citas al modificar, eliminar o bloquear
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** Las franjas y turnos de CU-14 serán referenciados por las citas de CU-13.
- **Decisión:** Una franja con algún turno `OCUPADO` no puede modificarse ni eliminarse, y un turno `OCUPADO` no puede bloquearse: antes debe reprogramarse o cancelarse la cita (CU-13). Al modificar una franja se regeneran sus turnos conservando los bloqueos (y su motivo) de los turnos que empiezan a la misma hora. Por compatibilidad con el contrato previo, `crearAgenda` con un identificador existente se trata como modificación; `crearFranja` lo rechaza.
- **Motivo / Justificación:** Evitar citas huérfanas y no perder bloqueos al reajustar horarios.
- **Consecuencias:** Ninguna operación de CU-14 deja citas apuntando a turnos inexistentes.

### D-015 · Bloqueos y desbloqueos con motivo obligatorio
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-14 requiere registrar el motivo de cada bloqueo o desbloqueo de turnos.
- **Decisión:** `bloquearTurno`, `desbloquearTurno` y `bloquearFranja` exigen motivo no vacío, que se guarda en `TurnoAgendaDTO.motivo` (solo el último). Solo se bloquean turnos `LIBRE` y solo se desbloquean turnos `BLOQUEADO`; `bloquearFranja` bloquea únicamente los turnos libres y devuelve los afectados.
- **Motivo / Justificación:** Trazabilidad mínima del estado del turno sin introducir un registro de eventos.
- **Consecuencias:** No se mantiene historial de bloqueos; si se exige trazabilidad completa, deberá añadirse un registro de eventos de agenda.

### D-016 · Persistencia en memoria y cobertura con JaCoCo en `modulo-citas-agendas`
- **Fecha:** 10/11/2026 · **Iteración:** 4 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** El módulo debe seguir MVC con persistencia simulada y cumplir RNF-10 (cobertura > 80 %).
- **Decisión:** Persistencia mediante DAOs en memoria (`IFranjaRepository`/`FranjaRepositoryInMemory`, `ITurnoRepository`/`TurnoRepositoryInMemory`) inyectados por constructor en `AgendaServiceImpl`. JaCoCo 0.8.12 en el pom del módulo con umbral ≥ 80 % de instrucciones, igual que `modulo-notificaciones-calidad`.
- **Motivo / Justificación:** Aislar el dominio con mocks en las pruebas y verificar la cobertura en cada `mvn test`.
- **Consecuencias:** La validación oficial se realiza con JDK 17 (D-003); no se añaden ajustes de Mockito para versiones posteriores del JDK.

### D-017 · Entrada de lista de espera como copia de la prescripción (CU-15)
- **Fecha:** 10/11/2026 · **Iteración:** 7 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-15 necesita la prioridad clínica y la fecha de prescripción de cada solicitud. `SolicitudPruebaDTO` es un POJO mutable que pertenece al módulo de prescripción, y `EstadoSolicitud` describe el ciclo de vida de la prescripción, no el de la lista de espera.
- **Decisión:** `inscribir` recibe el `SolicitudPruebaDTO` completo, que debe estar `PENDIENTE_CITACION`, y copia sus datos en el nuevo record `EntradaListaEsperaDTO`, identificado por `idSolicitud`. `SolicitudPruebaDTO.fechaSolicitud` se toma como fecha de prescripción. La entrada tiene su propio estado, el nuevo enum `EstadoEntradaEspera { EN_ESPERA, CITADA, RETIRADA }`. Hay una lista por `tipoPruebaId`.
- **Motivo / Justificación:** Que un cambio externo en el DTO no altere el orden sin pasar por el servicio, cumplir RNF-09 sin depender de `IPrescripcionService` (aún sin implementar) y no confundir la retirada de la lista con la cancelación de la prescripción.
- **Consecuencias:** Los cambios de prioridad se hacen con `cambiarPrioridad`. Si el módulo de prescripción modifica la solicitud, la lista no se actualiza por sí sola.

### D-018 · Orden de la lista de espera según RN-01
- **Fecha:** 10/11/2026 · **Iteración:** 7 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** RN-01 ordena por prioridad clínica (`URGENTE` > `PREFERENTE` > `ORDINARIO`) y, a igual prioridad, FIFO por fecha de prescripción.
- **Decisión:** El comparador `OrdenListaEspera` ordena por rango explícito de prioridad, después por fecha de prescripción (de más antigua a más reciente), después por fecha de inscripción y, por último, por `idSolicitud`. Un cambio de prioridad o una reincorporación conservan la fecha de prescripción y la de inscripción.
- **Motivo / Justificación:** Un orden siempre igual y comprobable en los tests, sin depender del `ordinal()` del enum `Prioridad`.
- **Consecuencias:** Una solicitud que cambia de prioridad se coloca en el nuevo nivel según su antigüedad real, y una cita cancelada no hace perder la posición.

### D-019 · Contratos de CU-15 separados por cliente (ISP)
- **Fecha:** 10/11/2026 · **Iteración:** 7 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** Admisión mantiene las listas, mientras que la citación (CU-13) y la reasignación de huecos (CU-23) solo necesitan candidatos y cambios de estado.
- **Decisión:** Se añaden a `modulo-common-interfaces` `GestionListaEsperaService` (inscribir, cambiar prioridad, retirar, consultar lista y posición, obtener entrada) y `CandidatosListaEsperaService` (proponer candidatos para un turno, marcar como citada, reincorporar), sin prefijo `I`. `ListaEsperaServiceImpl` implementa ambas.
- **Motivo / Justificación:** Principio de segregación de interfaces, igual que en D-012.
- **Consecuencias:** CU-13 y CU-23 dependerán solo de `CandidatosListaEsperaService`.

### D-020 · Los huecos de CU-15 se obtienen de las agendas de CU-14
- **Fecha:** 10/11/2026 · **Iteración:** 7 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-15 gestiona huecos, pero los turnos ya los modela CU-14, y la asignación formal del hueco corresponde a CU-13 (RN-02).
- **Decisión:** Los huecos son los turnos `LIBRE` de `DisponibilidadAgendaService`; no hay un modelo de huecos propio. Una entrada es compatible con un turno si su `tipoPruebaId` coincide con el `idPruebaAsociada` de la franja del turno (`AgendaService.obtenerAgendaPorId`); si la franja no tiene prueba asociada (nula o vacía), admite cualquier prueba. `proponerCandidatos` no reserva ni ocupa el turno. La ventana de 48 h y la reasignación automática quedan para CU-23.
- **Motivo / Justificación:** Evitar duplicar el modelo de turnos y no invadir CU-13 ni CU-23.
- **Consecuencias:** CU-15 depende de los contratos de CU-14, por lo que su rama parte de la de CU-14. CU-13 debe llamar a `marcarCitada` al consolidar la cita y a `reincorporar` al cancelarla.

### D-021 · Persistencia en memoria, errores y trazabilidad de la lista de espera
- **Fecha:** 10/11/2026 · **Iteración:** 7 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** El módulo sigue MVC con persistencia simulada y debe cumplir RNF-10.
- **Decisión:** Persistencia mediante `IListaEsperaRepository`/`ListaEsperaRepositoryInMemory`, inyectado por constructor junto con un `Clock` para la fecha de inscripción. Errores como en D-013: `IllegalArgumentException` para datos inválidos, duplicados o identificadores inexistentes, e `IllegalStateException` para estados incompatibles. Las entradas no se borran: retirar las deja en `RETIRADA` y una solicitud ya inscrita no puede volver a inscribirse. Cambio de prioridad, retirada y reincorporación exigen motivo; solo se guarda el último, como en D-015.
- **Motivo / Justificación:** Coherencia con CU-14 y pruebas deterministas.
- **Consecuencias:** No hay historial de cambios de prioridad; si se exige trazabilidad completa, deberá añadirse un registro de eventos de la lista de espera.

### D-022 · Contratos de CU-13 y contratos de citas heredados
- **Fecha:** 10/11/2026 · **Iteración:** 8 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** `ICitasAgendasService` mezcla CU-01, CU-08, CU-13 y CU-23, nadie lo implementa y asigna citas con fecha, hora y sala libres, sin pasar por los turnos de agenda. `CitaService`/`CitaServiceImpl` es un CRUD que permite crear citas sin turno ni lista de espera.
- **Decisión:** Se añaden a `modulo-common-interfaces` `CitacionAdministrativaService` (asignar, reprogramar y cancelar citas) y `ConsultaCitasService` (consulta de solo lectura), sin prefijo `I` y separados por cliente. `CitacionServiceImpl` implementa ambas. `ICitasAgendasService`, `CitaService` y `CitaServiceImpl` se consideran **heredados**: no se modifican ni se usan en CU-13.
- **Motivo / Justificación:** Principio de segregación de interfaces y garantizar RN-02 obligando a que toda cita ocupe un turno de CU-14 y salga de la lista de espera de CU-15.
- **Consecuencias:** Mientras convivan, el almacén oficial de citas es el de `CitacionServiceImpl`. Retirar los contratos heredados queda pendiente de acuerdo del equipo.

### D-023 · Enlace entre cita y turno en la persistencia
- **Fecha:** 10/11/2026 · **Iteración:** 8 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** `CitaDTO` no tiene identificador de turno, y modificarlo afectaría a CU-16 (`modulo-analitica-estadisticas`).
- **Decisión:** `CitaRegistro(cita, idTurno, motivoAsignacion, motivoReprogramacion)` se guarda en `ICitaRepository`/`CitaRepositoryInMemory` con copias defensivas, porque `CitaDTO` es mutable. Cada cita ocupa un único turno: `fechaHora` y `duracionMinutos` se toman del turno; si el turno es de sala se informa `salaId`, y si es de médico `medicoRadiologoId`; el otro campo queda a `null`. Los identificadores son legibles (`CITA-000001`) y los genera un `Supplier<String>` inyectado.
- **Motivo / Justificación:** Mismo enfoque que D-011 para no modificar contratos existentes.
- **Consecuencias:** Una cita no reserva a la vez sala y radiólogo; si se exige, habrá que ampliar el modelo.

### D-024 · Orquestación de CU-13 con compensación
- **Fecha:** 10/11/2026 · **Iteración:** 8 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** Asignar, reprogramar y cancelar modifican el turno (CU-14), la lista de espera (CU-15) y la cita, sin transacciones entre servicios.
- **Decisión:** Las validaciones se hacen antes de modificar nada. Después:
  - **Asignar:** `ocuparTurno` → `marcarCitada` → guardar la cita.
  - **Reprogramar:** `ocuparTurno` (nuevo) → `liberarTurno` (antiguo) → guardar la cita.
  - **Cancelar:** `liberarTurno` → `reincorporar` → guardar la cita.
  
  Si falla un paso, se deshacen los anteriores en orden inverso y se relanza la excepción original. Si una compensación falla, su excepción se añade como suprimida y se continúa con las demás.
- **Motivo / Justificación:** Primero se asegura el recurso escaso (el turno) y lo último es la persistencia propia.
- **Consecuencias:** Si falla también una compensación puede quedar un estado inconsistente, detectable por la excepción suprimida.

### D-025 · Estados de la cita, de la lista de espera y de la solicitud
- **Fecha:** 10/11/2026 · **Iteración:** 8 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Decisión:**
  - Asignar crea la cita `PROGRAMADA` y la entrada de la lista pasa a `CITADA`.
  - Reprogramar mantiene la cita `PROGRAMADA` (también si estaba `CONFIRMADA`) con la nueva fecha y hora; la lista no cambia.
  - Cancelar deja la cita `CANCELADA` con motivo y siempre reincorpora la solicitud a la lista conservando su antigüedad (RN-01).
  - Solo las citas `PROGRAMADA` o `CONFIRMADA` se pueden reprogramar o cancelar.
  - CU-13 **no modifica `EstadoSolicitud`**: pertenece al módulo de prescripción y no hay contrato para cambiarlo (RNF-09).
- **Motivo / Justificación:** CU-16 cuenta como ocupadas las citas `PROGRAMADA`, `CONFIRMADA` y `REALIZADA`, pero no las `REPROGRAMADA`.
- **Consecuencias:** La solicitud sigue `PENDIENTE_CITACION` en el módulo de prescripción y en CU-16 aunque tenga cita. Queda pendiente acordar con Inés y Pablo un contrato para actualizarla.

### D-026 · RN-01 y RN-02 en la asignación
- **Fecha:** 10/11/2026 · **Iteración:** 8 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Decisión:**
  - Al asignar se consultan los candidatos del turno sin límite (`Integer.MAX_VALUE`), para que ninguna solicitud quede fuera aunque esté al final de la lista.
  - Se puede asignar cualquier candidato compatible; si no es el primero según RN-01, el motivo es obligatorio y se guarda en `CitaRegistro.motivoAsignacion`.
  - No se asignan ni reprograman citas en turnos que ya han empezado según el `Clock` inyectado; cancelar se permite en cualquier cita activa.
  - RN-02 se garantiza porque solo `CitacionAdministrativaService` ocupa o libera turnos por citas y marca entradas como citadas. La comprobación de roles corresponde a CU-18.
- **Consecuencias:** Los saltos de orden quedan trazados, pero solo se guarda el motivo de la asignación y el de la última reprogramación.

### D-027 · Consulta de solicitudes y disponibilidad de agendas (CU-08)
- **Fecha:** 11/11/2026 · **Iteración:** 10 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** CU-08 debe mostrar al médico sus solicitudes y los huecos disponibles sin duplicar la regla de disponibilidad de CU-14 ni acoplar módulos de negocio.
- **Decisión:** `ConsultaSolicitudesAgendasServiceImpl` consulta las solicitudes mediante `IPrescripcionService` y delega los huecos libres en `DisponibilidadAgendaService.consultarHuecosLibres`. CU-08 no mantiene un repositorio propio de agendas y devuelve copias defensivas de los DTO mutables de solicitud.
- **Motivo / Justificación:** Reutilizar el contrato común de CU-14 mantiene una única fuente de verdad para el estado y filtrado de turnos, y cumple RNF-09.
- **Consecuencias:** Por D-025, CU-13 no modifica `EstadoSolicitud`; por tanto, una solicitud ya citada puede seguir apareciendo como `PENDIENTE_CITACION` en CU-08. CU-08 muestra el estado recibido de prescripción y no lo infiere ni lo modifica. Cualquier sincronización futura requiere un contrato acordado con el módulo de prescripción.

### D-028 a D-030 · Numeración sin uso
- **Fecha:** 11/12/2026 (aclaración) · **Responsable:** Jorge Prado Novillo (coordinación SCMP, `D-036`)
- **Contexto:** El registro salta de `D-027` a `D-031`. Los números `D-028` y `D-029` se escribieron el 12/11/2026 en un borrador de `CU-01` (commit `58212fb`), que entró en `DECISIONS.md` con marcas de conflicto y se retiró en el commit siguiente (`e9a6a4c`). Describían una autogestión de citas con `SolicitudCambioCitaDTO` en el módulo común que no llegó al código. `D-030` no se llegó a usar.
- **Decisión:** Se dejan los tres números sin asignar para no reutilizar identificadores que aparecen en el historial de Git.
- **Consecuencias:** `CU-01` se cerró el 05/12 con la PR #108 (#106): `listarCitasPorPaciente` recorre las solicitudes del paciente y las solicitudes de cambio o cancelación se guardan como `SolicitudCambioRegistro` dentro del Módulo 1, sin tocar el contrato común.

---

### D-031 · Reasignación de huecos liberados (CU-23)
- **Fecha:** 12/11/2026 · **Iteración:** 17 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** Al cancelar una cita, CU-13 libera el turno y reincorpora la solicitud a la lista de espera. CU-23 permite ofrecer explícitamente ese hueco a otra solicitud compatible sin alterar RNF-09 ni duplicar la persistencia de CU-13.
- **Decisión:**
  - Solo se consideran turnos cuyo inicio sea estrictamente posterior al instante actual y estrictamente anterior a las 48 horas siguientes, calculados con el `Clock` inyectado. Se excluyen el instante exacto de 48 horas y los turnos ya empezados.
  - Se excluye de la selección la solicitud cancelada, aunque `cancelarCita` ya la haya reincorporado a la lista de espera.
  - Se conserva el orden de candidatos de RN-01. Si se selecciona una solicitud distinta del primer candidato, se proporciona el motivo obligatorio exigido por RN-01/RN-02.
  - La persistencia se realiza únicamente mediante `CitacionAdministrativaService.asignarCita` (CU-13). Si falla, se propaga el error y no se intenta asignar a otro candidato.
  - La invocación de CU-23 es explícita y no está enlazada automáticamente a `cancelarCita`.
- **Motivo / Justificación:** Mantener una ventana temporal determinista, respetar el orden clínico, y asegurar que la ocupación del turno y la actualización de la lista sigan bajo la única vía administrativa de CU-13.
- **Consecuencias:** Si no hay candidatos elegibles, el hueco permanece libre. La cancelación por sí sola no inicia la reasignación; el cliente debe invocar CU-23 expresamente.

### D-032 · Reestructuración física de la arquitectura Cliente-Servidor (Frontend / Backend)
- **Fecha:** 22/11/2026 · **Iteración:** 18 · **Responsables:** Jorge Prado Novillo (Coordinador)
- **Contexto:** La profesora de prácticas requiere reflejar explícitamente en la estructura física del repositorio la arquitectura Cliente-Servidor exigida en el enunciado y en `RNF-11`, evitando la disposición plana previa de los submódulos en la raíz.
- **Decisión:**
  - Se reorganiza el repositorio en tres bloques jerárquicos principales:
    1. `modulo-common-interfaces/`: Se mantiene en la raíz como capa transversal compartida de contratos (DTOs, Enums, Interfaces de Servicios y Puertos) entre Cliente y Servidor (RNF-09).
    2. `backend/`: Nuevo módulo contenedor POM (`backend/pom.xml`) que agrupa y gestiona los 7 submódulos de negocio del servidor (`modulo-analitica-estadisticas`, `modulo-catalogo-configuracion`, `modulo-citas-agendas`, `modulo-notificaciones-calidad`, `modulo-prescripcion-seguimiento`, `modulo-realizacion-informes-dicom` y `modulo-usuarios-seguridad`).
    3. `frontend/`: Nuevo submódulo JAR que modela la capa Cliente del sistema, compuesto por `SescamBackendGateway` (gateway desacoplado) y `SescamClientView` (vistas de usuario por rol).
  - **Aislamiento estricto de dependencias:** `frontend` depende ÚNICAMENTE de `modulo-common-interfaces` (y dependencias de test JUnit 5 / Mockito). Se prohíbe cualquier acoplamiento directo entre `frontend` y las implementaciones de `backend/`.
  - Se eliminó el fichero huérfano sin uso `EstadoDetalleSolicitudDTO.java` (0 bytes).
- **Motivo / Justificación:** Cumplimiento normativo estricto de `RNF-11` (Cliente-Servidor) y `RNF-09` (Desacoplamiento e inversión de dependencias), facilitando despliegues independientes y clientes multicanal (Web, Escritorio, Móvil).
- **Consecuencias:** Las rutas relativas de los submódulos de negocio cambian a `backend/<submodulo>`. Los paquetes Java internos `es.uclm.esi.iso2.sescam.*` se mantienen intactos, sin ninguna regresión en la lógica de negocio ni en los tests unitarios.

### D-033 · Alerta prioritaria por hallazgo radiológico crítico (CU-24 / RN-06)
- **Fecha:** 27/11/2026 · **Iteración:** 18 · **Responsable:** Marcos Díaz-Pavón Romero
- **Contexto:** RN-06 exige que, si el radiólogo marca un hallazgo crítico inesperado, el sistema avise de forma síncrona, prioritaria y multicanal al facultativo prescriptor. El contrato `INotificacionesCalidadService.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta)` ya existía en `modulo-common-interfaces`.
- **Decisión:**
  - `NotificacionesCalidadService.emitirAlertaHallazgoCritico` reutiliza el mismo flujo de despacho de CU-02.1 (D-009): persiste la alerta como `PENDIENTE`, la envía por **todos** los canales `ICanalNotificacion` en la misma llamada (síncrona) y registra `ENVIADA`, `PARCIAL` o `FALLIDA`. Tipo `ALERTA_HALLAZGO_CRITICO`, destinatario el prescriptor y `referenciaEntidadId` el informe.
  - Los tres parámetros son obligatorios; si falta alguno → `IllegalArgumentException`, sin persistir ni despachar. Un detalle de más de 2000 caracteres se recorta con `…` en lugar de rechazarse, para no perder el aviso (la columna `mensaje` admite 4000 y el texto completo está en el informe).
  - Si algún canal falla se propaga `NotificacionDispatchException`; sin canales configurados, `IllegalStateException`. No se silencia ningún fallo: en una alerta clínica el emisor debe saber que el aviso no llegó completo.
  - REST: `POST /api/notificaciones/alertas-hallazgo-critico` (201). Errores: 400 datos inválidos, 502 fallo de canal (con `notificacionId` y `estadoEnvio`), 503 sin canales.
  - No se deduplican alertas: cada invocación es un aviso nuevo y trazable.
- **Relación `<<extend>>` con CU-09:** CU-24 se dispara desde CU-09 (módulo 3, Jorge Prado). Por RNF-09 el módulo 3 no depende de este módulo, sino del contrato común: al firmar o guardar un informe con `informe.isHallazgoCritico() == true`, `RealizacionInformesService` debe invocar `INotificacionesCalidadService.emitirAlertaHallazgoCritico(informe.getMedicoPrescriptorId(), informe.getId(), informe.getHallazgos())`, inyectado por constructor.
- **Motivo / Justificación:** Reutilizar el despacho multicanal ya probado de CU-02 mantiene un único punto de trazabilidad de entregas y cumple DIP.
- **Consecuencias:** El punto de extensión en CU-09 queda pendiente de la implementación de CU-09 (iteración 15), que en `develop` todavía no existe. No hay canales con prioridad distinta: "prioritaria" se materializa en el tipo, el envío inmediato y el uso de todos los canales.

### D-034 · Implementación de informes clínicos, visor DICOM y firma digital con trazabilidad (CU-09)
- **Fecha:** 30/11/2026 · **Iteración:** 15 · **Responsable:** Jorge Prado Novillo
- **Contexto:** CU-09 requiere redactar borradores, consultarlos, visualizar series DICOM en el visor clínico y firmar digitalmente informes radiológicos cumpliendo `RN-06` (D-033), `RN-07` (auditoría síncrona), `RNF-03` (puertos PACS/HCE) y `RNF-10` (JaCoCo ≥ 80%).
- **Decisión:**
  - Se introducen `IInformeRadiologicoRepository` / `InformeRadiologicoRepositoryInMemory` (copia defensiva en memoria thread-safe), `InformeClinicoServiceImpl`, `InformeNoEncontradoException` e `InformesDicomController` en `backend/modulo-realizacion-informes-dicom`.
  - `RealizacionInformesService` mantiene los constructores previos (1 y 2 argumentos) por compatibilidad hacia atrás y añade un constructor con `InformeClinicoServiceImpl`, delegando `crearInforme`, `consultarInforme` y `firmarInformeDigitalmente`.
  - Todo borrador creado en `crearInforme` valida el `StudyInstanceUID` contra `IPacsClient`, entra en estado `BORRADOR` o `PENDIENTE_FIRMA` (nunca `FIRMADO` directamente) y registra auditoría síncrona (`CREACION` / `LECTURA` / `FIRMA` / `SERIE_IMAGENES`) en `IAuditoriaService`.
  - Al firmar digitalmente (`firmarInformeDigitalmente`) se publica el informe en `IHceClient`, se notifica disponibilidad al paciente (`INotificacionesCalidadService.notificarInformeDisponible`) y, si `informe.isHallazgoCritico()`, se invoca síncronamente `INotificacionesCalidadService.emitirAlertaHallazgoCritico` (D-033).
  - Se activa `jacoco-maven-plugin:0.8.12` (umbral ≥ 80%) en `backend/modulo-realizacion-informes-dicom/pom.xml`.
- **Consecuencias:** Queda desacoplado e integrado el flujo de CU-09/CU-24/CU-19 por interfaces; únicamente resta `CU-03` (`consultarHistorialPruebas`) en el Módulo 3 para la Iteración 16.

### D-035 · Consulta longitudinal de historial de pruebas e informes validados (CU-03 / RN-05 / RN-07)
- **Fecha:** 30/11/2026 · **Iteración:** 16 · **Responsable:** Jorge Prado Novillo
- **Contexto:** CU-03 permite a `PACIENTE` y `MEDICO` (por herencia funcional `RN-05`) consultar el historial longitudinal de pruebas realizadas e informes radiológicos sin exponer borradores sin validar ni omitir la auditoría de lectura (`RN-07`).
- **Decisión:**
  - `InformeClinicoServiceImpl.consultarHistorialPruebas` consulta `IInformeRadiologicoRepository.buscarPorPacienteId`, filtra exclusivamente informes en estado `FIRMADO` o `ENMENDADO` y los devuelve ordenados cronológicamente de más reciente a más antiguo (`fechaFirma` o `fechaCreacion` con desempate por `id`).
  - Se registra de forma síncrona el acceso `LECTURA` sobre `HISTORIA_CLINICA:<pacienteId>` en `IAuditoriaService`.
  - Cuando se inyecta `IUsuariosSeguridadService`, se verifica el permiso RBAC `CONSULTAR_HISTORIAL` (`RN-05`), lanzando `SecurityException` ante accesos no autorizados.
  - `RealizacionInformesService.consultarHistorialPruebas` e `InformesDicomController` completan la delegación del contrato común.
- **Consecuencias:** Queda completado al 100% el Módulo 3 (`modulo-realizacion-informes-dicom`: CU-22, CU-10, CU-09 y CU-03) y cerrado el alcance funcional de la versión `v0.4.0`.

---

### D-036 · Rol Oficial de Coordinación del Proyecto, Gobierno de Pull Requests y Gestión de Versiones (SCMP)
- **Fecha:** 01/12/2026 · **Iteración:** Transversal (0 a N) · **Acta asociada:** [Acta nº 7, anexo del 01/12](docs/actas/Acta-07-2026-11-30.md#anexo--acuerdos-registrados-el-01122026) · **Responsable:** Jorge Prado Novillo (Coordinador)
- **Contexto:** Conforme al Plan de Gestión de Configuración (Bloque 1 - Tema 2) y a la entrega final del Bloque 2 (15/12/2026), es necesario formalizar en el registro vivo de decisiones quién gobierna la integración del código, la aprobación de Pull Requests, el control de versiones SemVer, la validación de actas y el cumplimiento de los *Quality Gates* en todo el equipo.
- **Decisión:**
  - **Jorge Prado Novillo (`@jorgeeprado`)** asume oficialmente el rol de **Coordinador del Proyecto y Responsable de Gestión de Configuración (SCMP)**, compaginándolo con su responsabilidad como desarrollador del Módulo 3 (`backend/modulo-realizacion-informes-dicom`).
  - **Gobierno de Ramas y Pull Requests (Git Flow estricto / RNF-10):**
    1. Se prohíben los commits directos sobre `main` y los merges sin revisión sobre `develop`.
    2. Toda tarea parte de `develop` (`feature/*`, `fix/*`, `docs/*`, `chore/*`) vinculada a su Issue correspondiente en GitHub con plantilla RADIT.
    3. Toda Pull Request requiere validación de compilación y tests (`mvn clean test`), verificación de cero dependencias cruzadas (`RNF-09`), revisión del Coordinador o pares, y actualización coherente de `PLAN.md` y `DECISIONS.md`.
  - **Gestión de Liberaciones SemVer:** Las *releases* hacia `main` (`v0.4.0`, `v0.5.0`, `v1.0.0`) se preparan mediante ramas `release/vX.Y.Z`, actualizando versiones Maven de forma homogénea, anotando el *tag* SemVer sobre `main` y retrofusionando a `develop`.
  - **Validación de Actas y Wiki:** El Coordinador audita, valida y marca como definitivas todas las actas de reunión en `docs/actas/` y supervisa su sincronización en la Wiki del repositorio.
- **Alternativas consideradas:** Gestión descentralizada sin aprobador de arquitectura/SCMP (descartada tras detectar desalineaciones en `CU-17`, ramas previas a la reestructuración `backend/` y divergencias de `pom.xml`).
- **Motivo / Justificación:** Preservar la integridad arquitectónica (`RNF-09`), asegurar la trazabilidad documental exigida por la asignatura y garantizar liberaciones reproducibles.
- **Consecuencias:** Ninguna PR o *release* puede consolidarse sin superar los *Quality Gates* establecidos por el Coordinador.

---

### D-037 · Registro Persistente del Prompt Maestro SDD (Spec-Driven Development) del Equipo
- **Fecha:** 01/12/2026 · **Iteración:** Transversal (0 a N) · **Acta asociada:** [Acta nº 7, anexo del 01/12](docs/actas/Acta-07-2026-11-30.md#anexo--acuerdos-registrados-el-01122026) · **Responsables:** Jorge Prado Novillo (Coordinador) y Equipo 3B2.02
- **Contexto:** El enunciado oficial de Ingeniería del Software II exige evitar el antipatrón *vibe coding* y gestionar de forma persistente los *prompts* que guían a los agentes de IA bajo enfoque *Spec-Driven Development* (SDD) y *man-in-the-loop*. Durante el desarrollo paralelo por 7 integrantes se detectaron heterogeneidades menores (ausencia de `jacoco-maven-plugin` en algunos módulos, falta de pruebas explícitas ISO/IEC 25010 o capas MVC incompletas en `modulo-catalogo-configuracion`).
- **Decisión:** Se institucionaliza y persiste el **Prompt Maestro SDD del Equipo 3B2.02** como contrato obligatorio de trabajo para cualquier agente de IA (GitHub Copilot Chat, Gemini CLI, Antigravity) que actúe sobre el repositorio:
  ```text
  PROMPT MAESTRO SDD — PROYECTO SESCAM (2026-ISO2-3B2.02)
  1. Guardarraíles previos: Lee obligatoriamente CONTEXT.md, DECISIONS.md, PLAN.md y modulo-common-interfaces/ antes de proponer o escribir código. No inventes tecnologías ni cambies contratos comunes sin ADR previo.
  2. Arquitectura Cliente-Servidor y Desacoplamiento (RNF-09 / RNF-11): Mantén 0 dependencias directas entre módulos de negocio de backend/modulo-* y desde frontend/ hacia backend/. Toda comunicación intermodular pasa exclusivamente por interfaces, puertos y DTOs de modulo-common-interfaces.
  3. Homogeneidad MVC en 3 capas: Estructura cada caso de uso de forma uniforme en presentacion (controladores orientados a interfaces), dominio (reglas RN-01..RN-08, servicios y excepciones de negocio) y persistencia (interfaces DAO y repositorios con copias defensivas).
  4. Calidad y Cobertura JaCoCo (RNF-10): Implementa pruebas unitarias JUnit 5 + Mockito aisladas por capa alcanzando >= 80% de cobertura en JaCoCo y verifica siempre que `mvn clean test` termina en BUILD SUCCESS.
  5. Pruebas explícitas ISO/IEC 25010: Añade y ejecuta clases `*CalidadIso25010Test.java` verificando los RNFs aplicables al módulo (Eficiencia RNF-01/RNF-02, Seguridad RNF-05/RNF-06, Fiabilidad RNF-07 y Desacoplamiento RNF-09).
  6. Modelado UML trazable: Genera o actualiza diagramas PlantUML (`.puml`) en `docs/diagramas/` listos para importación en Visual Paradigm 18.0 (nunca imágenes generadas ad-hoc).
  7. Trazabilidad viva obligatoria: Antes de cerrar cualquier rama/PR hacia `develop`, actualiza el estado y fechas reales del caso de uso en `PLAN.md`, documenta las decisiones técnicas como nuevos ADRs en `DECISIONS.md` y referencia el Issue en GitHub.
  ```
- **Alternativas consideradas:** Prompts ad-hoc por desarrollador sin persistencia ni verificación común (rechazado por incumplir la trazabilidad SDD de la asignatura).
- **Motivo / Justificación:** Alinear de forma determinista el código generado por IA con los principios SOLID, el Patrón MVC, ISO/IEC 25010 y la documentación viva del proyecto.
- **Consecuencias:** Todo nuevo módulo, refactorización o cierre de caso de uso (`CU-03`, `CU-04`, `CU-17`, `CU-20`, `CU-01`, `frontend/`, `It. N`) debe cumplir íntegramente estos 7 puntos antes de aprobarse su PR en `develop`.

---

### D-038 · Cierre ISO/IEC 25010 de Módulo 3 (`CU-03`, `CU-09`, `CU-10`, `CU-22`), Cola HCE Resiliente y Desacoplamiento MVC
- **Fecha:** 01/12/2026 · **Iteración:** 11, 12, 15 y 16 (Paso B) · **Responsable:** Jorge Prado Novillo
- **Contexto:** Al auditar el Módulo 3 (`backend/modulo-realizacion-informes-dicom`) frente a los requisitos de calidad ISO/IEC 25010 (`RNF-01`, `RNF-02`, `RNF-05`, `RNF-06`, `RNF-07`, `RNF-09` y `RNF-10`), se detectaron mejoras necesarias en contratos e implementación: propagación explícita del solicitante en `CU-03` para impedir accesos indebidos entre pacientes (`PAC-*` vs `USU-*`), tolerancia a fallos de `IHceClient` en `CU-03` y `CU-09`, validación de alergia al contraste y auditoría en `CU-22`, copias defensivas en repositorio, eliminación del puenteo de `RN-04` en la firma simple de `CU-10` y desacoplamiento total de controladores hacia `IRealizacionInformesService`.
- **Decisión:**
  - Se añaden métodos `default` retrocompatibles en `IRealizacionInformesService` (`consultarHistorialPruebas(pacienteId, usuarioSolicitanteId)`, `cargarSerieDicomVisor(studyInstanceUID, usuarioId, pacienteId)`, `registrarRealizacionPrueba(dto, pacienteId, tipoPruebaId, esResonanciaMagnetica)`, `consultarRegistroPorCita`, `consultarRegistroPorStudyInstanceUID`) y metadatos adicionales en `RegistroRealizacionDTO` (`pacienteId`, `tipoPruebaId`, `tipoContraste`, `resonanciaMagnetica`, `salaTecnicaId`), preservando los constructores anteriores.
  - `InformeClinicoServiceImpl` consulta `IHceClient` con degradación segura (`"HCE_NO_DISPONIBLE"`) en `CU-03`, bloquea con `SecurityException` cualquier lectura ajena de rol `PACIENTE` (`RNF-05`), mantiene herencia de `MEDICO` (`RN-05`), resuelve identidades `PAC-*` ↔ `USU-*` (`registrarVinculoPacienteUsuario` y consulta vía `IUsuariosSeguridadService.obtenerPaciente`) y encola firmas pendientes de publicación en HCE (`colaReintentosHce` + `reintentarPublicacionesHcePendientes()`, `RNF-07`).
  - `ConsentimientoService` valida `isAlergiaContrasteYodado()` y audita síncronamente firmas/validaciones; `ConsentimientoRepositoryInMemory` aplica copias defensivas; `RegistroRealizacion` mapea los nuevos campos; `RealizacionPruebasServiceImpl` respeta `RN-04` desde el DTO y audita creaciones; `InformesDicomController` y `RealizacionPruebasController` pasan a depender estrictamente de `IRealizacionInformesService`.
  - Se añade `ModuloRealizacionInformesCalidadIso25010Test` verificando `RNF-01` (200 peticiones concurrentes <= 1,5 s), `RNF-02` (serie DICOM 50 MB <= 3 s), `RNF-05`/`RNF-06` y `RNF-07`.
- **Alternativas consideradas:** Romper la firma de los métodos existentes en `IRealizacionInformesService` (descartado para no romper `frontend/` ni tests de compatibilidad de `develop`).
- **Motivo / Justificación:** Garantizar compatibilidad binaria, cero dependencias cruzadas (`RNF-09`) y cumplimiento verificable de ISO/IEC 25010 en el Módulo 3.
- **Consecuencias:** Módulo 3 queda cerrado al 100 % en las 3 capas MVC con 68/68 tests en verde y cobertura JaCoCo de 92,96 % instrucciones / 81,21 % ramas.

### D-039 · Umbral de cobertura JaCoCo para analítica (CU-21 / RNF-10)
- **Fecha:** 01/12/2026 · **Fase:** Construcción · **Iteración:** 24 · **Responsable:** Javier Gómez-Lobo Ramírez
- **Contexto:** El Módulo 7 no verificaba cobertura mínima, aunque RNF-10 exige al menos un 80 % y los módulos comparables usan JaCoCo 0.8.12.
- **Decisión:** Configurar `jacoco-maven-plugin:0.8.12` en `backend/modulo-analitica-estadisticas/pom.xml`, generar el informe durante `test` y ejecutar `check` en `verify`, con regla de instrucciones `BUNDLE` de mínimo 0.80.
- **Motivo / Justificación:** Hacer el umbral medible y bloqueante en la validación Maven del módulo, manteniendo el patrón y versión del resto del backend.
- **Consecuencias:** La compilación de verificación del módulo falla explícitamente si la cobertura de instrucciones queda por debajo del umbral.

### D-040 · Autorización del cuadro global mediante RBAC existente (CU-21 / RNF-05 / RNF-09)
- **Fecha:** 01/12/2026 · **Fase:** Construcción · **Iteración:** 24 · **Responsable:** Javier Gómez-Lobo Ramírez
- **Contexto:** El método de CU-21 no recibía identidad ni comprobaba permisos. El contrato común `IUsuariosSeguridadService` ya permite consultar permisos, y la matriz RBAC reserva `EXPORTAR_ESTADISTICAS` a `ADMIN_SISTEMA`.
- **Decisión:** El contrato `IAnaliticaEstadisticasService.generarCuadroMandoGlobal` recibe el ID del solicitante; el servicio verifica `EXPORTAR_ESTADISTICAS` antes de consultar los datos y lanza `SecurityException` cuando se deniega. El controlador y `SescamBackendGateway` propagan el mismo ID; no se acepta un rol enviado por el cliente como prueba de identidad.
- **Motivo / Justificación:** Aplicar el control en dominio y reutilizar el servicio de seguridad compartido sin importar implementaciones concretas de otros módulos.
- **Consecuencias:** Los consumidores deben pasar un ID previamente autenticado. `DIRECCION` no existe como rol en el modelo RBAC actual; habilitarla requiere una decisión de equipo y actualización de esa matriz.

### D-041 · Diagramas PlantUML versionados para CU-21
- **Fecha:** 01/12/2026 · **Fase:** Construcción · **Iteración:** 24 · **Responsable:** Javier Gómez-Lobo Ramírez
- **Contexto:** El DoD de CU-21 exige documentación visual del caso de uso y de la solución MVC, pero el repositorio no dispone de artefactos diagramáticos para el Módulo 7.
- **Decisión:** Versionar en `docs/diagramas/modulo-analitica-estadisticas/` los diagramas PlantUML de casos de uso, clases MVC y secuencia, con metadatos de iteración, versión y autor para su importación o recreación en Visual Paradigm 18.0.
- **Motivo / Justificación:** Mantener diagramas editables, revisables en Git y alineados con la implementación.
- **Consecuencias:** Los diagramas son fuente de documentación UML, no un archivo nativo `.vpp`; la secuencia refleja que CU-21 no consulta el catálogo, usado por otras operaciones analíticas.

### D-042 · Incidencias y encuestas de satisfacción sin cambios en el contrato común (CU-04 / RN-05)
- **Fecha:** 01/12/2026 · **Fase:** Construcción · **Iteración:** 20 · **Responsable:** Marcos Díaz-Pavón Romero
- **Contexto:** CU-04 requiere registrar y consultar incidencias y encuestas con validación, trazabilidad y RBAC. El contrato `registrarIncidenciaOEncuesta(IncidenciaDTO)` no identifica al solicitante ni ofrece consulta, y `TipoIncidencia` no tiene un valor para encuestas.
- **Decisión:**
  - No se modifica `modulo-common-interfaces`. Una **encuesta** es un `IncidenciaDTO` sin `tipo`, con puntuación de 1 a 5 y `citaId` obligatorio; el comentario es opcional. Una **incidencia** lleva `tipo` y descripción, sin puntuación; `citaId` es obligatorio en `REACCION_ADVERSA_CONTRASTE` y `PACIENTE_NO_PRESENTADO`. La descripción admite hasta 2000 caracteres. El servidor asigna `id` y `fechaRegistro`.
  - La lógica reside en `GestionIncidenciasService` (interfaz interna `IGestionIncidenciasService`); `NotificacionesCalidadService` delega en ella. La persistencia usa `IIncidenciaRepository` con adaptadores JPA y en memoria (patrón de D-010).
  - REST: `POST /api/notificaciones/incidencias` (201) y `GET /api/notificaciones/incidencias?pacienteId=`, con la cabecera `X-Usuario-Id`. Errores: 400 datos inválidos, 401 sin usuario, 403 sin permiso, 503 dependencia no disponible.
  - RBAC con `IUsuariosSeguridadService.verificarPermiso`: sobre uno mismo, `COMUNICAR_INCIDENCIA` o `REALIZAR_ENCUESTA` (el médico los hereda, RN-05); sobre otro paciente, o para `PACIENTE_NO_PRESENTADO`, `REGISTRAR_INCIDENCIA`. La encuesta solo la cumplimenta el propio paciente.
  - La cita se verifica con `ConsultaCitasService`: debe existir y pertenecer al paciente.
  - Las incidencias `CLINICA` y `REACCION_ADVERSA_CONTRASTE` se auditan en `IAuditoriaService` antes de persistir (`CREACION`) y antes de devolverse (`LECTURA`).
  - Fallo cerrado: si un puerto necesario no está configurado o falla, o falla el repositorio, se responde 503 y no se persiste nada nuevo.
- **Alternativas consideradas:** Añadir `ENCUESTA_SATISFACCION` a `TipoIncidencia` o un método `default` con el solicitante en el contrato común (descartadas para no afectar al resto de módulos).
- **Motivo / Justificación:** Cumplir CU-04 respetando RNF-09 y sin dejar datos clínicos sin traza (RN-07 / RNF-06).
- **Consecuencias:**
  - El método del contrato común (usado por `SescamBackendGateway`) valida, verifica la cita y audita con actor `NO_IDENTIFICADO`, pero **no aplica RBAC**: su consumidor debe haber autorizado la operación.
  - `X-Usuario-Id` presupone una autenticación previa; este módulo no valida tokens SSO. La condición "sobre uno mismo" exige que el identificador de usuario coincida con `pacienteId`.
  - La aplicación integradora debe inyectar los puertos de los módulos 1 y 5. En la matriz actual, `ADMINISTRATIVO_ADMISION` no tiene `REGISTRAR_INCIDENCIA`.
  - No se impide registrar más de una encuesta para la misma cita (resuelto en D-043).
  - Los diagramas de CU-04 se versionan en `docs/diagramas/modulo-notificaciones-calidad/`, siguiendo D-041.

---

### D-043 · Correcciones y trazabilidad del Módulo 4 (CU-02, CU-04 y CU-24)
- **Fecha:** 03/12/2026 · **Fase:** Construcción · **Iteraciones:** 14, 18 y 20 · **Responsable:** Marcos Díaz-Pavón Romero
- **Contexto:** Al revisar el módulo se detectó que un error no previsto en un canal impedía intentar los demás y dejaba la notificación en `PENDIENTE`; que se admitían varias encuestas para una misma cita; que el criterio de paginación de CU-02.2 (#27) no estaba cubierto; y que no había pruebas ISO/IEC 25010 de CU-02 ni CU-24.
- **Decisión:**
  - El despacho captura también `RuntimeException` de cada canal: se intentan todos y el estado queda `PARCIAL` o `FALLIDA`.
  - Solo se admite una encuesta por paciente y cita; la repetida se rechaza con 400.
  - `GET /api/notificaciones` admite los parámetros opcionales `pagina` (desde 0) y `tamano` (1 a 100, 20 por defecto). Sin ellos devuelve la lista completa.
  - Se añade `NotificacionesAlertasCalidadIso25010Test` (`RNF-01`, `RNF-07`).
  - La trazabilidad del módulo se recoge en `docs/trazabilidad-modulo4.md`.
- **Alternativas consideradas:** Paginar en el repositorio o cambiar el contrato común (descartado para no afectar a otros módulos).
- **Consecuencias:**
  - La paginación se aplica en la capa de presentación, sobre el resultado ya filtrado: reduce la respuesta, no la consulta a base de datos.
  - La unicidad de la encuesta se garantiza dentro de una instancia de la aplicación; con varias instancias haría falta una restricción en base de datos.
  - Quedan pendientes: la consulta y el marcado de notificaciones y la alerta de CU-24 no aplican RBAC (requiere acordarlo con los módulos consumidores) y los diagramas de CU-02 y CU-24, que el equipo elaborará más adelante.

---

### D-044 · Desviación: ausencia de integración continua hasta el 03/12/2026 (SCMP / RNF-10)
- **Fecha:** 03/12/2026 · **Fase:** Construcción · **Iteración:** N.2 (#69) · **Responsable:** Javier Gómez-Lobo Ramírez (registro) · Equipo 3B2.02
- **Contexto:** El Plan de Gestión de la Configuración (wiki, apartado 3) establece que ninguna rama se integra en `develop` ni en `main` sin verificación de compilación y tests, y lista GitHub Actions como elemento de configuración. Sin embargo, desde el primer commit (05/10/2026) hasta el 03/12/2026 el repositorio no tuvo ningún workflow de CI: la compilación, los tests (Surefire) y la cobertura (JaCoCo) solo se comprobaban si cada integrante ejecutaba `mvn` en su ordenador, y GitHub no verificaba nada en las Pull Requests. La profesora lo señaló en la revisión del repositorio del 03/12/2026.
- **Causa:** El workflow de la práctica de Maven (S.02.07, diapositivas 29 a 33) no se incorporó en la Iteración 0 y la verificación se dejó en manos de la ejecución local de cada integrante, sin comprobación automática ni registro en GitHub.
- **Decisión:**
  - Añadir `.github/workflows/maven.yml` ("Build con Maven"), según la diapositiva 32 de S.02.07 con `java-version: '17'`: ejecuta `mvn -B verify` (compilación, tests Surefire y umbral JaCoCo) en cada push y Pull Request a `develop` y `main`.
  - Añadir JaCoCo 0.8.12 a los módulos que no lo tenían (`modulo-common-interfaces`, `frontend`, `modulo-catalogo-configuracion`). `frontend` y `modulo-catalogo-configuracion` aplican el umbral del 80 %; `modulo-common-interfaces` solo genera el informe, porque contiene DTO, enumerados e interfaces sin lógica de negocio.
  - Integrado mediante PR #92 (`feature/CI-github-actions` → `develop`), aprobada por Marcos Díaz-Pavón Romero. **CI activo desde el 03/12/2026 (~20:50, commit `700e643`)**, primera ejecución en verde sobre `develop`.
  - Proteger `develop` y `main` exigiendo el check `build` en verde y una aprobación antes de fusionar (configuración del repositorio a cargo del Coordinador SCMP).
- **Consecuencias:**
  - Las Pull Requests fusionadas entre el 05/10/2026 y el 03/12/2026 no tienen verificación automática registrada en GitHub.
  - Desde PR #92, ninguna PR se aprueba con la build en rojo ni se usa `-DskipTests` para que salga verde (S.04.01, diapositiva 24).

### D-045 · Desviación: releases `v0.1.0`, `v0.2.0` y `v0.3.0` no publicadas
- **Fecha:** 03/12/2026 · **Fase:** Construcción · **Responsable:** Javier Gómez-Lobo Ramírez (registro) · Equipo 3B2.02
- **Contexto:** `PLAN.md` y la wiki (Gestión de la Configuración, apartado 4.2) planificaban las releases `v0.1.0` (28/10/2026), `v0.2.0` (04/11/2026) y `v0.3.0` (13/11/2026). En GitHub solo existe el tag y la release `v0.4.0` (30/11/2026, PR #82).
- **Decisión:** No crear ahora las releases `v0.1.0` a `v0.3.0` a posteriori, por indicación de la profesora, y registrarlo como desviación de la planificación. Los hitos correspondientes quedan consolidados en `v0.4.0`. Se mantienen `v0.5.0` y `v1.0.0` como próximas liberaciones *(actualizado en `D-061`: el ciclo `0.5.0-SNAPSHOT` se consolida directamente en la liberación final `v1.0.0`)*.
- **Consecuencias:** Las fechas de `v0.1.0` a `v0.3.0` en `PLAN.md` son fechas planificadas, no liberaciones reales.

### D-046 · Desviación: Pull Requests fusionadas sin aprobación registrada en GitHub
- **Fecha:** 03/12/2026 · **Fase:** Construcción · **Responsable:** Javier Gómez-Lobo Ramírez (registro) · Equipo 3B2.02
- **Contexto:** El SCMP exige que toda PR sea revisada por pares antes de integrarse. Hasta el 03/12/2026, de 49 PR fusionadas solo 2 (#46 y #47) tenían una aprobación registrada (*Review > Approve*); 18 fueron fusionadas por su propio autor. La regla del repositorio exigía PR, pero con 0 aprobaciones requeridas. Las PR tampoco indicaban qué había generado la IA y qué habían revisado los integrantes, y la mayoría no enlazaba su issue con `Closes #N`.
- **Decisión:**
  - Desde PR #92, toda PR se aprueba en GitHub por alguien distinto del autor antes de fusionarla; las PR del Coordinador las aprueba otro integrante.
  - Plantilla `.github/pull_request_template.md` con los apartados *Uso de IA* (qué hizo la IA y qué revisaron los humanos), `Closes #N` y la casilla de aprobación.
  - Al terminar, se mueve la tarjeta de la issue en el tablero.
- **Consecuencias:** Las PR anteriores no pueden aprobarse retroactivamente; queda registrado aquí como desviación del proceso.

### D-047 · CU-17 implementa `ICatalogoConfiguracionService`; `CatalogoService` queda heredado
- **Fecha:** 03/12/2026 · **Iteración:** 1 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** El contrato oficial del Módulo 6 es `ICatalogoConfiguracionService` (`PruebaCatalogoDTO`), que consumen `AnaliticaEstadisticasServiceImpl` y `SescamBackendGateway`, pero no lo implementaba ninguna clase. Solo existía `CatalogoServiceImpl`, que implementaba el contrato antiguo `CatalogoService` con `PruebaDiagnosticaDTO` y que no usaba nadie.
- **Decisión:** `CatalogoConfiguracionServiceImpl` (dominio) implementa `ICatalogoConfiguracionService` y recibe por constructor un `ITipoPruebaRepository` (persistencia), con la implementación en memoria `TipoPruebaRepositoryInMemory` sobre `ConcurrentHashMap`. El repositorio guarda `TipoPruebaRegistro`, un `record` inmutable; el dominio convierte DTO ↔ registro en cada operación, de modo que los DTO recibidos y devueltos son siempre copias. `CatalogoConfiguracionController` (presentación) delega en el contrato sin lógica propia. Se eliminan `CatalogoServiceImpl`, `CatalogoServiceImplTest` y `ModuloCatalogoTest`.
- **Motivo / Justificación:** Alinear el módulo con el contrato que ya usan el Módulo 7 y el frontend, siguiendo las capas y el estilo de CU-15 (D-020, D-021).
- **Consecuencias:** `CatalogoService` y `PruebaDiagnosticaDTO` se mantienen en `modulo-common-interfaces` como contrato heredado sin implementación; no se borran para no tocar el módulo común (RNF-09). Cierra la desalineación anotada en `PLAN.md` y en la Issue #6.

### D-048 · Reglas de validación del catálogo de pruebas y RN-04 (CU-17)
- **Fecha:** 03/12/2026 · **Iteración:** 1 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** `guardarTipoPrueba` crea o actualiza un tipo de prueba y el contrato no fija qué datos son obligatorios.
- **Decisión:** Son obligatorios `id`, `codigo`, `nombre` (no vacíos) y `modalidad`. `duracionEstimadaMinutos` debe estar entre `DURACION_MINIMA_MINUTOS` (1) y `DURACION_MAXIMA_MINUTOS` (480). Si la modalidad es `RM` o `requiereContraste` es `true`, `requiereConsentimientoInformado` debe ser `true` (RN-04). Estos fallos lanzan `IllegalArgumentException`. El código es único: si otro `id` ya lo usa se lanza `IllegalStateException`. Se sigue la convención de D-013.
- **Motivo / Justificación:** RN-04 bloquea la realización de pruebas de RM o con contraste sin consentimiento; si el catálogo ya marca esas pruebas como que lo requieren, los módulos que lo consultan no pueden olvidarlo. El código se usa para buscar tipos de prueba, así que no puede repetirse.
- **Consecuencias:** Los tipos de prueba ya existentes que no cumplan estas reglas no pueden volver a guardarse hasta corregirlos. La comparación del código distingue mayúsculas y minúsculas.

### D-049 · Baja lógica y consulta de tipos de prueba inactivos (CU-17 / CU-11)
- **Fecha:** 03/12/2026 · **Iteración:** 1 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** `desactivarTipoPrueba` da de baja un tipo de prueba, pero la analítica (CU-11) sigue necesitando la modalidad de pruebas antiguas y trata `null` en `obtenerTipoPrueba` como prueba inexistente.
- **Decisión:** La baja es lógica: se guarda el registro con `activa = false` y nunca se borra. `desactivarTipoPrueba` devuelve `true` si estaba activa, `false` si ya estaba inactiva y lanza `IllegalArgumentException` si el id no existe o es vacío. `obtenerTipoPrueba` busca primero por id y después por código, devuelve también los inactivos y devuelve `null` si no existe; con id vacío o nulo lanza `IllegalArgumentException`. `listarCatalogoActivo` devuelve solo los activos ordenados por código. Un tipo inactivo se reactiva guardándolo con `activa = true`.
- **Motivo / Justificación:** Conservar el histórico para la analítica y los informes sin ofrecer pruebas dadas de baja al prescribir.
- **Consecuencias:** Los consumidores que prescriben o citan deben comprobar `isActiva()` si obtienen el tipo de prueba con `obtenerTipoPrueba`.

### D-050 · Alcance de CU-17 en la iteración: sin catálogo de salas ni parámetros globales
- **Fecha:** 03/12/2026 · **Iteración:** 1 · **Responsables:** Pedro de la Fuente, Pablo Sánchez
- **Contexto:** `PLAN.md` describe CU-17 como catálogo de pruebas y salas, y la matriz de la wiki como catálogo de pruebas y parámetros del sistema. `ICatalogoConfiguracionService` solo cubre tipos de prueba.
- **Decisión:** CU-17 se limita al catálogo de tipos de prueba del contrato. No se implementa un catálogo de salas (CU-14 identifica las salas con `idRecurso` y `TipoRecurso`) ni la configuración de parámetros globales.
- **Motivo / Justificación:** Ampliar el alcance exigiría cambiar `modulo-common-interfaces`, que no se modifica en este caso de uso.
- **Consecuencias:** Las salas siguen siendo identificadores libres en las agendas de CU-14. Si se necesitan salas o parámetros globales, deberán tratarse en otra decisión con su cambio de contrato.

---

### D-051 · Raíz de composición Cliente-Servidor, cableado completo de SescamBackendGateway y Portal Web HTTP (Iteración N.1 / #68)
- **Fecha:** 30/11/2026 (actualizado 04/12/2026) · **Iteración:** N.1 (v1.0.0) · **Responsable:** Jorge Prado Novillo
- **Contexto:** Tras consolidar las entregas de dominio aisladas en 7 módulos (`RNF-09`, incluyendo `CU-04` en Módulo 4 y `CU-17` en Módulo 6), el sistema requería una raíz de composición que ensamblara todos los servicios reales con el cliente `frontend` (`SescamBackendGateway`) y expusiera una interfaz web interactiva ejecutable extremo a extremo. Además, el Módulo 1 segregado divide `ICitasAgendasService`, `GestionAgendaService`, `DisponibilidadAgendaService`, `GestionListaEsperaService`, `CitacionAdministrativaService`, `ConsultaCitasService`, `ConsultaSolicitudesAgendasService` y `ReasignacionHuecosService`, y el Módulo 5 separa `IAuditoriaService`.
- **Decisión:**
  - `SescamBackendGateway` (`frontend/`) conserva su constructor legado de 7 servicios (retrocompatible) e incorpora el constructor completo y patrón `Builder` con las interfaces segregadas del Módulo 1 e `IAuditoriaService`, comunicándose exclusivamente con contratos de `modulo-common-interfaces` (`RNF-09`). En `listarCitasPaciente` incorpora resolución compuesta vía `IPrescripcionService` + `ConsultaCitasService` mientras `AutogestionCitasServiceImpl` delega temporalmente en `listarCitasPorSolicitud(pacienteId)`.
  - Se añade `SescamWebPortalServer` (`frontend/`), servidor HTTP embebido con `com.sun.net.httpserver.HttpServer` (Java 17 sin dependencias externas) que sirve el portal HTML5 interactivo en `/` y endpoints JSON `/api/*` delegando al `SescamBackendGateway` sin duplicar lógica de negocio (e.g. `CU-24` se dispara en Módulo 3 durante `firmarInformeDigitalmente`).
  - Se crea el módulo hermano `integracion-e2e/` (`pom.xml` raíz actualizado) como raíz de composición Cliente-Servidor (`SescamApplicationBootstrap` y `SescamDemoApplication` ejecutable con `--port=8080` o `--smoke`), conectando directamente `CatalogoConfiguracionServiceImpl` (`CU-17`, `D-047..D-050`) y `GestionIncidenciasService` (`CU-04`, `D-042`/`D-043`) dentro de `NotificacionesCalidadService` manteniendo cero dependencias cruzadas entre los 7 módulos `backend/modulo-*`.
  - La suite `SescamEndToEndIntegrationTest` ejercita sin mocks internos el flujo clínico completo (SSO/RBAC, censo SisAdmision, catálogo `CU-17`, prescripción/seguimiento periódico, agendas y lista de espera `RN-01`, citación/reasignación `CU-23`, consentimiento/realización `RN-04`, informe crítico `CU-09` + HCE + alerta `CU-24` + historial `CU-03` + auditoría `RN-07` + incidencia/encuesta real `CU-04` + analítica `CU-11`) y las llamadas HTTP reales al portal.
- **Consecuencias:** Queda operativa y verificable extremo a extremo la aplicación cliente-servidor completa del SESCAM sobre JVM estándar sin servidor externo ni adaptadores puente provisionales; como mejora futura para el Módulo 1 sigue siendo recomendable añadir `listarCitasPorPaciente` dedicado en `ConsultaCitasService`.

---

### D-052 · Diagramas por caso de uso del Módulo 4 (CU-02, CU-04 y CU-24)
- **Fecha:** 05/12/2026 · **Iteraciones:** 14, 18 y 20 · **Responsable:** Marcos Díaz-Pavón Romero
- **Contexto:** La issue #100 pide cuatro diagramas por caso de uso del Módulo 4. Solo existían tres de CU-04, anteriores a D-043.
- **Decisión:**
  - Los diagramas describen el código de `develop`, en `docs/diagramas/modulo-notificaciones-calidad/`, con los nombres de la issue (`cuXX-clases-analisis`, `cuXX-clases-mvc`).
  - Se actualizan los de CU-04 con la encuesta única por cita (D-043).
  - Los PNG actuales se generan con PlantUML 1.2024.7 (motor Smetana) y son preliminares: los definitivos se exportarán desde Visual Paradigm 18.1.
  - No se modifica código.
- **Consecuencias:**
  - La #100 sigue abierta hasta importar los diagramas en `SESCAM.vpp` (`Team > Commit`).
  - El diagrama maestro indica que CU-13 incluye CU-02, pero el Módulo 1 todavía no invoca el servicio de notificaciones.
  - En `InformeClinicoServiceImpl` (Módulo 3) el aviso de informe disponible se emite antes que la alerta crítica: si el primero lanza una excepción, la alerta de CU-24 no se envía (RN-06). Detectado por lectura del código, sin prueba; pendiente de tratar con su responsable. Resuelto en `D-053` (#110).

---

### D-053 · Orden y tolerancia a fallos de los envíos al firmar un informe (CU-09, CU-24 y RN-06)
- **Fecha:** 05/12/2026 · **Iteraciones:** 15 y 18 · **Responsable:** Jorge Prado Novillo
- **Contexto:** `D-052` detectó que `InformeClinicoServiceImpl.firmarInformeDigitalmente` avisaba al paciente (CU-02) antes de emitir la alerta crítica (CU-24) y sin capturar errores. Si fallaba el aviso, la alerta al médico prescriptor no salía (RN-06) y el fallo no quedaba en la auditoría (#110). El diagrama de secuencia de CU-09 ya dibujaba la alerta en primer lugar.
- **Decisión:**
  - Tras guardar el informe `FIRMADO` y auditar la firma, el orden es: alerta de CU-24 (si `hallazgoCritico`), publicación en la HCE (RNF-07, ya tolerante a fallos con cola de reintentos) y aviso al paciente.
  - Un envío fallido no impide los siguientes. Cada fallo se audita en `IAuditoriaService` como `ALERTA_CU24_FALLIDA` o `AVISO_CU02_FALLIDO` sobre `INFORME_DICOM:<id>` (RN-07).
  - No se silencia ningún fallo (`D-033`): al terminar se propaga el primero (el de la alerta, si falló) y los siguientes quedan como excepciones suprimidas.
  - El informe queda firmado aunque falle un envío: la firma no se deshace.
- **Consecuencias:**
  - 4 tests nuevos en `InformeClinicoServiceImplTest` cubren el orden de los envíos y las combinaciones de fallo; con el código anterior fallan los cuatro.
  - El fallo queda trazado en los dos módulos: en la auditoría del Módulo 3 y en el estado `PARCIAL` o `FALLIDA` de la notificación en el Módulo 4.
  - A diferencia de la HCE, las notificaciones fallidas no se reintentan automáticamente; queda como posible mejora.

---

### D-054 · RBAC, auditoría y suite ISO 25010 del Módulo 2 sin modificar el contrato común (CU-05, CU-06 y CU-07)
- **Fecha:** 09/12/2026 · **Fase:** Construcción (cierre en Transición, It. N) · **Iteraciones:** 5, 6 y 19 · **Responsable:** Inés Ballesteros Ontalba (`@Neesii`) · **Issue:** `#99`
- **Contexto:** El Módulo 2 tenía las tres capas MVC y JaCoCo ≥ 80 %, pero no aplicaba RBAC (`RNF-05`) ni registraba accesos en `IAuditoriaService` (`RN-07` / `RNF-06`), y le faltaba la suite `*CalidadIso25010Test.java` (`RNF-10`). El contrato `IPrescripcionService` no recibe la identidad del usuario. Cambiarlo afectaría a `SescamBackendGateway` (frontend), a `AutogestionCitasServiceImpl` y `ConsultaSolicitudesAgendasServiceImpl` (Módulo 1) y a la integración E2E. Los diagramas del módulo estaban sin versionar, no mostraban seguridad y dibujaban una sincronización con la HCE que el código no hace.
- **Decisión:**
  - **No se modifica `IPrescripcionService`.** Se crea en `dominio` la interfaz interna `IPrescripcionAutorizadaService extends IPrescripcionService`, con `prescribirPrueba(usuarioId, solicitud)`, `prescribirSeguimientoPeriodico(usuarioId, solicitud, meses)` y `consultarSeguimientoPaciente(usuarioId, pacienteId)`. `PrescripcionService` la implementa. Las operaciones del contrato común no cambian y siguen siendo las de sistema para otros módulos (por ejemplo, la autogeneración de ciclos de `RN-03`).
  - **RBAC en dominio** con `IUsuariosSeguridadService.verificarPermiso`, según la matriz de `CU-18`:
    - `PRESCRIBIR_PRUEBA` (CU-06) y `PRESCRIBIR_SEGUIMIENTO` (CU-07).
    - `CONSULTAR_HISTORIAL_CLINICO` (CU-05). El propio paciente puede consultar con `CONSULTAR_HISTORIAL` (`RN-05`).
    - Una denegación se audita como `ACCESO_DENEGADO_<permiso>` y lanza `SecurityException`, como en `D-040`.
    - No repudio: un médico solo prescribe en su propio nombre (`medicoPrescriptorId == usuarioId`).
  - **Auditoría síncrona antes de persistir:** `PRESCRIBIR_PRUEBA` y `PRESCRIBIR_SEGUIMIENTO` sobre `SOLICITUD_PRUEBA:<id>`, y `CONSULTAR_SEGUIMIENTO` sobre `PACIENTE:<id>`. Si la auditoría falla, la excepción se propaga y no se guarda ni se devuelve nada. Es un fallo cerrado: no se silencia ningún error (`D-033`).
  - Se mantiene el constructor `PrescripcionService(repositorio, usuarios)`. Con él, las operaciones autorizadas lanzan `IllegalStateException`. Se añade el constructor con `IAuditoriaService`. `PrescripcionController` admite los dos servicios. `SescamApplicationBootstrap` (integración E2E) inyecta `auditoriaService`; es una sola línea, con el visto bueno de la responsable del módulo.
  - **Suite `PrescripcionSeguimientoCalidadIso25010Test`:**
    - Eficiencia (`RNF-01`): `assertTimeout` ≤ 300 ms por operación, consulta sobre 5.000 prescripciones ≤ 1,5 s y P95 ≤ 1,5 s con 200 usuarios concurrentes.
    - Seguridad (`RNF-05`/`RNF-06`): matriz RBAC por rol y auditoría obligatoria.
    - Fiabilidad (`RNF-07`): caídas simuladas con `@Mock` de los Módulos 5 (usuarios) y de auditoría, sin estados a medias y con recuperación.
    - Mantenibilidad (`RNF-09`): solo se importan `common` y el propio módulo, el `pom.xml` solo depende de `modulo-common-interfaces` y los colaboradores son interfaces `private final`.
    - `RNF-02` (visor DICOM) no aplica a este módulo.
  - **Diagramas:** 12 `.puml` versionados en `docs/diagramas/modulo-prescripcion-seguimiento/`, con el estilo, la paleta y los metadatos del resto de módulos, para importar en Visual Paradigm 18.1. Se actualiza `01-diseno/06-diseno-mod02-prescripcion-seguimiento.puml`.
  - El `pom.xml` del módulo no cambia de plugins (JaCoCo 0.8.12, umbral 0.80, igual que los Módulos 1 y 3); solo se añaden los comentarios de homogeneización.
- **Consecuencias:**
  - 62 tests en el módulo: 97,87 % de instrucciones y 84,69 % de ramas con JaCoCo.
  - El portal y el gateway del frontend siguen usando las operaciones del contrato común, sin RBAC. Para llevar el control de acceso hasta el cliente hay que ampliar `IPrescripcionService` o el gateway con el `usuarioId` autenticado. Es una decisión de equipo pendiente con el coordinador (`D-036`).
  - La auditoría se escribe antes de guardar. Si fallara la persistencia, quedaría una traza de un intento no completado. Con el repositorio en memoria no ocurre; se revisará al introducir persistencia real.
  - Los `.png` de los diagramas no se generan en esta tarea: se exportarán desde Visual Paradigm (`SESCAM.vpp`, `Team > Commit`) antes de cerrar `#99`.
  - Con el JDK 27 local, JaCoCo 0.8.12 falla (`Unsupported class file major version 71`). La verificación se hace con Temurin 17, el mismo JDK que el CI (`.github/workflows/maven.yml`).

---

### D-055 · Diagramas por caso de uso en Visual Paradigm mediante XML y PNG exportados de VP (#70, #98–#103)
- **Fecha:** 09/12/2026 · **Fase:** Transición (It. N.3) · **Responsable:** Jorge Prado Novillo · **PR:** #122 y #123
- **Contexto:** Los diagramas por caso de uso de los Módulos 1, 4 y 6 estaban en `develop` como `.puml`, pero `SESCAM.vpp` solo tenía los del Módulo 3, el 5 y el 7. En Visual Paradigm 18.1 CE del equipo del coordinador no aparece `File > Import > PlantUML`, y dibujar a mano 40 diagramas ya modelados duplicaba el trabajo y el riesgo de errores. Al mismo tiempo, Inés importó por su cuenta los 12 diagramas del Módulo 2 (revisiones 16 a 18 de Teamwork), así que tras el `Team > Update` el Módulo 2 quedó repetido.
- **Decisión:**
  - Los `.puml` siguen siendo la fuente versionada. A partir de ellos se genera un XML nativo de VP que se importa con la línea de comandos de VP 18.1 (`com.vp.cmd.ImportXML`), reutilizando por identificador los actores, casos de uso y clases que ya existen.
  - Siempre se prueba primero en una copia de `SESCAM.vpp`. Sobre la copia de trabajo de Teamwork solo se importa con VP cerrado, después de `Team > Update` y con copia de seguridad; luego el coordinador revisa en VP y hace `Team > Commit`.
  - Del Módulo 2 se conserva la versión de Inés y se eliminan los duplicados: diagramas, miembros con sufijo `2` y asociaciones repetidas (revisiones 20 y 21).
  - Los `.png` de `docs/diagramas/` son exportaciones de VP (`ExportDiagramImage`), pasadas a RGB con fondo blanco.
- **Consecuencias:**
  - `SESCAM.vpp` tiene `115` diagramas desde la revisión 21 (09/12). Los PNG están en `develop` con las PR #122 (Módulos 1, 4, 5, 6 y 7 y diseños `01` y `05`) y #123 (Módulo 2 y diseño `06`).
  - `ImportXML` fusiona por identificador: añade y actualiza, pero nunca borra. Para cambiar un diagrama hay que reutilizar los identificadores de sus formas y conectores, y un modelo no se puede mover de paquete por XML porque queda en los dos sitios.
  - El tamaño de las cajas puede variar algo entre equipos porque depende de las fuentes instaladas; el contenido es el mismo.

---

### D-056 · Especificación textual de los 24 casos de uso a partir del código y `SESCAM.vpp` versionado (#104)
- **Fecha:** 11/12/2026 · **Fase:** Transición (It. N.3) · **Responsable:** Jorge Prado Novillo · **Issue:** #104
- **Contexto:** La #104 pedía la especificación textual de los 24 CU (actor, precondiciones, flujo principal, flujos alternativos, postcondiciones y reglas) en VP y en la wiki, y el `.vpp` versionado en el repositorio. Las descripciones de VP se escribieron en noviembre y algunas ya no coincidían con el código: `CU-01` y `CU-17` seguían como «Parcial», `CU-06` dejaba la solicitud en un estado `SOLICITADA` que no existe (es `PENDIENTE_CITACION`) y `CU-11` pedía un intervalo de fechas que el método no recibe.
- **Decisión:**
  - La fuente de la especificación es el código de `develop` y los diagramas de secuencia. Cada flujo alternativo indica el paso en el que se desvía y la excepción o respuesta real con la que termina, y cada ficha enlaza el servicio, el controlador, los tests y el diagrama de secuencia.
  - Se publica en la wiki, en la página [Especificación de los 24 casos de uso](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Especificacion-de-casos-de-uso), enlazada desde *Requisitos y casos de uso*.
  - En VP va en la descripción de cada caso de uso y en sus campos *Pre Conditions* y *Post Conditions*. Se importa con un XML que solo contiene los 24 casos de uso, porque importar el proyecto completo tocaba 1045 modelos y cambiaba el orden de los elementos de 18 diagramas. Con el XML parcial solo cambian esos 24 casos de uso, y `CU-01` pasa de *Implemented* a *Tested*, como el resto.
  - No se usan los pasos de *Flow of Events* de VP: el proyecto no tiene ninguno que sirva de modelo y la descripción es lo que se ve y se exporta.
  - `SESCAM.vpp` se versiona en `docs/diagramas/` como copia del último `Team > Commit`. Teamwork sigue siendo el original. Las copias de seguridad de VP (`*.vpp.bak*`, `*.vpp.orig`, `*.vpp.lck`, `.vpprefdata`) ya estaban en `.gitignore`.
- **Consecuencias:**
  - La especificación vive en dos sitios. Si cambia el comportamiento de un caso de uso, su responsable actualiza la ficha de la wiki y el coordinador la vuelca en VP y renueva la copia del `.vpp`.
  - El `.vpp` es binario (unos 13 MB): Git no muestra diferencias, así que cada cambio se explica en el mensaje del commit.
  - Al escribir la especificación salió la desviación de `D-057`.

---

### D-057 · Desviación: el recordatorio de cita de `CU-02` no se envía desde `CU-13`
- **Fecha:** 11/12/2026 · **Responsable del registro:** Jorge Prado Novillo · **Módulos afectados:** Módulo 1 (`CU-13`) y Módulo 4 (`CU-02`)
- **Contexto:** El modelo de casos de uso y la matriz de trazabilidad dicen que `CU-13` incluye `CU-02` para avisar al paciente de su cita. El Módulo 4 tiene la operación `enviarRecordatorioCita(citaId, pacienteId)` en el contrato `INotificacionesCalidadService` y en `NotificacionController`, con sus tests. Sin embargo, `CitacionServiceImpl.asignarCita` no la llama: el Módulo 1 no recibe ese contrato y `SescamApplicationBootstrap` no lo conecta.
- **Decisión:** Se registra como desviación y la especificación de `CU-02` y `CU-13` describe el comportamiento real. Corregirlo supone inyectar `INotificacionesCalidadService` en `CitacionServiceImpl`, llamar al recordatorio después de guardar la cita y conectarlo en `SescamApplicationBootstrap`. Lo deciden los responsables del Módulo 1 con el coordinador (`D-036`).
- **Consecuencias:** Mientras no se corrija, el recordatorio de cita solo se envía si se llama directamente a la operación del Módulo 4. Un fallo del recordatorio no debería deshacer la cita, igual que en `D-053` con los envíos al firmar un informe.

---

### D-058 · Conservación de ramas históricas, `develop` como rama por defecto y `AGENTS.md` (#71, #72)
- **Fecha:** 12/12/2026 · **Fase:** Transición (It. N.4–N.5) · **Responsable:** Jorge Prado Novillo (coordinación SCMP, `D-036`) · **Issues:** `#71`, `#72`
- **Contexto:** Al preparar el cierre final hacia `v1.0.0` (`#72`) y revisar la lista de verificación de la asignatura (*Gestión de configuración: Git Flow y SemVer* y *Ejemplo de PR con `AGENTS.md`*), se identificaron tres desajustes menores de configuración frente a las directrices docentes: (1) el repositorio mantenía `main` como rama por defecto en lugar de `develop`, lo que impedía que `Closes #N` en PRs hacia `develop` cerrase las issues automáticamente; (2) `DIAGNOSTICO_SESCAM.md` recomendaba eliminar ~53 ramas remotas ya fusionadas u obsoletas al cerrar `v1.0.0`, mientras que la directriz docente pide expresamente que **las ramas no se borren**; y (3) aunque las reglas para agentes de IA estaban en `CONTEXT.md` y `D-037`, faltaba un fichero estándar `AGENTS.md` en la raíz del repositorio y una hoja exportable de imputación de horas (`.xlsx`/`.csv`) junto a `PLAN.md`.
- **Decisión:**
  - **Conservar todas las ramas:** Se anula la recomendación previa de eliminar ramas remotas en `#72` (`DIAGNOSTICO_SESCAM.md`). Todas las ramas (`feature/*`, `fix/*`, `docs/*`, `hotfix/*`, `release/*`) permanecen en remoto como evidencia histórica de trazabilidad; para evitar colisiones `MAX_PATH` en Windows se exige crear nuevas ramas con nombres cortos.
  - **`develop` pasa a ser la rama por defecto** del repositorio en GitHub (`gh repo edit --default-branch develop`). Se verifica previamente que el Ruleset `Proteger main y develop` protege explícitamente ambas ramas (`refs/heads/main` y `refs/heads/develop`) con check `build` y `1` aprobación distinta del autor, sin bypass para administradores.
  - **Añadir [`AGENTS.md`](AGENTS.md)** en la raíz del repositorio enlazando `CONTEXT.md`, `DECISIONS.md` (`D-037`), `PLAN.md`, `mvn -B clean verify`, las 3 características ISO/IEC 25010 prioritarias y las reglas de PR/CI.
  - **Publicar la hoja de imputaciones** [`docs/imputaciones-horas-3B2.02.xlsx`](docs/imputaciones-horas-3B2.02.xlsx) (y su respaldo [`docs/imputaciones-horas-3B2.02.csv`](docs/imputaciones-horas-3B2.02.csv)) con `Fin Previsto`, `Fin Real`, `Versión Módulo` e imputaciones reales del equipo (`#71`).
- **Consecuencias:**
  - `develop` queda configurada como rama por defecto desde el `12/12/2026`, habilitando el autocierre de issues con `Closes #N` en futuras PRs hacia `develop` y cumpliendo literalmente la configuración de Git Flow de la asignatura.
  - El equipo no ejecutará borrados de ramas remotas ni locales de entregas pasadas durante el cierre de `v1.0.0` (`#72`).
  - *Actualización (12/12/2026):* tras publicar `v1.0.0`, la rama por defecto vuelve a ser `main` (`D-062`); lo demás de esta decisión sigue vigente.

---

### D-059 · Orden cronológico determinista de firmas de consentimiento en M3 (`ConsentimientoRepositoryInMemory`)
- **Fecha:** 12/12/2026 · **Fase:** Transición (It. N.4) · **Responsable:** Jorge Prado Novillo (`@jorgeeprado`) · **Módulo afectado:** `modulo-realizacion-informes-dicom` (`CU-22` / `RN-04`)
- **Contexto:** Durante las pruebas funcionales extremo a extremo del Portal Web (`http://127.0.0.1:8080`), tras firmar un consentimiento válido (`eGFR = 88,5`) para `PAC-2` y firmar posteriormente otro contraindicado (`eGFR = 20,0`), `validarConsentimientoPrevio` devolvía `true` de forma intermitente. La causa raíz residía en `ConsentimientoRepositoryInMemory`, que almacenaba las entidades en un `ConcurrentHashMap`: al generar IDs aleatorios `CONS-<UUID>` y recorrer `storage.values().stream().reduce((a, b) -> b)`, la iteración seguía el orden arbitrario de los *buckets* hash en lugar del orden cronológico de firma.
- **Decisión:**
  - Sustituir el almacén interno por `LinkedHashMap` con acceso sincronizado (`synchronized (storage)`), reinsertando al final en `guardar(...)` (`storage.remove` + `storage.put`) para garantizar invariablemente que `buscarPorPacienteYPrueba(...)` recupere la **última firma registrada**.
  - Añadir pruebas deterministas de inserciones sucesivas con IDs desordenados alfabéticamente y verificación secuencial en `ConsentimientoRepositoryInMemoryTest` (`testUltimaFirmaPrevaleceSobreAnteriores`) y `ConsentimientoServiceTest` (`testUltimaFirmaPrevaleceEnValidacionSecuencial`).
  - Mantener este cambio en rama independiente (`fix/m3-orden-consentimientos`) respecto a la evolución de interfaz web para revisar e integrar primero el *hotfix* de dominio/persistencia de M3.
- **Consecuencias:** Cualquier nueva declaración contraindicada (`eGFR < 30`, alergia al yodo o marcapasos) invalida de inmediato y de forma determinista el permiso previo del paciente (`valido: false`) y una firma válida posterior vuelve a habilitarlo.

---

### D-060 · Rediseño clínico HIS/RIS del Portal Web, guardarraíl `X-Portal-Rol` y alcance de confirmación de citas (`CU-01`)
- **Fecha:** 12/12/2026 · **Fase:** Transición (It. N.4) · **Responsable:** Jorge Prado Novillo (`@jorgeeprado`) · **Rama:** `feat/portal-web-ui` · **Capas afectadas:** `frontend` + `docs/manual/manual-usuario-sescam.md` (sin alterar contratos de `modulo-common-interfaces`)
- **Contexto:** Una auditoría clínica y funcional sobre `http://127.0.0.1:8080` detectó estética de plantilla genérica (hero superior, degradados, sombras difusas, toasts bloqueantes y códigos académicos) y brechas de seguridad clínica en interfaz: ausencia de restricción de perfil en rutas web sensibles, formularios que conservaban otro paciente al seleccionar el censo externo (`CIP-CENSO-7788`), visor DICOM que mostraba un estudio cerebral ajeno sin distinguir si el paciente tenía estudios reales, prescripción sin indicación clínica y desajuste visual del KPI de solicitudes en el arranque limpio.
- **Decisión:**
  - **Interfaz clínica HIS/RIS (`index.html`, `portal.css`, `portal.js` y activos en `/assets/img/`):** barra superior corporativa y banda fija del paciente activo en una línea (`#F2F3F5`/`#FFFFFF`/`#003A5D`/`#00558C`/`#B00020`), menú lateral único por pestañas filtradas por rol, modales HTML propios no bloqueantes (`#confirm-modal`), toasts no intrusivos en esquina inferior derecha y cajón `<details>` para demostración E2E/REST.
  - **Seguridad clínica en cliente y fachada web (`SescamWebPortalServer`):**
    1. Nuevos endpoints `/api/pacientes`, `/api/consentimientos` (incluyendo `"valido"` en `POST` y `GET`), `/api/citas/confirmar` y `/api/incidencias`, más servicio estricto de activos estáticos mediante lista blanca `ASSETS_PERMITIDOS`.
    2. Guardarraíl **`exigirRolWeb` / `X-Portal-Rol`** (`403`) en `POST /api/prescripciones`, `POST /api/citas/asignar`, `POST /api/informes/firmar`, `GET /api/auditoria` y `GET /api/cuadro-mando`. **Se documenta expresamente** que `X-Portal-Rol` es una restricción de perfil simulado en la interfaz web y **no sustituye autenticación SSO real con tokens** (las llamadas sin cabecera siguen operativas por retrocompatibilidad con `SescamEndToEndIntegrationTest` y herramientas CLI).
    3. En perfil `PACIENTE`, el selector global de paciente queda forzado y bloqueado en `PAC-1`; al seleccionar el censo externo (`CIP-CENSO-7788`), todos los formularios clínicos y el visor DICOM quedan deshabilitados en modo solo consulta.
    4. `POST /api/prescripciones` exige `indicacion` o `justificacion` no vacías (`400`); en firma de informe (`firmarInforme`), las pruebas que requieren consentimiento (`TAC-CRANEO`) bloquean la firma ante consentimiento contraindicado y exigen confirmación modal explícita si está pendiente; el visor muestra `SERIE DE EJEMPLO (DEMO)` cuando el paciente no tiene estudios en historial.
    5. **`CU-01` (`confirmarCita` en Módulo 1):** se documenta que `confirmarCita` valida la titularidad (`RN-02`) sin persistir cambio de estado en el repositorio de citas; la interfaz mantiene el estado visual de confirmación durante la sesión del navegador y vuelve a `PROGRAMADA` al recargar.
- **Consecuencias:** La estación clínica local (`http://127.0.0.1:8080`) supera todas las validaciones funcionales y visuales sin modificar los contratos compartidos ni romper la independencia entre módulos (`RNF-09`).

### D-061 · Consolidación de `0.5.0-SNAPSHOT` en `v1.0.0`, cierre de `#71` y corte `release/v1.0.0` (`#72`)
- **Fecha:** 12/12/2026 · **Fase:** Transición (It. N.4–N.5) · **Responsable:** Jorge Prado Novillo (Coordinación SCMP, `D-036`) · **Issues:** `#71`, `#72`
- **Contexto:** Tras fusionar en `develop` (`7ff00af`) la [PR #132](https://github.com/jorgeeprado/2026-ISO2-3B2.02/pull/132) (aprobada por `@marcoss66`, cierre automático de `#71` con los `7 / 7` integrantes y `240,5 h` reales imputadas, consenso `9 / 10` y capturas HIS/RIS renovadas), no existe divergencia respecto a `origin/main` (`a2a7d24` es ancestro directo de `7ff00af`). Siguiendo la hoja de ruta de `D-045` y `#72`, no se publica una release intermedia `v0.5.0` independiente sino que todo el trabajo de la Oleada 4 + Iteración N converge en `v1.0.0`.
- **Decisión:**
  - **Rama `release/v1.0.0` → `main`:** Crear `release/v1.0.0` desde `develop` (`7ff00af`) y actualizar los **`12` ficheros `pom.xml`** (padre, `modulo-common-interfaces`, `backend` y sus 7 módulos, `frontend` e `integracion-e2e`) de `0.5.0-SNAPSHOT` a **`1.0.0`** sin calificadores `-SNAPSHOT`.
  - **Consolidación SemVer (`D-045`):** Documentar en `PLAN.md`, Wiki y Excel que el ciclo `0.5.0-SNAPSHOT` (`PR #83`..`PR #132`) queda consolidado directamente en la Release **`v1.0.0`** en `main`.
  - **Trazabilidad en rama por defecto `develop` (`D-058`):** Dado que la rama por defecto es `develop`, la PR de `release/v1.0.0` hacia `main` usa `Ref #72`; tras el *Approve* por pares y la fusión a `main`, se creará el tag y GitHub Release `v1.0.0` y se retrofusionará `main` hacia `develop` (con `Closes #72`), conservando todas las ramas históricas sin borrarlas (`D-058`).
- **Consecuencias:** El reactor completo de `12` artefactos compila y supera `mvn -B clean verify` con versión `1.0.0` (`650` tests en verde y `8 / 8` checks de JaCoCo) antes de pasar a `main`.



---

### D-062 · `main` vuelve a ser la rama por defecto tras liberar `v1.0.0` (`#72`)
- **Fecha:** 12/12/2026 · **Fase:** Transición (It. N.5) · **Responsable:** Jorge Prado Novillo (coordinación SCMP, `D-036`) · **Issues:** `#72`
- **Contexto:** `D-058` puso `develop` como rama por defecto para que `Closes #N` cerrase las issues al fusionar en `develop` durante el desarrollo. Con la [PR #133](https://github.com/jorgeeprado/2026-ISO2-3B2.02/pull/133) fusionada y la [release `v1.0.0`](https://github.com/jorgeeprado/2026-ISO2-3B2.02/releases/tag/v1.0.0) publicada sobre `main` (`32bbb38`), el desarrollo está cerrado. Lo que se entrega y se corrige el `15/12/2026` es la versión estable de `main`, y es lo que debe verse al abrir el repositorio, igual que en los tres repositorios de la Parte Testing.
- **Decisión:**
  - **`main` pasa a ser la rama por defecto** del repositorio en GitHub (`gh repo edit --default-branch main`, 12/12/2026). Sustituye a ese punto de `D-058`; el resto de `D-058` (no borrar ramas, `AGENTS.md` y hoja de horas) sigue vigente.
  - **El flujo Git no cambia:** las ramas de trabajo siguen partiendo de `develop` y volviendo a `develop` por PR, y `main` solo recibe ramas `release/vX.Y.Z` o `hotfix/...`. El Ruleset `Proteger main y develop` (check `build` y `1` aprobación distinta del autor) no se toca.
- **Consecuencias:**
  - `Closes #N` solo cierra issues automáticamente en PR hacia `main`. En las PR hacia `develop` (como la retrofusión de la [PR #134](https://github.com/jorgeeprado/2026-ISO2-3B2.02/pull/134)) la issue se cierra a mano al fusionar.
  - Al abrir el repositorio se ven el `README.md` y el código de `v1.0.0`, y las nuevas PR proponen `main` como base: en el trabajo diario hay que elegir `develop` como base.

---

### D-063 · Versión propia por módulo, `-SNAPSHOT` en `develop` y Spring Boot solo en el Módulo 4 (revisión de la profesora, 14/12)
- **Fecha:** 14/12/2026 · **Fase:** Transición · **Responsable:** Jorge Prado Novillo (coordinación SCMP, `D-036`) · **Rama:** `chore/versiones-modulos`
- **Contexto:** En su revisión del 14/12, la profesora señaló que los `pom.xml` de los módulos no tenían versión propia (todos heredaban la del padre y estaban en `1.0.0`), que `develop` seguía en `1.0.0` después de la release, que el padre gestionaba las dependencias internas con `${project.version}` y que la columna de versión de *Planificación* ponía `0.1.0-SNAPSHOT` en todas las iteraciones.
- **Decisión:**
  - **Cada módulo es un componente con su propia versión** en su `pom.xml` (`<version>` debajo de `<artifactId>`). La versión sube `0.1.0` cada vez que el módulo integra un caso de uso, en el orden real de integración (por ejemplo, `modulo-citas-agendas`: `CU-13` 0.1.0, `CU-08` 0.2.0, `CU-01` 0.3.0, `CU-23` 0.4.0, `CU-14` 0.5.0 y `CU-15` 0.6.0). Con la release `v1.0.0` todos los módulos, ya completos, quedaron en `1.0.0`.
  - **En `develop` las versiones van con `-SNAPSHOT`** y solo la rama `release/*` se lo quita. Tras `v1.0.0`: padre y agregador `backend` en `1.1.0-SNAPSHOT`, `modulo-notificaciones-calidad` en `1.1.0-SNAPSHOT` (control de permisos de la PR #136) y el resto de módulos, `frontend` e `integracion-e2e` en `1.0.1-SNAPSHOT`. `main` se queda en la release `v1.0.0` publicada.
  - **Una propiedad por módulo en el padre** (`common.version`, `citas.version`, `prescripcion.version`, `informes.version`, `notificaciones.version`, `usuarios.version`, `catalogo.version`, `analitica.version` y `frontend.version`). El `dependencyManagement` del padre y las dependencias de `integracion-e2e` las usan en lugar de `${project.version}`. Al cambiar la versión de un módulo hay que actualizar su `pom.xml` y su propiedad en el padre.
  - **Spring Boot:** el padre no importa Spring Boot. Solo `modulo-notificaciones-calidad` importa `spring-boot-dependencies` (`3.4.2`) en su propio `dependencyManagement`, porque es el único módulo con API REST y JPA (`CU-02`, `CU-04`, `CU-24`). Los demás módulos son Java puro con JUnit 5 y Mockito, gestionados por el padre.
  - **Planificación:** la columna de versión de la wiki y de `PLAN.md` pasa a ser *Versión del módulo (pom)*, con el criterio anterior.
- **Consecuencias:** `mvn -B clean verify` sigue pasando con el reactor en las nuevas versiones: 655 tests, 0 fallos y los checks de JaCoCo cumplidos. Hasta `v1.0.0` los `pom.xml` heredaban la versión del padre, así que la columna de *Planificación* para esas iteraciones muestra la versión que corresponde a cada módulo con este criterio, no la que ponía entonces el `pom.xml`. Este criterio se aplica desde la próxima release.

---

### D-064 · Las iteraciones se ejecutaron en paralelo por módulo (revisión de la profesora, 14/12)
- **Fecha:** 14/12/2026 · **Fase:** Transición · **Responsable:** Jorge Prado Novillo (coordinación) · **Acta:** nº 18
- **Contexto:** En *Planificación*, casi todas las iteraciones empiezan el 28/10 y algunas acaban antes que otras que iban antes en el plan (la It. 11, `CU-22`, terminó el 04/11 y la It. 1, `CU-17`, el 03/12). La profesora pidió explicarlo y poner la fecha real de inicio y las horas reales.
- **Decisión:**
  - Se deja constancia de que el plan numeraba las iteraciones en serie (`PLAN.md`), pero el trabajo se repartió por módulos (`D-002`) y cada responsable avanzó sus casos de uso en paralelo. Era posible porque los módulos solo dependen de `modulo-common-interfaces` (`RNF-09`). El 28/10 es la fecha en que se repartieron los casos de uso, no la de inicio real.
  - El orden real dentro de cada módulo dependió de cada responsable. Algunas iteraciones tempranas acabaron tarde por retrabajo: `CU-17` se rehízo el 03/12 para alinearla con el contrato común (PR #96) y `CU-14` y `CU-15` se cerraron el 29/11.
  - **Inicio previsto** y **Fin Previsto** no se tocan. Se añaden **Inicio real** (primer commit de la primera PR del caso de uso, sacado del historial de GitHub) y **Horas reales** (lo imputado en `#71`, 240,5 h en total; lo imputado en bloque por módulo se reparte a partes iguales entre sus casos de uso y se marca con «≈»).
- **Consecuencias:** las tablas de *Planificación* (wiki) y de `PLAN.md` muestran a la vez el plan y lo que pasó. El paralelismo se comentó con el equipo en el acta nº 18.
