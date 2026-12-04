package es.uclm.esi.iso2.sescam.frontend.client;

import es.uclm.esi.iso2.sescam.common.dto.AgendaMedicaDTO;
import es.uclm.esi.iso2.sescam.common.dto.AuditoriaAccesoDTO;
import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EntradaListaEsperaDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadisticaOperativaDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.dto.TurnoAgendaDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import es.uclm.esi.iso2.sescam.common.interfaces.CitacionAdministrativaService;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaCitasService;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaSolicitudesAgendasService;
import es.uclm.esi.iso2.sescam.common.interfaces.DisponibilidadAgendaService;
import es.uclm.esi.iso2.sescam.common.interfaces.GestionAgendaService;
import es.uclm.esi.iso2.sescam.common.interfaces.GestionListaEsperaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IAnaliticaEstadisticasService;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;
import es.uclm.esi.iso2.sescam.common.interfaces.ICitasAgendasService;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IPrescripcionService;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.common.interfaces.ReasignacionHuecosService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Cliente / Gateway de acceso a todos los servicios del Backend del SESCAM (RNF-11 / Iteración N.1).
 * Implementa el patrón Gateway / Facade para la capa Cliente (Frontend), comunicándose
 * exclusivamente a través de los contratos de {@code modulo-common-interfaces} (RNF-09).
 */
public class SescamBackendGateway {

    private final IUsuariosSeguridadService usuariosSeguridadService;
    private final IPrescripcionService prescripcionService;
    private final ICitasAgendasService citasAgendasService;
    private final IRealizacionInformesService realizacionInformesService;
    private final INotificacionesCalidadService notificacionesCalidadService;
    private final ICatalogoConfiguracionService catalogoConfiguracionService;
    private final IAnaliticaEstadisticasService analiticaEstadisticasService;

    private final IAuditoriaService auditoriaService;
    private final GestionAgendaService gestionAgendaService;
    private final DisponibilidadAgendaService disponibilidadAgendaService;
    private final GestionListaEsperaService gestionListaEsperaService;
    private final CitacionAdministrativaService citacionAdministrativaService;
    private final ConsultaCitasService consultaCitasService;
    private final ConsultaSolicitudesAgendasService consultaSolicitudesAgendasService;
    private final ReasignacionHuecosService reasignacionHuecosService;

    /**
     * Constructor original con los 7 servicios núcleo (retrocompatible con tests previos).
     */
    public SescamBackendGateway(IUsuariosSeguridadService usuariosSeguridadService,
                                IPrescripcionService prescripcionService,
                                ICitasAgendasService citasAgendasService,
                                IRealizacionInformesService realizacionInformesService,
                                INotificacionesCalidadService notificacionesCalidadService,
                                ICatalogoConfiguracionService catalogoConfiguracionService,
                                IAnaliticaEstadisticasService analiticaEstadisticasService) {
        this(usuariosSeguridadService, prescripcionService, citasAgendasService,
                realizacionInformesService, notificacionesCalidadService, catalogoConfiguracionService,
                analiticaEstadisticasService, null, null, null, null, null, null, null, null);
    }

