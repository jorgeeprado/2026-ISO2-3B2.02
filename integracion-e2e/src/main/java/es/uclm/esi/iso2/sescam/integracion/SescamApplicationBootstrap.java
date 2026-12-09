package es.uclm.esi.iso2.sescam.integracion;

import es.uclm.esi.iso2.sescam.analitica.dominio.AnaliticaEstadisticasServiceImpl;
import es.uclm.esi.iso2.sescam.analitica.persistencia.EstadisticasRepositorioEnMemoria;
import es.uclm.esi.iso2.sescam.catalogo.dominio.CatalogoConfiguracionServiceImpl;
import es.uclm.esi.iso2.sescam.catalogo.persistencia.TipoPruebaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.citas.dominio.AgendaServiceImpl;
import es.uclm.esi.iso2.sescam.citas.dominio.AutogestionCitasServiceImpl;
import es.uclm.esi.iso2.sescam.citas.dominio.CitacionServiceImpl;
import es.uclm.esi.iso2.sescam.citas.dominio.ConsultaSolicitudesAgendasServiceImpl;
import es.uclm.esi.iso2.sescam.citas.dominio.ListaEsperaServiceImpl;
import es.uclm.esi.iso2.sescam.citas.dominio.ReasignacionHuecosServiceImpl;
import es.uclm.esi.iso2.sescam.common.dto.AgendaMedicaDTO;
import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoCita;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.common.ports.ISisAdmisionClient;
import es.uclm.esi.iso2.sescam.common.ports.ISsoClient;
import es.uclm.esi.iso2.sescam.frontend.client.SescamBackendGateway;
import es.uclm.esi.iso2.sescam.informes.dominio.ConsentimientoService;
import es.uclm.esi.iso2.sescam.informes.dominio.InformeClinicoServiceImpl;
import es.uclm.esi.iso2.sescam.informes.dominio.RealizacionInformesService;
import es.uclm.esi.iso2.sescam.informes.dominio.RealizacionPruebasServiceImpl;
import es.uclm.esi.iso2.sescam.informes.persistencia.ConsentimientoRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.persistencia.InformeRadiologicoRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.persistencia.RegistroRealizacionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.GestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.ICanalNotificacion;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IncidenciaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.NotificacionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.PrescripcionService;
import es.uclm.esi.iso2.sescam.prescripcion.persistencia.PrescripcionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.dominio.AuditoriaService;
import es.uclm.esi.iso2.sescam.usuarios.dominio.UsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.AuditoriaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.PacienteRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.UsuarioRepositoryInMemory;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Raíz de composición Cliente-Servidor del sistema SESCAM (Iteración N.1 / RNF-09 / RNF-11).
 * Ensambla los 7 módulos desacoplados del backend mediante inyección de dependencias por constructor
 * y entrega un {@link SescamBackendGateway} completo al frontend sin romper el aislamiento entre módulos.
 */
public final class SescamApplicationBootstrap {

    private final UsuarioRepositoryInMemory usuarioRepository = new UsuarioRepositoryInMemory();
    private final PacienteRepositoryInMemory pacienteRepository = new PacienteRepositoryInMemory();
    private final AuditoriaRepositoryInMemory auditoriaRepository = new AuditoriaRepositoryInMemory();
    private final PrescripcionRepositoryInMemory prescripcionRepository = new PrescripcionRepositoryInMemory();
    private final ConsentimientoRepositoryInMemory consentimientoRepository = new ConsentimientoRepositoryInMemory();
    private final RegistroRealizacionRepositoryInMemory registroRealizacionRepository = new RegistroRealizacionRepositoryInMemory();
    private final InformeRadiologicoRepositoryInMemory informeRepository = new InformeRadiologicoRepositoryInMemory();
    private final NotificacionRepositoryInMemory notificacionRepository = new NotificacionRepositoryInMemory();
    private final IncidenciaRepositoryInMemory incidenciaRepository = new IncidenciaRepositoryInMemory();
    private final EstadisticasRepositorioEnMemoria estadisticasRepository = new EstadisticasRepositorioEnMemoria();

