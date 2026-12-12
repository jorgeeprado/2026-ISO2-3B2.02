package es.uclm.esi.iso2.sescam.prescripcion.dominio;

import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.prescripcion.persistencia.IPrescripcionRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Servicio de dominio para prescripciones puntuales y seguimientos periódicos (CU-05, CU-06 y CU-07).
 *
 * <p>Las operaciones del contrato común {@code IPrescripcionService} se mantienen sin cambios para los
 * consumidores de sistema (Módulo 1, frontend). Las operaciones de {@link IPrescripcionAutorizadaService}
 * añaden RBAC (RNF-05) y auditoría síncrona (RN-07 / RNF-06) según D-054.</p>
 */
public class PrescripcionService implements IPrescripcionAutorizadaService {

    public static final String PERMISO_PRESCRIBIR_PRUEBA = "PRESCRIBIR_PRUEBA";
    public static final String PERMISO_PRESCRIBIR_SEGUIMIENTO = "PRESCRIBIR_SEGUIMIENTO";
    public static final String PERMISO_CONSULTAR_HISTORIAL_CLINICO = "CONSULTAR_HISTORIAL_CLINICO";
    public static final String PERMISO_CONSULTAR_HISTORIAL = "CONSULTAR_HISTORIAL";

    public static final String ACCION_PRESCRIBIR_PRUEBA = "PRESCRIBIR_PRUEBA";
    public static final String ACCION_PRESCRIBIR_SEGUIMIENTO = "PRESCRIBIR_SEGUIMIENTO";
    public static final String ACCION_CONSULTAR_SEGUIMIENTO = "CONSULTAR_SEGUIMIENTO";
    public static final String PREFIJO_ACCESO_DENEGADO = "ACCESO_DENEGADO_";

    static final String ORIGEN_MODULO = "modulo-prescripcion-seguimiento";
    private static final String RECURSO_SOLICITUD = "SOLICITUD_PRUEBA:";
    private static final String RECURSO_PACIENTE = "PACIENTE:";

    private final IPrescripcionRepository repositorio;
    private final IUsuariosSeguridadService usuariosService;
    private final IAuditoriaService auditoriaService;

    /**
     * Constructor sin auditoría: solo habilita las operaciones del contrato común.
     * Las operaciones autorizadas fallan de forma cerrada ({@link IllegalStateException}).
     */
    public PrescripcionService(IPrescripcionRepository repositorio, IUsuariosSeguridadService usuariosService) {
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio no puede ser nulo");
        this.usuariosService = Objects.requireNonNull(usuariosService, "El servicio de usuarios no puede ser nulo");
        this.auditoriaService = null;
    }

    public PrescripcionService(IPrescripcionRepository repositorio, IUsuariosSeguridadService usuariosService,
                               IAuditoriaService auditoriaService) {
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio no puede ser nulo");
        this.usuariosService = Objects.requireNonNull(usuariosService, "El servicio de usuarios no puede ser nulo");
        this.auditoriaService = Objects.requireNonNull(auditoriaService,
                "El servicio de auditoria no puede ser nulo");
    }

    // =========================================================================
    // Contrato común IPrescripcionService
    // =========================================================================

    @Override
    public SolicitudPruebaDTO prescribirPrueba(SolicitudPruebaDTO solicitud) {
        return persistir(prepararPrueba(solicitud));
    }

    @Override
    public SolicitudPruebaDTO prescribirSeguimientoPeriodico(SolicitudPruebaDTO solicitud, int mesesPeriodicidad) {
        return persistir(prepararSeguimiento(solicitud, mesesPeriodicidad));
    }

    @Override
    public SolicitudPruebaDTO consultarSolicitud(String solicitudId) {
        validarTextoObligatorio(solicitudId, "El identificador de la solicitud es obligatorio");
        return repositorio.buscarPorId(solicitudId)
                .map(Prescripcion::aDTO)
                .orElseThrow(() -> new PrescripcionNoEncontradaException(solicitudId));
    }