    /**
     * Constructor completo cableado con las interfaces segregadas (Módulo 1 ISP) y auditoría (Módulo 5).
     */
    public SescamBackendGateway(IUsuariosSeguridadService usuariosSeguridadService,
                                IPrescripcionService prescripcionService,
                                ICitasAgendasService citasAgendasService,
                                IRealizacionInformesService realizacionInformesService,
                                INotificacionesCalidadService notificacionesCalidadService,
                                ICatalogoConfiguracionService catalogoConfiguracionService,
                                IAnaliticaEstadisticasService analiticaEstadisticasService,
                                IAuditoriaService auditoriaService,
                                GestionAgendaService gestionAgendaService,
                                DisponibilidadAgendaService disponibilidadAgendaService,
                                GestionListaEsperaService gestionListaEsperaService,
                                CitacionAdministrativaService citacionAdministrativaService,
                                ConsultaCitasService consultaCitasService,
                                ConsultaSolicitudesAgendasService consultaSolicitudesAgendasService,
                                ReasignacionHuecosService reasignacionHuecosService) {
        this.usuariosSeguridadService = Objects.requireNonNull(usuariosSeguridadService, "El servicio de usuarios no puede ser nulo");
        this.prescripcionService = Objects.requireNonNull(prescripcionService, "El servicio de prescripcion no puede ser nulo");
        this.citasAgendasService = Objects.requireNonNull(citasAgendasService, "El servicio de citas no puede ser nulo");
        this.realizacionInformesService = Objects.requireNonNull(realizacionInformesService, "El servicio de realizacion e informes no puede ser nulo");
        this.notificacionesCalidadService = Objects.requireNonNull(notificacionesCalidadService, "El servicio de notificaciones no puede ser nulo");
        this.catalogoConfiguracionService = Objects.requireNonNull(catalogoConfiguracionService, "El servicio de catalogo no puede ser nulo");
        this.analiticaEstadisticasService = Objects.requireNonNull(analiticaEstadisticasService, "El servicio de analitica no puede ser nulo");
        this.auditoriaService = auditoriaService;
        this.gestionAgendaService = gestionAgendaService;
        this.disponibilidadAgendaService = disponibilidadAgendaService;
        this.gestionListaEsperaService = gestionListaEsperaService;
        this.citacionAdministrativaService = citacionAdministrativaService;
        this.consultaCitasService = consultaCitasService;
        this.consultaSolicitudesAgendasService = consultaSolicitudesAgendasService;
        this.reasignacionHuecosService = reasignacionHuecosService;
    }

    public static Builder builder() {
        return new Builder();
    }

    // --- Usuarios, Seguridad y Auditoría (Módulo 5 / CU-12 / CU-18 / CU-19 / CU-20) ---
    public UsuarioDTO autenticar(String username, String tokenSso) {
        return usuariosSeguridadService.autenticarUsuario(username, tokenSso);
    }

    public boolean verificarAcceso(String usuarioId, String accionRequerida) {
        return usuariosSeguridadService.verificarPermiso(usuarioId, accionRequerida);
    }

    public PacienteDTO registrarPaciente(PacienteDTO paciente) {
        return usuariosSeguridadService.darAltaPaciente(paciente);
    }

    public PacienteDTO consultarPaciente(String pacienteId) {
        return usuariosSeguridadService.obtenerPaciente(pacienteId);
    }

    public List<AuditoriaAccesoDTO> consultarAuditorias(LocalDateTime desde, LocalDateTime hasta, String pacienteId) {
        return exigir(auditoriaService, "IAuditoriaService").consultarAuditorias(desde, hasta, pacienteId);
    }

    // --- Prescripción y Seguimiento (Módulo 2 / CU-05 / CU-06 / CU-07) ---
    public SolicitudPruebaDTO prescribirPrueba(SolicitudPruebaDTO solicitud) {
        return prescripcionService.prescribirPrueba(solicitud);
    }

    public SolicitudPruebaDTO prescribirSeguimientoPeriodico(SolicitudPruebaDTO solicitud, int mesesPeriodicidad) {
        return prescripcionService.prescribirSeguimientoPeriodico(solicitud, mesesPeriodicidad);
    }

    public SolicitudPruebaDTO consultarSolicitud(String solicitudId) {
        return prescripcionService.consultarSolicitud(solicitudId);
    }

    public List<SolicitudPruebaDTO> listarPrescripcionesPaciente(String pacienteId) {
        return prescripcionService.listarSolicitudesPorPaciente(pacienteId);
    }

    public List<SolicitudPruebaDTO> listarPrescripcionesMedico(String medicoId) {
        return prescripcionService.listarSolicitudesPorMedico(medicoId);
    }

    public SolicitudPruebaDTO autogenerarSiguienteCicloSeguimiento(String solicitudOriginalId) {
        return prescripcionService.autogenerarSiguienteCicloSeguimiento(solicitudOriginalId);
    }