    private final List<NotificacionDTO> mensajesEntregadosCanal = new CopyOnWriteArrayList<>();
    private final Map<String, InformeRadiologicoDTO> informesPublicadosHce = new ConcurrentHashMap<>();

    private final AuditoriaService auditoriaService;
    private final UsuariosSeguridadService usuariosSeguridadService;
    private final PrescripcionService prescripcionService;
    private final AgendaServiceImpl agendaService;
    private final ListaEsperaServiceImpl listaEsperaService;
    private final CitacionServiceImpl citacionService;
    private final AutogestionCitasServiceImpl autogestionCitasService;
    private final ConsultaSolicitudesAgendasServiceImpl consultaSolicitudesAgendasService;
    private final ReasignacionHuecosServiceImpl reasignacionHuecosService;
    private final GestionIncidenciasService gestionIncidenciasService;
    private final NotificacionesCalidadService notificacionesCalidadService;
    private final ConsentimientoService consentimientoService;
    private final RealizacionPruebasServiceImpl realizacionPruebasService;
    private final InformeClinicoServiceImpl informeClinicoService;
    private final RealizacionInformesService realizacionInformesService;
    private final ICatalogoConfiguracionService catalogoConfiguracionService;
    private final AnaliticaEstadisticasServiceImpl analiticaEstadisticasService;
    private final SescamBackendGateway gateway;

    public SescamApplicationBootstrap() {
        this(Clock.systemDefaultZone());
    }

    public SescamApplicationBootstrap(Clock clock) {
        // Puertos externos simulados para entorno de integración y demostración
        ISsoClient ssoClient = token -> {
            if (token == null || token.isBlank() || token.startsWith("INVALID")) {
                return null;
            }
            String username = token.replace("SSO-", "").trim();
            return usuarioRepository.buscarPorUsername(username).orElse(null);
        };

        ISisAdmisionClient sisAdmisionClient = cip -> {
            if (cip == null || !cip.startsWith("CIP-CENSO-")) {
                return null;
            }
            return new PacienteDTO(
                    null, cip, "99887766Z", "Carlos", "Censo Hospitalario",
                    LocalDate.of(1982, 4, 15), "+34600112233", "carlos.censo@sescam.es", true);
        };

        IPacsClient pacsClient = new IPacsClient() {
            @Override
            public boolean validarEstudioDicom(String studyInstanceUID) {
                return studyInstanceUID != null
                        && !studyInstanceUID.isBlank()
                        && !studyInstanceUID.startsWith("INVALIDO");
            }

            @Override
            public byte[] recuperarSerieDicom(String studyInstanceUID) {
                return ("DICOM-SERIE:" + studyInstanceUID).getBytes(StandardCharsets.UTF_8);
            }
        };

        IHceClient hceClient = new IHceClient() {
            @Override
            public boolean publicarInformeEnHce(InformeRadiologicoDTO informe) {
                if (informe == null || informe.getId() == null) {
                    return false;
                }
                informesPublicadosHce.put(informe.getId(), informe);
                return true;
            }

            @Override
            public String consultarAntecedentesAlergiasHce(String cipPaciente) {
                return "Sin alergias medicamentosas conocidas (" + cipPaciente + ")";
            }
        };

        ICanalNotificacion canalSimulado = mensajesEntregadosCanal::add;

        // Módulo 5: Auditoría y Usuarios/Pacientes (RBAC + SSO + Censo + RN-07)
        this.auditoriaService = new AuditoriaService(auditoriaRepository);
        this.usuariosSeguridadService = new UsuariosSeguridadService(
                usuarioRepository, pacienteRepository, ssoClient, sisAdmisionClient, auditoriaService);

        // Módulo 6: Catálogo y Configuración (CU-17)
        this.catalogoConfiguracionService = new CatalogoConfiguracionServiceImpl(new TipoPruebaRepositoryInMemory());

        // Módulo 2: Prescripción y Seguimiento
        this.prescripcionService = new PrescripcionService(prescripcionRepository, usuariosSeguridadService, auditoriaService);

        // Módulo 1: Agendas, Lista de Espera, Citación, Autogestión, Consulta y Reasignación
        this.agendaService = new AgendaServiceImpl();
        this.listaEsperaService = new ListaEsperaServiceImpl(agendaService, agendaService);
        this.citacionService = new CitacionServiceImpl(agendaService, agendaService, listaEsperaService);
        this.autogestionCitasService = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, citacionService, prescripcionService);
        this.consultaSolicitudesAgendasService = new ConsultaSolicitudesAgendasServiceImpl(prescripcionService, agendaService);
        this.reasignacionHuecosService = new ReasignacionHuecosServiceImpl(agendaService, listaEsperaService, citacionService, clock);

