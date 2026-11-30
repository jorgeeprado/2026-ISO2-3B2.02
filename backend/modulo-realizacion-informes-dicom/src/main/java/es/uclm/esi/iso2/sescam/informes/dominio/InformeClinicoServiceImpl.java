package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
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
import java.util.Objects;
import java.util.UUID;

/**
 * Servicio de dominio para la creación, consulta, firma digital de informes radiológicos,
 * visor DICOM (CU-09) y consulta longitudinal del historial de pruebas (CU-03).
 *
 * <p>Cumple RN-05 (acceso PACIENTE/MEDICO vía RBAC), RN-06 / D-033 (alerta síncrona en CU-24),
 * RN-07 / D-007 (auditoría síncrona en CU-19) y RNF-03 (puertos PACS y HCE).</p>
 */
public class InformeClinicoServiceImpl {

    private static final String ORIGEN_MODULO = "MODULO-3-INFORMES";
    private static final String PERMISO_CONSULTAR_HISTORIAL = "CONSULTAR_HISTORIAL";

    private final IInformeRadiologicoRepository informeRepository;
    private final IPacsClient pacsClient;
    private final IAuditoriaService auditoriaService;
    private final INotificacionesCalidadService notificacionesCalidadService;
    private final IHceClient hceClient;
    private final IUsuariosSeguridadService usuariosSeguridadService;
    private final Clock clock;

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
     * Publica en HCE, notifica al paciente y dispara alerta prioritaria en CU-24 si hay hallazgo crítico (RN-06 / D-033).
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

        if (hceClient != null) {
            hceClient.publicarInformeEnHce(firmado);
        }

        if (notificacionesCalidadService != null) {
            notificacionesCalidadService.notificarInformeDisponible(firmado.getPacienteId(), firmado.getId());
            if (firmado.isHallazgoCritico()) {
                String detalle = !isBlank(firmado.getHallazgos())
                        ? firmado.getHallazgos()
                        : firmado.getConclusionDiagnostica();
                notificacionesCalidadService.emitirAlertaHallazgoCritico(
                        firmado.getMedicoPrescriptorId(),
                        firmado.getId(),
                        detalle);
            }
        }

        return firmado;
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
     */
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId) {
        return consultarHistorialPruebas(pacienteId, pacienteId);
    }

    /**
     * Consulta el historial longitudinal de informes validados (FIRMADO / ENMENDADO) para un usuario autorizado,
     * ordenado cronológicamente del más reciente al más antiguo y con auditoría síncrona (RN-05, RN-07).
     */
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId, String usuarioSolicitanteId) {
        if (isBlank(pacienteId)) {
            throw new IllegalArgumentException("El identificador del paciente es obligatorio");
        }
        if (isBlank(usuarioSolicitanteId)) {
            throw new IllegalArgumentException("El identificador del usuario solicitante es obligatorio");
        }
        if (usuariosSeguridadService != null
                && !usuariosSeguridadService.verificarPermiso(usuarioSolicitanteId, PERMISO_CONSULTAR_HISTORIAL)) {
            throw new SecurityException("Acceso denegado (RBAC / RN-05): el usuario ["
                    + usuarioSolicitanteId + "] no tiene permiso " + PERMISO_CONSULTAR_HISTORIAL);
        }

        List<InformeRadiologicoDTO> historial = informeRepository.buscarPorPacienteId(pacienteId).stream()
                .filter(InformeClinicoServiceImpl::esInformeValidado)
                .sorted(Comparator
                        .comparing(InformeClinicoServiceImpl::fechaOrdenHistorial,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(InformeRadiologicoDTO::getId, Comparator.nullsLast(String::compareTo)))
                .toList();

        auditar(usuarioSolicitanteId, pacienteId, "LECTURA", "HISTORIA_CLINICA:" + pacienteId);
        return historial;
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