    // --- Citas y Agendas (Módulo 1 / CU-01 / CU-08 / CU-13 / CU-14 / CU-15 / CU-23) ---
    public List<CitaDTO> listarCitasPaciente(String pacienteId) {
        List<CitaDTO> citas = citasAgendasService.listarCitasPorPaciente(pacienteId);
        if (!citas.isEmpty() || consultaCitasService == null) {
            return citas;
        }
        return prescripcionService.listarSolicitudesPorPaciente(pacienteId).stream()
                .flatMap(sol -> consultaCitasService.listarCitasPorSolicitud(sol.getId()).stream())
                .toList();
    }

    public boolean confirmarCita(String citaId) {
        return citasAgendasService.confirmarCita(citaId);
    }

    public CitaDTO solicitarCambioCita(String citaId, String motivo) {
        return citasAgendasService.solicitarCambioCita(citaId, motivo);
    }

    public boolean solicitarCancelacionCita(String citaId, String motivo) {
        return citasAgendasService.solicitarCancelacionCita(citaId, motivo);
    }

    public AgendaMedicaDTO crearFranjaAgenda(AgendaMedicaDTO franja, TipoRecurso tipoRecurso) {
        return exigir(gestionAgendaService, "GestionAgendaService").crearFranja(franja, tipoRecurso);
    }

    public List<TurnoAgendaDTO> consultarAgenda(TipoRecurso tipoRecurso, String idRecurso, LocalDate fecha) {
        return exigir(gestionAgendaService, "GestionAgendaService").consultarAgenda(tipoRecurso, idRecurso, fecha);
    }

    public List<TurnoAgendaDTO> consultarHuecosLibres(TipoRecurso tipoRecurso, String idRecurso, LocalDate fecha) {
        return exigir(disponibilidadAgendaService, "DisponibilidadAgendaService").consultarHuecosLibres(tipoRecurso, idRecurso, fecha);
    }

    public EntradaListaEsperaDTO inscribirListaEspera(SolicitudPruebaDTO solicitud) {
        return exigir(gestionListaEsperaService, "GestionListaEsperaService").inscribir(solicitud);
    }

    public List<EntradaListaEsperaDTO> consultarListaEspera(String tipoPruebaId) {
        return exigir(gestionListaEsperaService, "GestionListaEsperaService").consultarLista(tipoPruebaId);
    }

    public CitaDTO asignarCitaAdministrativa(String idSolicitud, String idTurno, String motivo) {
        return exigir(citacionAdministrativaService, "CitacionAdministrativaService").asignarCita(idSolicitud, idTurno, motivo);
    }

    public CitaDTO reprogramarCitaAdministrativa(String idCita, String idTurnoNuevo, String motivo) {
        return exigir(citacionAdministrativaService, "CitacionAdministrativaService").reprogramarCita(idCita, idTurnoNuevo, motivo);
    }

    public CitaDTO cancelarCitaAdministrativa(String idCita, String motivo) {
        return exigir(citacionAdministrativaService, "CitacionAdministrativaService").cancelarCita(idCita, motivo);
    }

    public List<CitaDTO> listarCitasPorSolicitud(String idSolicitud) {
        return exigir(consultaCitasService, "ConsultaCitasService").listarCitasPorSolicitud(idSolicitud);
    }

    public List<SolicitudPruebaDTO> consultarSolicitudesMedico(String medicoId) {
        return exigir(consultaSolicitudesAgendasService, "ConsultaSolicitudesAgendasService")
                .consultarSolicitudesPorMedico(medicoId);
    }

    public Optional<CitaDTO> reasignarHuecoLiberado(String idTurno, String idSolicitudCancelada) {
        return exigir(reasignacionHuecosService, "ReasignacionHuecosService")
                .reasignarHuecoLiberado(idTurno, idSolicitudCancelada);
    }

    // --- Realización e Informes DICOM (Módulo 3 / CU-03 / CU-09 / CU-10 / CU-22) ---
    public ConsentimientoDTO firmarConsentimiento(ConsentimientoDTO consentimiento) {
        return realizacionInformesService.firmarConsentimientoInformado(consentimiento);
    }