        // Módulo 4: Notificaciones y Calidad (incluye CU-04 GestionIncidenciasService cableado con ConsultaCitasService)
        this.gestionIncidenciasService = new GestionIncidenciasService(
                incidenciaRepository, usuariosSeguridadService, citacionService, auditoriaService, clock);
        this.notificacionesCalidadService = new NotificacionesCalidadService(
                notificacionRepository, List.of(canalSimulado), clock, gestionIncidenciasService);

        // Módulo 3: Consentimientos, Realización técnica DICOM e Informes + CU-03 + alerta CU-24 + auditoría CU-19
        this.consentimientoService = new ConsentimientoService(consentimientoRepository);
        this.realizacionPruebasService = new RealizacionPruebasServiceImpl(
                registroRealizacionRepository, consentimientoService, pacsClient);
        this.informeClinicoService = new InformeClinicoServiceImpl(
                informeRepository, pacsClient, auditoriaService, notificacionesCalidadService,
                hceClient, usuariosSeguridadService, clock);
        this.realizacionInformesService = new RealizacionInformesService(
                consentimientoService, realizacionPruebasService, informeClinicoService);

        // Módulo 7: Analítica y Estadísticas Operativas (CU-11 / CU-16 / CU-21)
        this.analiticaEstadisticasService = new AnaliticaEstadisticasServiceImpl(
                estadisticasRepository, catalogoConfiguracionService, usuariosSeguridadService, clock);