    @Override
    public List<SolicitudPruebaDTO> listarSolicitudesPorPaciente(String pacienteId) {
        validarTextoObligatorio(pacienteId, "El identificador del paciente es obligatorio");
        validarPaciente(pacienteId);
        return repositorio.listarPorPaciente(pacienteId).stream()
                .filter(this::estaActiva)
                .sorted(Comparator.comparing(Prescripcion::getPrioridad, Comparator.nullsLast(Enum::compareTo))
                        .thenComparing(Prescripcion::getFechaSolicitud, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Prescripcion::getId))
                .map(Prescripcion::aDTO)
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<SolicitudPruebaDTO> listarSolicitudesPorMedico(String medicoId) {
        validarTextoObligatorio(medicoId, "El identificador del medico es obligatorio");
        return repositorio.listarPorMedico(medicoId).stream()
                .sorted(Comparator.comparing(Prescripcion::getFechaSolicitud,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Prescripcion::getId))
                .map(Prescripcion::aDTO)
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public SolicitudPruebaDTO autogenerarSiguienteCicloSeguimiento(String solicitudOriginalId) {
        validarTextoObligatorio(solicitudOriginalId, "El identificador de la solicitud original es obligatorio");
        Prescripcion original = repositorio.buscarPorId(solicitudOriginalId)
                .orElseThrow(() -> new PrescripcionNoEncontradaException(solicitudOriginalId));
        if (!original.isSeguimientoPeriodico()) {
            throw new SeguimientoNoValidoException("La solicitud original no pertenece a un seguimiento periodico");
        }
        if (original.getEstado() != EstadoSolicitud.COMPLETADA) {
            throw new SeguimientoNoValidoException("Solo se puede generar el siguiente ciclo tras completar la solicitud");
        }
        if (original.getPeriodicidadMeses() == null || original.getPeriodicidadMeses() <= 0) {
            throw new SeguimientoNoValidoException("La solicitud original no tiene una periodicidad valida");
        }
        LocalDateTime fechaSiguiente = (original.getFechaSolicitud() == null
                ? LocalDateTime.now()
                : original.getFechaSolicitud()).plusMonths(original.getPeriodicidadMeses());
        if (existeCicloPosterior(original, fechaSiguiente)) {
            throw new SeguimientoNoValidoException("Ya existe el siguiente ciclo de esta solicitud");
        }
        SolicitudPruebaDTO siguiente = original.aDTO();
        siguiente.setId(null);
        siguiente.setFechaSolicitud(fechaSiguiente);
        return prescribirSeguimientoPeriodico(siguiente, original.getPeriodicidadMeses());
    }

    // =========================================================================
    // Operaciones autorizadas y auditadas (RNF-05 / RNF-06 / RN-07, D-054)
    // =========================================================================

    @Override
    public SolicitudPruebaDTO prescribirPrueba(String usuarioId, SolicitudPruebaDTO solicitud) {
        IAuditoriaService auditoria = exigirAuditoria();
        String pacienteId = solicitud == null ? null : solicitud.getPacienteId();
        autorizar(auditoria, usuarioId, PERMISO_PRESCRIBIR_PRUEBA, pacienteId);
        exigirPrescriptor(usuarioId, solicitud);
        SolicitudPruebaDTO nueva = prepararPrueba(solicitud);
        auditoria.registrarAccesoClinico(usuarioId, nueva.getPacienteId(), ACCION_PRESCRIBIR_PRUEBA,
                RECURSO_SOLICITUD + nueva.getId(), ORIGEN_MODULO);
        return persistir(nueva);
    }

    @Override
    public SolicitudPruebaDTO prescribirSeguimientoPeriodico(String usuarioId, SolicitudPruebaDTO solicitud,
                                                             int mesesPeriodicidad) {
        IAuditoriaService auditoria = exigirAuditoria();
        String pacienteId = solicitud == null ? null : solicitud.getPacienteId();
        autorizar(auditoria, usuarioId, PERMISO_PRESCRIBIR_SEGUIMIENTO, pacienteId);
        exigirPrescriptor(usuarioId, solicitud);
        SolicitudPruebaDTO nueva = prepararSeguimiento(solicitud, mesesPeriodicidad);
        auditoria.registrarAccesoClinico(usuarioId, nueva.getPacienteId(), ACCION_PRESCRIBIR_SEGUIMIENTO,
                RECURSO_SOLICITUD + nueva.getId(), ORIGEN_MODULO);
        return persistir(nueva);
    }

    @Override
    public List<SolicitudPruebaDTO> consultarSeguimientoPaciente(String usuarioId, String pacienteId) {
        IAuditoriaService auditoria = exigirAuditoria();
        validarTextoObligatorio(usuarioId, "El identificador del usuario es obligatorio");
        validarTextoObligatorio(pacienteId, "El identificador del paciente es obligatorio");
        boolean autorizado = usuariosService.verificarPermiso(usuarioId, PERMISO_CONSULTAR_HISTORIAL_CLINICO)
                || (usuarioId.equals(pacienteId)
                && usuariosService.verificarPermiso(usuarioId, PERMISO_CONSULTAR_HISTORIAL));
        if (!autorizado) {
            denegar(auditoria, usuarioId, pacienteId, ACCION_CONSULTAR_SEGUIMIENTO);
        }
        List<SolicitudPruebaDTO> resultado = listarSolicitudesPorPaciente(pacienteId);
        auditoria.registrarAccesoClinico(usuarioId, pacienteId, ACCION_CONSULTAR_SEGUIMIENTO,
                RECURSO_PACIENTE + pacienteId, ORIGEN_MODULO);
        return resultado;
    }

    private IAuditoriaService exigirAuditoria() {
        if (auditoriaService == null) {
            throw new IllegalStateException(
                    "Operacion no disponible: el servicio de auditoria no esta configurado (RN-07)");
        }
        return auditoriaService;
    }

    private void autorizar(IAuditoriaService auditoria, String usuarioId, String permiso, String pacienteId) {
        validarTextoObligatorio(usuarioId, "El identificador del usuario es obligatorio");
        if (!usuariosService.verificarPermiso(usuarioId, permiso)) {
            denegar(auditoria, usuarioId, pacienteId, permiso);
        }
    }

    private void denegar(IAuditoriaService auditoria, String usuarioId, String pacienteId, String accion) {
        auditoria.registrarAccesoClinico(usuarioId, pacienteId, PREFIJO_ACCESO_DENEGADO + accion,
                pacienteId == null ? "PRESCRIPCION" : RECURSO_PACIENTE + pacienteId, ORIGEN_MODULO);
        throw new SecurityException("El usuario " + usuarioId + " no tiene permiso para " + accion);
    }

    private void exigirPrescriptor(String usuarioId, SolicitudPruebaDTO solicitud) {
        if (solicitud != null && estaInformado(solicitud.getMedicoPrescriptorId())
                && !usuarioId.equals(solicitud.getMedicoPrescriptorId())) {
            throw new SecurityException("Un medico solo puede prescribir en su propio nombre (no repudio, RNF-06)");
        }
    }

    // =========================================================================
    // Lógica interna
    // =========================================================================

    private SolicitudPruebaDTO prepararPrueba(SolicitudPruebaDTO solicitud) {
        validarSolicitud(solicitud);
        validarPaciente(solicitud.getPacienteId());
        return construirNuevaPrescripcion(solicitud, false, null);
    }

    private SolicitudPruebaDTO prepararSeguimiento(SolicitudPruebaDTO solicitud, int mesesPeriodicidad) {
        validarSolicitud(solicitud);
        if (mesesPeriodicidad <= 0) {
            throw new IllegalArgumentException("La periodicidad debe ser un numero de meses positivo");
        }
        validarPaciente(solicitud.getPacienteId());
        return construirNuevaPrescripcion(solicitud, true, mesesPeriodicidad);
    }

    private SolicitudPruebaDTO persistir(SolicitudPruebaDTO nueva) {
        return repositorio.guardar(Prescripcion.desdeDTO(nueva)).aDTO();
    }

    private boolean existeCicloPosterior(Prescripcion original, LocalDateTime fechaSiguiente) {
        return repositorio.listarPorPaciente(original.getPacienteId()).stream()
                .filter(prescripcion -> !Objects.equals(original.getId(), prescripcion.getId()))
                .anyMatch(prescripcion -> prescripcion.isSeguimientoPeriodico()
                        && Objects.equals(original.getPeriodicidadMeses(), prescripcion.getPeriodicidadMeses())
                        && (original.getFechaSolicitud() == null
                        ? prescripcion.getFechaSolicitud() != null
                        : Objects.equals(fechaSiguiente, prescripcion.getFechaSolicitud()))
                        && Objects.equals(original.getMedicoPrescriptorId(),
                        prescripcion.getMedicoPrescriptorId())
                        && Objects.equals(original.getTipoPruebaId(), prescripcion.getTipoPruebaId())
                        && Objects.equals(original.getPrioridad(), prescripcion.getPrioridad())
                        && Objects.equals(original.getIndicacionClinica(), prescripcion.getIndicacionClinica())
                        && Objects.equals(original.getJustificacionDiagnostica(),
                        prescripcion.getJustificacionDiagnostica()));
    }

    private SolicitudPruebaDTO construirNuevaPrescripcion(SolicitudPruebaDTO solicitud,
                                                          boolean seguimientoPeriodico,
                                                          Integer periodicidadMeses) {
        String id = estaInformado(solicitud.getId()) ? solicitud.getId() : "PRES-" + UUID.randomUUID();
        LocalDateTime fecha = solicitud.getFechaSolicitud() == null
                ? LocalDateTime.now()
                : solicitud.getFechaSolicitud();
        return new SolicitudPruebaDTO(
                id,
                solicitud.getPacienteId(),
                solicitud.getMedicoPrescriptorId(),
                solicitud.getTipoPruebaId(),
                solicitud.getPrioridad(),
                solicitud.getIndicacionClinica(),
                solicitud.getJustificacionDiagnostica(),
                fecha,
                EstadoSolicitud.PENDIENTE_CITACION,
                seguimientoPeriodico,
                periodicidadMeses);
    }

    private void validarSolicitud(SolicitudPruebaDTO solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud de prueba no puede ser nula");
        }
        validarTextoObligatorio(solicitud.getPacienteId(), "El identificador del paciente es obligatorio");
        validarTextoObligatorio(solicitud.getMedicoPrescriptorId(), "El identificador del medico es obligatorio");
        validarTextoObligatorio(solicitud.getTipoPruebaId(), "El identificador del tipo de prueba es obligatorio");
        validarTextoObligatorio(solicitud.getIndicacionClinica(), "La indicacion clinica es obligatoria");
        validarTextoObligatorio(solicitud.getJustificacionDiagnostica(),
                "La justificacion diagnostica es obligatoria");
        if (solicitud.getPrioridad() == null) {
            throw new IllegalArgumentException("La prioridad de la solicitud es obligatoria");
        }
    }

    private void validarPaciente(String pacienteId) {
        PacienteDTO paciente = usuariosService.obtenerPaciente(pacienteId);
        if (paciente == null) {
            throw new PacienteNoEncontradoException(pacienteId);
        }
        if (!paciente.isActivo()) {
            throw new IllegalStateException("No se puede prescribir a un paciente inactivo: " + pacienteId);
        }
    }

    private boolean estaActiva(Prescripcion prescripcion) {
        EstadoSolicitud estado = prescripcion.getEstado();
        return estado == EstadoSolicitud.PENDIENTE_CITACION
                || estado == EstadoSolicitud.CITADA
                || estado == EstadoSolicitud.EN_CURSO;
    }

    private void validarTextoObligatorio(String valor, String mensaje) {
        if (!estaInformado(valor)) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private boolean estaInformado(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }
}