    public boolean validarConsentimientoPrevio(String pacienteId, String tipoPruebaId) {
        return realizacionInformesService.validarConsentimientoPrevio(pacienteId, tipoPruebaId);
    }

    public RegistroRealizacionDTO registrarRealizacionPrueba(RegistroRealizacionDTO registro) {
        return realizacionInformesService.registrarRealizacionPrueba(registro);
    }

    public InformeRadiologicoDTO crearInforme(InformeRadiologicoDTO informe) {
        return realizacionInformesService.crearInforme(informe);
    }

    public InformeRadiologicoDTO consultarInforme(String informeId) {
        return realizacionInformesService.consultarInforme(informeId);
    }

    public InformeRadiologicoDTO firmarInformeDigitalmente(String informeId, String medicoRadiologoId, String firmaDigitalHash) {
        return realizacionInformesService.firmarInformeDigitalmente(informeId, medicoRadiologoId, firmaDigitalHash);
    }

    public List<InformeRadiologicoDTO> consultarHistorialInformes(String pacienteId) {
        return realizacionInformesService.consultarHistorialPruebas(pacienteId);
    }

    // --- Notificaciones y Calidad (Módulo 4 / CU-02 / CU-04 / CU-24) ---
    public List<NotificacionDTO> consultarNotificaciones(String usuarioId) {
        return notificacionesCalidadService.consultarNotificaciones(usuarioId);
    }