        // Fachada cliente completamente cableada
        this.gateway = SescamBackendGateway.builder()
                .usuariosSeguridad(usuariosSeguridadService)
                .prescripcion(prescripcionService)
                .citasAgendas(autogestionCitasService)
                .realizacionInformes(realizacionInformesService)
                .notificacionesCalidad(notificacionesCalidadService)
                .catalogoConfiguracion(catalogoConfiguracionService)
                .analiticaEstadisticas(analiticaEstadisticasService)
                .auditoria(auditoriaService)
                .gestionAgenda(agendaService)
                .disponibilidadAgenda(agendaService)
                .gestionListaEspera(listaEsperaService)
                .citacionAdministrativa(citacionService)
                .consultaCitas(citacionService)
                .consultaSolicitudesAgendas(consultaSolicitudesAgendasService)
                .reasignacionHuecos(reasignacionHuecosService)
                .build();
    }

    /**
     * Precarga datos representativos del Servicio de Radiodiagnóstico del SESCAM para la demostración Web y pruebas humo.
     */
    public SescamApplicationBootstrap seedDemoData() {
        registrarUsuarioDemo("PAC-1", "paciente1", "Lucia", "Gomez Ruiz", "lucia.gomez@sescam.es", RolUsuario.PACIENTE);
        registrarUsuarioDemo("PAC-2", "paciente2", "Mateo", "Ruiz Perez", "mateo.ruiz@sescam.es", RolUsuario.PACIENTE);
        registrarUsuarioDemo("MED-1", "dr.garcia", "Elena", "GarciaLopez", "elena.garcia@sescam.es", RolUsuario.MEDICO);
        registrarUsuarioDemo("RAD-1", "dr.rad", "Javier", "Morales", "javier.morales@sescam.es", RolUsuario.MEDICO);
        registrarUsuarioDemo("ADM-1", "admision1", "Pedro", "Fuente", "pedro.fuente@sescam.es", RolUsuario.ADMINISTRATIVO_ADMISION);
        registrarUsuarioDemo("ADMIN-1", "admin.sescam", "Jorge", "Prado", "admin@sescam.es", RolUsuario.ADMIN_SISTEMA);

        gateway.registrarPaciente(new PacienteDTO(
                "PAC-1", "CIP-CLM-0001", "11223344A", "Lucia", "Gomez Ruiz",
                LocalDate.of(1988, 6, 12), "+34611000111", "lucia.gomez@sescam.es", true));
        gateway.registrarPaciente(new PacienteDTO(
                "PAC-2", "CIP-CLM-0002", "22334455B", "Mateo", "Ruiz Perez",
                LocalDate.of(1975, 11, 3), "+34622000222", "mateo.ruiz@sescam.es", true));

        PruebaCatalogoDTO tac = gateway.guardarTipoPrueba(new PruebaCatalogoDTO(
                "TAC-CRANEO", "TAC-01", "TAC Craneal con Contraste", ModalidadPrueba.TAC,
                30, true, true, "Ayuno 4h y analitica renal", true, true));
        PruebaCatalogoDTO rx = gateway.guardarTipoPrueba(new PruebaCatalogoDTO(
                "RX-TORAX", "RX-01", "Radiografia de Torax PA/Lat", ModalidadPrueba.RX,
                15, false, false, "Sin preparacion previa", true, true));

        LocalDate manana = LocalDate.now().plusDays(1);
        AgendaMedicaDTO agendaTac = new AgendaMedicaDTO(
                "AG-TAC-MANANA", "SALA-TAC-1", tac.getId(), manana,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30);
        gateway.crearFranjaAgenda(agendaTac, TipoRecurso.SALA);

        // Alimentamos analítica operativa inicial (Módulo 7 / CU-11 / CU-21)
        estadisticasRepository.guardarAgenda(agendaTac);
        estadisticasRepository.registrarModalidadTipoPrueba(tac.getId(), tac.getModalidad());
        estadisticasRepository.registrarModalidadTipoPrueba(rx.getId(), rx.getModalidad());

        SolicitudPruebaDTO demoSol = new SolicitudPruebaDTO(
                "SOL-DEMO-1", "PAC-1", "MED-1", tac.getId(), Prioridad.PREFERENTE,
                "Cefalea persistente", "Valoracion neurologica", LocalDateTime.now().minusDays(2),
                EstadoSolicitud.CITADA, false, null);
        estadisticasRepository.guardarSolicitud(demoSol);
        estadisticasRepository.guardarCita(new CitaDTO(
                "CITA-DEMO-1", demoSol.getId(), "PAC-1", tac.getId(),
                LocalDateTime.now().minusDays(1), 30, "SALA-TAC-1", "RAD-1",
                EstadoCita.REALIZADA, null));
        return this;
    }

    public UsuarioDTO registrarUsuarioDemo(String id, String username, String nombre, String apellidos,
                                           String email, RolUsuario rol) {
        return usuarioRepository.guardar(new UsuarioDTO(id, username, nombre, apellidos, email, rol, true));
    }

    public SescamBackendGateway getGateway() { return gateway; }
    public PrescripcionRepositoryInMemory getPrescripcionRepository() { return prescripcionRepository; }
    public RealizacionPruebasServiceImpl getRealizacionPruebasService() { return realizacionPruebasService; }
    public InformeClinicoServiceImpl getInformeClinicoService() { return informeClinicoService; }
    public EstadisticasRepositorioEnMemoria getEstadisticasRepository() { return estadisticasRepository; }
    public IncidenciaRepositoryInMemory getIncidenciaRepository() { return incidenciaRepository; }
    public List<NotificacionDTO> getMensajesEntregadosCanal() { return mensajesEntregadosCanal; }
    public Map<String, InformeRadiologicoDTO> getInformesPublicadosHce() { return informesPublicadosHce; }
}
