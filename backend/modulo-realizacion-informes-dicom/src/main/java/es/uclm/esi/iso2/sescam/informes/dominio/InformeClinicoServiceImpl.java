package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.informes.persistencia.IInformeRadiologicoRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Servicio de dominio para la creación, consulta, firma digital de informes radiológicos,
 * visor DICOM (CU-09) y consulta longitudinal del historial de pruebas (CU-03).
 *
 * <p>Cumple RN-05 (herencia MEDICO -> PACIENTE y aislamiento de datos en RNF-05),
 * RN-06 / D-033 (alerta síncrona en CU-24), RN-07 / D-007 (auditoría síncrona en CU-19),
 * RNF-03 (puertos PACS y HCE) y RNF-07 (tolerancia a fallos y cola de reintento HCE).</p>
 */
public class InformeClinicoServiceImpl {

    private static final String ORIGEN_MODULO = "MODULO-3-INFORMES";
    private static final String PERMISO_CONSULTAR_HISTORIAL = "CONSULTAR_HISTORIAL";
    private static final String PERMISO_CONSULTAR_HISTORIAL_CLINICO = "CONSULTAR_HISTORIAL_CLINICO";
    private static final String HCE_NO_DISPONIBLE = "HCE_NO_DISPONIBLE";

    private final IInformeRadiologicoRepository informeRepository;
    private final IPacsClient pacsClient;
    private final IAuditoriaService auditoriaService;
    private final INotificacionesCalidadService notificacionesCalidadService;
    private final IHceClient hceClient;
    private final IUsuariosSeguridadService usuariosSeguridadService;
    private final Clock clock;

    private final Queue<String> colaReintentosHce = new ConcurrentLinkedQueue<>();
    private final Set<String> pendientesSincronizacionHce = ConcurrentHashMap.newKeySet();
    private final Map<String, String> antecedentesHcePorPaciente = new ConcurrentHashMap<>();
    private final Map<String, String> vinculoPacienteUsuario = new ConcurrentHashMap<>();

    public InformeClinicoServiceImpl(IInformeRadiologicoRepository informeRepository,
                                     IPacsClient pacsClient) {
        this(informeRepository, pacsClient, null, null, null, null, Clock.systemDefaultZone());
    }

    public InformeClinicoServiceImpl(IInformeRadiologicoRepository informeRepository,
                                     IPacsClient pacsClient,
                                     IAuditoriaService auditoriaService,
                                     INotificacionesCalidadService notificacionesCalidadService,
                                     IHceClient hceClient) {
        this(informeRepository, pacsClient, auditoriaService, notificacionesCalidadService, hceClient, null, Clock.systemDefaultZone());
    }

    public InformeClinicoServiceImpl(IInformeRadiologicoRepository informeRepository,
                                     IPacsClient pacsClient,
                                     IAuditoriaService auditoriaService,
                                     INotificacionesCalidadService notificacionesCalidadService,
                                     IHceClient hceClient,
                                     Clock clock) {
        this(informeRepository, pacsClient, auditoriaService, notificacionesCalidadService, hceClient, null, clock);
    }

    public InformeClinicoServiceImpl(IInformeRadiologicoRepository informeRepository,
                                     IPacsClient pacsClient,
                                     IAuditoriaService auditoriaService,
                                     INotificacionesCalidadService notificacionesCalidadService,
                                     IHceClient hceClient,
                                     IUsuariosSeguridadService usuariosSeguridadService,
                                     Clock clock) {
        this.informeRepository = Objects.requireNonNull(informeRepository, "El repositorio de informes no puede ser nulo");
        this.pacsClient = Objects.requireNonNull(pacsClient, "El cliente PACS no puede ser nulo");
        this.auditoriaService = auditoriaService;
        this.notificacionesCalidadService = notificacionesCalidadService;
        this.hceClient = hceClient;
        this.usuariosSeguridadService = usuariosSeguridadService;
        this.clock = Objects.requireNonNull(clock, "El reloj no puede ser nulo");
    }