    public NotificacionDTO emitirAlertaHallazgoCritico(String medicoPrescriptorId, String informeId,
                                                       String detalleAlerta) {
        return notificacionesCalidadService.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta);
    }

    public IncidenciaDTO reportarIncidenciaOEncuesta(IncidenciaDTO incidencia) {
        return notificacionesCalidadService.registrarIncidenciaOEncuesta(incidencia);
    }

    // --- Catálogo (Módulo 6 / CU-17) ---
    public List<PruebaCatalogoDTO> obtenerCatalogoActivo() {
        return catalogoConfiguracionService.listarCatalogoActivo();
    }

    public PruebaCatalogoDTO guardarTipoPrueba(PruebaCatalogoDTO prueba) {
        return catalogoConfiguracionService.guardarTipoPrueba(prueba);
    }

    // --- Analítica y Estadísticas (Módulo 7 / CU-11 / CU-16 / CU-21) ---
    public Map<String, Object> consultarEstadisticasMedico(String medicoId) {
        return analiticaEstadisticasService.consultarEstadisticasPrescripcionMedico(medicoId);
    }

    public EstadisticaOperativaDTO obtenerInformeDemoras(LocalDate inicio, LocalDate fin) {
        return analiticaEstadisticasService.generarInformeOperativoAgendas(inicio, fin);
    }

    public Map<String, Object> obtenerCuadroMando(String usuarioId) {
        return analiticaEstadisticasService.generarCuadroMandoGlobal(usuarioId);
    }

    // Getters de los contratos
    public IUsuariosSeguridadService getUsuariosSeguridadService() { return usuariosSeguridadService; }
    public IPrescripcionService getPrescripcionService() { return prescripcionService; }
    public ICitasAgendasService getCitasAgendasService() { return citasAgendasService; }
    public IRealizacionInformesService getRealizacionInformesService() { return realizacionInformesService; }
    public INotificacionesCalidadService getNotificacionesCalidadService() { return notificacionesCalidadService; }
    public ICatalogoConfiguracionService getCatalogoConfiguracionService() { return catalogoConfiguracionService; }
    public IAnaliticaEstadisticasService getAnaliticaEstadisticasService() { return analiticaEstadisticasService; }
    public IAuditoriaService getAuditoriaService() { return auditoriaService; }
    public GestionAgendaService getGestionAgendaService() { return gestionAgendaService; }
    public DisponibilidadAgendaService getDisponibilidadAgendaService() { return disponibilidadAgendaService; }
    public GestionListaEsperaService getGestionListaEsperaService() { return gestionListaEsperaService; }
    public CitacionAdministrativaService getCitacionAdministrativaService() { return citacionAdministrativaService; }
    public ConsultaCitasService getConsultaCitasService() { return consultaCitasService; }
    public ConsultaSolicitudesAgendasService getConsultaSolicitudesAgendasService() { return consultaSolicitudesAgendasService; }
    public ReasignacionHuecosService getReasignacionHuecosService() { return reasignacionHuecosService; }

    private static <T> T exigir(T servicio, String nombre) {
        if (servicio == null) {
            throw new UnsupportedOperationException("El contrato [" + nombre + "] no ha sido cableado en SescamBackendGateway");
        }
        return servicio;
    }

    public static final class Builder {
        private IUsuariosSeguridadService usuariosSeguridadService;
        private IPrescripcionService prescripcionService;
        private ICitasAgendasService citasAgendasService;
        private IRealizacionInformesService realizacionInformesService;
        private INotificacionesCalidadService notificacionesCalidadService;
        private ICatalogoConfiguracionService catalogoConfiguracionService;
        private IAnaliticaEstadisticasService analiticaEstadisticasService;
        private IAuditoriaService auditoriaService;
        private GestionAgendaService gestionAgendaService;
        private DisponibilidadAgendaService disponibilidadAgendaService;
        private GestionListaEsperaService gestionListaEsperaService;
        private CitacionAdministrativaService citacionAdministrativaService;
        private ConsultaCitasService consultaCitasService;
        private ConsultaSolicitudesAgendasService consultaSolicitudesAgendasService;
        private ReasignacionHuecosService reasignacionHuecosService;

        public Builder usuariosSeguridad(IUsuariosSeguridadService s) { this.usuariosSeguridadService = s; return this; }
        public Builder prescripcion(IPrescripcionService s) { this.prescripcionService = s; return this; }
        public Builder citasAgendas(ICitasAgendasService s) { this.citasAgendasService = s; return this; }
        public Builder realizacionInformes(IRealizacionInformesService s) { this.realizacionInformesService = s; return this; }
        public Builder notificacionesCalidad(INotificacionesCalidadService s) { this.notificacionesCalidadService = s; return this; }
        public Builder catalogoConfiguracion(ICatalogoConfiguracionService s) { this.catalogoConfiguracionService = s; return this; }
        public Builder analiticaEstadisticas(IAnaliticaEstadisticasService s) { this.analiticaEstadisticasService = s; return this; }
        public Builder auditoria(IAuditoriaService s) { this.auditoriaService = s; return this; }
        public Builder gestionAgenda(GestionAgendaService s) { this.gestionAgendaService = s; return this; }
        public Builder disponibilidadAgenda(DisponibilidadAgendaService s) { this.disponibilidadAgendaService = s; return this; }
        public Builder gestionListaEspera(GestionListaEsperaService s) { this.gestionListaEsperaService = s; return this; }
        public Builder citacionAdministrativa(CitacionAdministrativaService s) { this.citacionAdministrativaService = s; return this; }
        public Builder consultaCitas(ConsultaCitasService s) { this.consultaCitasService = s; return this; }
        public Builder consultaSolicitudesAgendas(ConsultaSolicitudesAgendasService s) { this.consultaSolicitudesAgendasService = s; return this; }
        public Builder reasignacionHuecos(ReasignacionHuecosService s) { this.reasignacionHuecosService = s; return this; }

        public SescamBackendGateway build() {
            return new SescamBackendGateway(
                    usuariosSeguridadService, prescripcionService, citasAgendasService,
                    realizacionInformesService, notificacionesCalidadService, catalogoConfiguracionService,
                    analiticaEstadisticasService, auditoriaService, gestionAgendaService,
                    disponibilidadAgendaService, gestionListaEsperaService, citacionAdministrativaService,
                    consultaCitasService, consultaSolicitudesAgendasService, reasignacionHuecosService
            );
        }
    }
}