    /**
     * Registra un borrador o informe pendiente de firma vinculado a un estudio DICOM validado en PACS (CU-09).
     */
    public InformeRadiologicoDTO crearInforme(InformeRadiologicoDTO informe) {
        validarDatosCreacion(informe);

        if (!pacsClient.validarEstudioDicom(informe.getStudyInstanceUID())) {
            throw new EstudioDicomNoValidoException("El StudyInstanceUID [" + informe.getStudyInstanceUID()
                    + "] no existe o no es válido en el servidor PACS");
        }

        if (isBlank(informe.getId())) {
            informe.setId("INF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (informe.getFechaCreacion() == null) {
            informe.setFechaCreacion(LocalDateTime.now(clock));
        }

        // Un informe recién creado nunca entra firmado directamente; requiere firma digital explícita.
        EstadoInforme estadoInicial = (informe.getEstado() == EstadoInforme.PENDIENTE_FIRMA)
                ? EstadoInforme.PENDIENTE_FIRMA
                : EstadoInforme.BORRADOR;
        informe.setEstado(estadoInicial);
        informe.setFechaFirma(null);
        informe.setFirmaDigitalHash(null);

        InformeRadiologicoDTO guardado = informeRepository.guardar(informe);
        auditar(guardado.getMedicoRadiologoId(), guardado.getPacienteId(),
                "CREACION", "INFORME_DICOM:" + guardado.getId());
        return guardado;
    }

    /**
     * Consulta un informe radiológico por identificador y registra auditoría síncrona de lectura (RN-07).
     */
    public InformeRadiologicoDTO consultarInforme(String informeId) {
        if (isBlank(informeId)) {
            throw new IllegalArgumentException("El identificador del informe es obligatorio");
        }
        InformeRadiologicoDTO informe = informeRepository.buscarPorId(informeId)
                .orElseThrow(() -> new InformeNoEncontradoException("No existe el informe radiológico [" + informeId + "]"));

        String actor = !isBlank(informe.getMedicoRadiologoId()) ? informe.getMedicoRadiologoId() : informe.getPacienteId();
        auditar(actor, informe.getPacienteId(), "LECTURA", "INFORME_DICOM:" + informeId);
        return informe;
    }

    /**
     * Valida y firma digitalmente un informe radiológico (CU-09).
     *
     * <p>Tras firmarlo, dispara primero la alerta prioritaria de CU-24 si hay hallazgo crítico (RN-06 / D-033),
     * después lo publica en la HCE (RNF-07) y por último avisa al paciente (CU-02). Si falla un envío se intentan
     * igualmente los demás; cada fallo se audita (RN-07) y, al terminar, se propaga el primero, con los siguientes
     * como excepciones suprimidas (D-053). El informe queda firmado aunque falle algún envío.</p>
     */
    public InformeRadiologicoDTO firmarInformeDigitalmente(String informeId,
                                                           String medicoRadiologoId,
                                                           String firmaDigitalHash) {
        if (isBlank(informeId)) {
            throw new IllegalArgumentException("El identificador del informe es obligatorio");
        }
        if (isBlank(medicoRadiologoId)) {
            throw new IllegalArgumentException("El identificador del médico radiólogo es obligatorio");
        }
        if (isBlank(firmaDigitalHash)) {
            throw new IllegalArgumentException("El hash de firma digital es obligatorio");
        }

        InformeRadiologicoDTO informe = informeRepository.buscarPorId(informeId)
                .orElseThrow(() -> new InformeNoEncontradoException("No existe el informe radiológico [" + informeId + "]"));

        if (informe.getEstado() == EstadoInforme.FIRMADO) {
            throw new IllegalStateException("El informe [" + informeId + "] ya se encuentra firmado digitalmente");
        }
        if (isBlank(informe.getHallazgos()) && isBlank(informe.getConclusionDiagnostica())) {
            throw new IllegalStateException("No se puede firmar un informe sin hallazgos ni conclusión diagnóstica");
        }
        if (informe.isHallazgoCritico() && isBlank(informe.getMedicoPrescriptorId())) {
            throw new IllegalArgumentException("El medicoPrescriptorId es obligatorio para emitir alerta por hallazgo crítico (RN-06)");
        }

        informe.setMedicoRadiologoId(medicoRadiologoId);
        informe.setFirmaDigitalHash(firmaDigitalHash);
        informe.setFechaFirma(LocalDateTime.now(clock));
        informe.setEstado(EstadoInforme.FIRMADO);

        InformeRadiologicoDTO firmado = informeRepository.guardar(informe);

        auditar(medicoRadiologoId, firmado.getPacienteId(), "FIRMA", "INFORME_DICOM:" + firmado.getId());

        // RN-06 / D-033: la alerta al prescriptor es prioritaria y sale antes que la HCE y el aviso al paciente.
        // Un envío fallido no impide los siguientes ni se silencia: se audita y se propaga al terminar (D-053).
        RuntimeException falloNotificacion = null;
        if (notificacionesCalidadService != null && firmado.isHallazgoCritico()) {
            String detalle = !isBlank(firmado.getHallazgos())
                    ? firmado.getHallazgos()
                    : firmado.getConclusionDiagnostica();
            falloNotificacion = intentarNotificar(firmado, "ALERTA_CU24_FALLIDA", null,
                    () -> notificacionesCalidadService.emitirAlertaHallazgoCritico(
                            firmado.getMedicoPrescriptorId(),
                            firmado.getId(),
                            detalle));
        }

        if (hceClient != null) {
            intentarPublicarEnHceConCola(firmado);
        }

        if (notificacionesCalidadService != null) {
            falloNotificacion = intentarNotificar(firmado, "AVISO_CU02_FALLIDO", falloNotificacion,
                    () -> notificacionesCalidadService.notificarInformeDisponible(firmado.getPacienteId(), firmado.getId()));
        }

        if (falloNotificacion != null) {
            throw falloNotificacion;
        }
        return firmado;
    }

    /**
     * Reintenta la sincronización con la HCE de los informes que quedaron pendientes por indisponibilidad (RNF-07).
     *
     * @return número de informes sincronizados satisfactoriamente en esta pasada.
     */
    public int reintentarPublicacionesHcePendientes() {
        if (hceClient == null) {
            return 0;
        }
        int totalEnCola = colaReintentosHce.size();
        int sincronizados = 0;
        for (int i = 0; i < totalEnCola; i++) {
            String informeId = colaReintentosHce.poll();
            if (informeId == null) {
                continue;
            }
            Optional<InformeRadiologicoDTO> optInforme = informeRepository.buscarPorId(informeId);
            if (optInforme.isEmpty()) {
                pendientesSincronizacionHce.remove(informeId);
                continue;
            }
            InformeRadiologicoDTO informe = optInforme.get();
            try {
                if (hceClient.publicarInformeEnHce(informe)) {
                    pendientesSincronizacionHce.remove(informeId);
                    sincronizados++;
                    auditar(informe.getMedicoRadiologoId(), informe.getPacienteId(),
                            "SYNC_HCE_REINTENTO_OK", "INFORME_DICOM:" + informeId);
                } else {
                    colaReintentosHce.offer(informeId);
                }
            } catch (RuntimeException ex) {
                colaReintentosHce.offer(informeId);
            }
        }
        return sincronizados;
    }

    public List<String> obtenerInformesPendientesHce() {
        return List.copyOf(pendientesSincronizacionHce);
    }

    public boolean estaPendienteSincronizacionHce(String informeId) {
        return informeId != null && pendientesSincronizacionHce.contains(informeId);
    }

    /**
     * Registra la correspondencia entre el identificador de paciente clínico (PAC-*) y su cuenta RBAC (USU-*),
     * desacoplando ambas identidades para consultas vía IRealizacionInformesService (CU-03 / RNF-05).
     */
    public void registrarVinculoPacienteUsuario(String pacienteId, String usuarioId) {
        if (isBlank(pacienteId) || isBlank(usuarioId)) {
            throw new IllegalArgumentException("pacienteId y usuarioId son obligatorios para vincular identidades");
        }
        vinculoPacienteUsuario.put(pacienteId.trim(), usuarioId.trim());
    }

    public Optional<String> consultarAntecedentesHcePaciente(String pacienteId) {
        if (isBlank(pacienteId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(antecedentesHcePorPaciente.get(pacienteId));
    }

    /**
     * Recupera la serie de imágenes DICOM desde el PACS para el visor clínico y audita el acceso (RNF-02 / RN-07).
     */
    public byte[] cargarSerieDicomVisor(String studyInstanceUID, String usuarioId, String pacienteId) {
        if (isBlank(studyInstanceUID)) {
            throw new IllegalArgumentException("El StudyInstanceUID es obligatorio para abrir el visor DICOM");
        }
        if (isBlank(usuarioId)) {
            throw new IllegalArgumentException("El identificador de usuario es obligatorio para auditar el visor DICOM");
        }
        if (!pacsClient.validarEstudioDicom(studyInstanceUID)) {
            throw new EstudioDicomNoValidoException("El StudyInstanceUID [" + studyInstanceUID + "] no es válido en el PACS");
        }
        byte[] serie = pacsClient.recuperarSerieDicom(studyInstanceUID);
        if (serie == null || serie.length == 0) {
            throw new EstudioDicomNoValidoException("El estudio DICOM [" + studyInstanceUID + "] no devolvió imágenes");
        }
        auditar(usuarioId, pacienteId, "LECTURA", "SERIE_IMAGENES:" + studyInstanceUID);
        return serie;
    }

    /**
     * Consulta el historial longitudinal de pruebas e informes validados de un paciente (CU-03 / RF-03).
     * Resuelve la identidad del usuario asociado al paciente cuando PAC-* difiere de USU-*.
     */
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId) {
        if (isBlank(pacienteId)) {
            throw new IllegalArgumentException("El identificador del paciente es obligatorio");
        }
        String solicitante = resolverUsuarioSolicitantePorDefecto(pacienteId);
        return consultarHistorialPruebas(pacienteId, solicitante);
    }

    /**
     * Consulta el historial longitudinal de informes validados (FIRMADO / ENMENDADO) para un usuario autorizado,
     * enriqueciendo con antecedentes de HCE con tolerancia a fallos (RNF-07), verificando aislamiento de paciente
     * y herencia MEDICO -> PACIENTE (RN-05 / RNF-05), ordenado cronológicamente con auditoría síncrona (RN-07).
     */
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId, String usuarioSolicitanteId) {
        if (isBlank(pacienteId)) {
            throw new IllegalArgumentException("El identificador del paciente es obligatorio");
        }
        if (isBlank(usuarioSolicitanteId)) {
            throw new IllegalArgumentException("El identificador del usuario solicitante es obligatorio");
        }
        if (usuariosSeguridadService != null) {
            if (!usuariosSeguridadService.verificarPermiso(usuarioSolicitanteId, PERMISO_CONSULTAR_HISTORIAL)) {
                throw new SecurityException("Acceso denegado (RBAC / RN-05): el usuario ["
                        + usuarioSolicitanteId + "] no tiene permiso " + PERMISO_CONSULTAR_HISTORIAL);
            }
            boolean esRolClinicoOAdmin = usuariosSeguridadService.verificarPermiso(
                    usuarioSolicitanteId, PERMISO_CONSULTAR_HISTORIAL_CLINICO);
            if (!esRolClinicoOAdmin && !esPropietarioDelHistorial(pacienteId, usuarioSolicitanteId)) {
                throw new SecurityException("Acceso denegado (RNF-05): el paciente ["
                        + usuarioSolicitanteId + "] no está autorizado para consultar el historial de [" + pacienteId + "]");
            }
        }

        List<InformeRadiologicoDTO> historial = informeRepository.buscarPorPacienteId(pacienteId).stream()
                .filter(InformeClinicoServiceImpl::esInformeValidado)
                .sorted(Comparator
                        .comparing(InformeClinicoServiceImpl::fechaOrdenHistorial,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(InformeRadiologicoDTO::getId, Comparator.nullsLast(String::compareTo)))
                .toList();

        consultarAntecedentesHceConTolerancia(pacienteId, usuarioSolicitanteId);
        auditar(usuarioSolicitanteId, pacienteId, "LECTURA", "HISTORIA_CLINICA:" + pacienteId);
        return historial;
    }

    /**
     * Ejecuta un envío de notificación sin que su fallo impida los siguientes (RN-06 / D-033, D-053).
     * El fallo se audita (RN-07) y se acumula: se conserva el primero y los demás quedan como suprimidos.
     */
    private RuntimeException intentarNotificar(InformeRadiologicoDTO firmado,
                                               String accionAuditoria,
                                               RuntimeException falloPrevio,
                                               Runnable envio) {
        try {
            envio.run();
            return falloPrevio;
        } catch (RuntimeException ex) {
            auditar(firmado.getMedicoRadiologoId(), firmado.getPacienteId(),
                    accionAuditoria, "INFORME_DICOM:" + firmado.getId());
            if (falloPrevio == null) {
                return ex;
            }
            if (falloPrevio != ex) {
                falloPrevio.addSuppressed(ex);
            }
            return falloPrevio;
        }
    }

    private void intentarPublicarEnHceConCola(InformeRadiologicoDTO firmado) {
        try {
            boolean publicado = hceClient.publicarInformeEnHce(firmado);
            if (publicado) {
                pendientesSincronizacionHce.remove(firmado.getId());
            } else {
                encolarPendienteHce(firmado, "PUBLICACION_HCE_RECHAZADA");
            }
        } catch (RuntimeException ex) {
            encolarPendienteHce(firmado, "PUBLICACION_HCE_FALLIDA");
        }
    }

    private void encolarPendienteHce(InformeRadiologicoDTO firmado, String motivoAuditoria) {
        if (pendientesSincronizacionHce.add(firmado.getId())) {
            colaReintentosHce.offer(firmado.getId());
        }
        auditar(firmado.getMedicoRadiologoId(), firmado.getPacienteId(),
                motivoAuditoria, "SYNC_HCE_PENDIENTE:" + firmado.getId());
    }

    private void consultarAntecedentesHceConTolerancia(String pacienteId, String usuarioSolicitanteId) {
        if (hceClient == null) {
            return;
        }
        String claveHce = resolverClaveHce(pacienteId);
        try {
            String antecedentes = hceClient.consultarAntecedentesAlergiasHce(claveHce);
            if (!isBlank(antecedentes)) {
                antecedentesHcePorPaciente.put(pacienteId, antecedentes.trim());
                auditar(usuarioSolicitanteId, pacienteId, "LECTURA_HCE", "HCE_ANTECEDENTES:" + claveHce);
            } else {
                antecedentesHcePorPaciente.put(pacienteId, HCE_NO_DISPONIBLE);
                auditar(usuarioSolicitanteId, pacienteId, "CONSULTA_HCE_VACIA", "HCE_ANTECEDENTES:" + claveHce);
            }
        } catch (RuntimeException ex) {
            antecedentesHcePorPaciente.put(pacienteId, HCE_NO_DISPONIBLE);
            auditar(usuarioSolicitanteId, pacienteId, "CONSULTA_HCE_FALLIDA", "HCE_ANTECEDENTES:" + claveHce);
        }
    }

    private String resolverClaveHce(String pacienteId) {
        if (usuariosSeguridadService != null) {
            try {
                PacienteDTO paciente = usuariosSeguridadService.obtenerPaciente(pacienteId);
                if (paciente != null && !isBlank(paciente.getCip())) {
                    return paciente.getCip().trim();
                }
            } catch (RuntimeException ignored) {
                // Tolerancia a fallos ante indisponibilidad del servicio de censo
            }
        }
        return pacienteId;
    }

    private String resolverUsuarioSolicitantePorDefecto(String pacienteId) {
        String vinculado = vinculoPacienteUsuario.get(pacienteId);
        if (!isBlank(vinculado)) {
            return vinculado;
        }
        if (usuariosSeguridadService == null) {
            return pacienteId;
        }
        if (usuariosSeguridadService.verificarPermiso(pacienteId, PERMISO_CONSULTAR_HISTORIAL)) {
            return pacienteId;
        }
        try {
            PacienteDTO paciente = usuariosSeguridadService.obtenerPaciente(pacienteId);
            if (paciente != null) {
                for (String candidato : new String[]{paciente.getCip(), paciente.getEmail(), paciente.getDni()}) {
                    if (!isBlank(candidato)
                            && usuariosSeguridadService.verificarPermiso(candidato.trim(), PERMISO_CONSULTAR_HISTORIAL)) {
                        return candidato.trim();
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Fallback seguro al identificador recibido
        }
        return pacienteId;
    }

    private boolean esPropietarioDelHistorial(String pacienteId, String usuarioSolicitanteId) {
        if (pacienteId.equals(usuarioSolicitanteId)) {
            return true;
        }
        String vinculado = vinculoPacienteUsuario.get(pacienteId);
        if (!isBlank(vinculado) && vinculado.equals(usuarioSolicitanteId)) {
            return true;
        }
        if (usuariosSeguridadService != null) {
            try {
                PacienteDTO paciente = usuariosSeguridadService.obtenerPaciente(pacienteId);
                if (paciente != null) {
                    return coincideIgnorandoMayusculas(usuarioSolicitanteId, paciente.getId())
                            || coincideIgnorandoMayusculas(usuarioSolicitanteId, paciente.getCip())
                            || coincideIgnorandoMayusculas(usuarioSolicitanteId, paciente.getDni())
                            || coincideIgnorandoMayusculas(usuarioSolicitanteId, paciente.getEmail());
                }
            } catch (RuntimeException ignored) {
                return false;
            }
        }
        return false;
    }

    private static boolean coincideIgnorandoMayusculas(String a, String b) {
        return !isBlank(a) && !isBlank(b) && a.trim().equalsIgnoreCase(b.trim());
    }

    private static boolean esInformeValidado(InformeRadiologicoDTO informe) {
        EstadoInforme estado = informe.getEstado();
        return estado == EstadoInforme.FIRMADO || estado == EstadoInforme.ENMENDADO;
    }

    private static LocalDateTime fechaOrdenHistorial(InformeRadiologicoDTO informe) {
        return informe.getFechaFirma() != null ? informe.getFechaFirma() : informe.getFechaCreacion();
    }

    private void validarDatosCreacion(InformeRadiologicoDTO informe) {
        if (informe == null) {
            throw new IllegalArgumentException("El informe radiológico no puede ser nulo");
        }
        if (isBlank(informe.getPacienteId())) {
            throw new IllegalArgumentException("El identificador del paciente es obligatorio");
        }
        if (isBlank(informe.getMedicoRadiologoId())) {
            throw new IllegalArgumentException("El identificador del médico radiólogo es obligatorio");
        }
        if (isBlank(informe.getStudyInstanceUID())) {
            throw new IllegalArgumentException("El StudyInstanceUID es obligatorio para vincular el estudio DICOM");
        }
    }

    private void auditar(String usuarioId, String pacienteId, String accion, String recurso) {
        if (auditoriaService != null) {
            auditoriaService.registrarAccesoClinico(usuarioId, pacienteId, accion, recurso, ORIGEN_MODULO);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
