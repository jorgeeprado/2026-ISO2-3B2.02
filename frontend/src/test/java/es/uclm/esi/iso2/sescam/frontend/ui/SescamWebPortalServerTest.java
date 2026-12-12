package es.uclm.esi.iso2.sescam.frontend.ui;

import es.uclm.esi.iso2.sescam.common.dto.AuditoriaAccesoDTO;
import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EntradaListaEsperaDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.dto.TurnoAgendaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoCita;
import es.uclm.esi.iso2.sescam.common.enums.EstadoEntradaEspera;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.EstadoTurno;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.enums.TipoNotificacion;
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
import es.uclm.esi.iso2.sescam.frontend.client.SescamBackendGateway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: Portal Web Cliente HTTP - SescamWebPortalServer")
class SescamWebPortalServerTest {

    @Mock private IUsuariosSeguridadService usuariosService;
    @Mock private IPrescripcionService prescripcionService;
    @Mock private ICitasAgendasService citasAgendasService;
    @Mock private IRealizacionInformesService informesService;
    @Mock private INotificacionesCalidadService notificacionesService;
    @Mock private ICatalogoConfiguracionService catalogoService;
    @Mock private IAnaliticaEstadisticasService analiticaService;
    @Mock private IAuditoriaService auditoriaService;
    @Mock private GestionAgendaService gestionAgendaService;
    @Mock private DisponibilidadAgendaService disponibilidadService;
    @Mock private GestionListaEsperaService listaEsperaService;
    @Mock private CitacionAdministrativaService citacionAdminService;
    @Mock private ConsultaCitasService consultaCitasService;
    @Mock private ConsultaSolicitudesAgendasService consultaSolicitudesService;
    @Mock private ReasignacionHuecosService reasignacionService;

    private SescamWebPortalServer server;
    private HttpClient http;
    private String baseUrl;

    @BeforeEach
    void setUp() throws Exception {
        SescamBackendGateway gateway = SescamBackendGateway.builder()
                .usuariosSeguridad(usuariosService)
                .prescripcion(prescripcionService)
                .citasAgendas(citasAgendasService)
                .realizacionInformes(informesService)
                .notificacionesCalidad(notificacionesService)
                .catalogoConfiguracion(catalogoService)
                .analiticaEstadisticas(analiticaService)
                .auditoria(auditoriaService)
                .gestionAgenda(gestionAgendaService)
                .disponibilidadAgenda(disponibilidadService)
                .gestionListaEspera(listaEsperaService)
                .citacionAdministrativa(citacionAdminService)
                .consultaCitas(consultaCitasService)
                .consultaSolicitudesAgendas(consultaSolicitudesService)
                .reasignacionHuecos(reasignacionService)
                .build();
        server = new SescamWebPortalServer(gateway);
        int port = server.start(0);
        assertEquals(port, server.getPort());
        assertEquals(port, server.start(0));
        baseUrl = "http://127.0.0.1:" + port;
        http = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        server.close();
        assertEquals(-1, server.getPort());
    }

    @Test
    @DisplayName("Debe servir la página HTML principal, estado de salud y rutas de error 404/405/400")
    void testHtmlHealthYErroresHttp() throws Exception {
        HttpResponse<String> html = get("/");
        assertEquals(200, html.statusCode());
        assertTrue(html.body().contains("SESCAM"));
        assertTrue(html.body().contains("/api/catalogo"));

        HttpResponse<String> health = get("/api/health");
        assertEquals(200, health.statusCode());
        assertTrue(health.body().contains("\"status\":\"UP\""));

        assertEquals(404, get("/ruta-inexistente").statusCode());
        assertEquals(404, get("/assets/no-existe.png").statusCode());
        assertEquals(405, get("/api/citas/asignar").statusCode());
        assertEquals(405, get("/api/citas/confirmar").statusCode());
        assertEquals(405, get("/api/informes/firmar").statusCode());
        assertEquals(405, get("/api/incidencias").statusCode());
        assertEquals(400, get("/api/menu?rol=ROL_INVALIDO").statusCode());

        HttpResponse<String> css = get("/assets/portal.css");
        assertEquals(200, css.statusCode());
        assertTrue(css.body().contains("--header"));
        assertTrue(css.body().contains("--primary"));
        assertTrue(css.headers().firstValue("Content-Type").orElse("").contains("text/css"));

        HttpResponse<String> js = get("/assets/portal.js");
        assertEquals(200, js.statusCode());
        assertTrue(js.body().contains("apiFetch"));

        for (String img : List.of("/assets/img/hero-radiologia.jpg", "/assets/img/dicom-tac-craneo.jpg", "/assets/img/dicom-rx-torax.jpg")) {
            HttpResponse<byte[]> imgRes = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + img)).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, imgRes.statusCode(), "Debe servir imagen " + img);
            assertTrue(imgRes.body().length > 1024);
        }
    }

    @Test
    @DisplayName("Debe exponer pacientes, consentimientos RN-04, confirmación de citas e incidencias CU-04")
    void testPacientesConsentimientosConfirmacionEIncidencias() throws Exception {
        PacienteDTO pac = new PacienteDTO("PAC-1", "CIP-CLM-0001", "11223344A", "Lucía", "Gómez",
                LocalDate.of(1990, 1, 1), "+34600000000", "lucia@sescam.es", true);
        when(usuariosService.obtenerPaciente("PAC-1")).thenReturn(pac);
        when(usuariosService.obtenerPaciente("NO-EXISTE")).thenReturn(null);

        HttpResponse<String> pacOk = get("/api/pacientes?id=PAC-1");
        assertEquals(200, pacOk.statusCode());
        assertTrue(pacOk.body().contains("CIP-CLM-0001"));
        assertEquals(404, get("/api/pacientes?id=NO-EXISTE").statusCode());

        ConsentimientoDTO cons = new ConsentimientoDTO("CONS-1", "PAC-1", "TAC-CRANEO",
                LocalDateTime.now(), true, true, false, false, 88.0, "HASH-1");
        when(informesService.firmarConsentimientoInformado(any())).thenReturn(cons);
        when(informesService.validarConsentimientoPrevio("PAC-1", "TAC-CRANEO")).thenReturn(true);

        HttpResponse<String> postCons = postForm("/api/consentimientos",
                "pacienteId=PAC-1&tipoPruebaId=TAC-CRANEO&filtrado=88.0&checklist=true");
        assertEquals(201, postCons.statusCode());
        assertTrue(postCons.body().contains("CONS-1"));
        assertTrue(postCons.body().contains("\"valido\":true"));
        HttpResponse<String> getCons = get("/api/consentimientos?pacienteId=PAC-1&tipoPruebaId=TAC-CRANEO");
        assertEquals(200, getCons.statusCode());
        assertTrue(getCons.body().contains("\"valido\":true"));

        ConsentimientoDTO consRiesgo = new ConsentimientoDTO("CONS-2", "PAC-2", "TAC-CRANEO",
                LocalDateTime.now(), true, true, false, false, 20.0, "HASH-2");
        when(informesService.firmarConsentimientoInformado(any())).thenReturn(consRiesgo);
        when(informesService.validarConsentimientoPrevio("PAC-2", "TAC-CRANEO")).thenReturn(false);
        HttpResponse<String> postConsRiesgo = postForm("/api/consentimientos",
                "pacienteId=PAC-2&tipoPruebaId=TAC-CRANEO&filtrado=20.0&checklist=true");
        assertEquals(201, postConsRiesgo.statusCode());
        assertTrue(postConsRiesgo.body().contains("\"valido\":false"));

        // Prescripción sin indicación clínica ni justificación debe rechazarse con 400
        HttpResponse<String> prescSinIndicacion = postForm("/api/prescripciones",
                "pacienteId=PAC-1&medicoId=MED-1&tipoPruebaId=TAC-CRANEO&prioridad=URGENTE");
        assertEquals(400, prescSinIndicacion.statusCode());
        assertTrue(prescSinIndicacion.body().contains("indicacion clinica"));

        when(citasAgendasService.confirmarCita("CITA-1")).thenReturn(true);
        HttpResponse<String> conf = postForm("/api/citas/confirmar", "citaId=CITA-1");
        assertEquals(200, conf.statusCode());
        assertTrue(conf.body().contains("\"confirmada\":true"));

        IncidenciaDTO inc = new IncidenciaDTO("INC-1", "PAC-1", "CITA-1",
                TipoIncidencia.RECLAMACION_PACIENTE, "Muy buena atención", 5, LocalDateTime.now());
        when(notificacionesService.registrarIncidenciaOEncuesta(any())).thenReturn(inc);
        HttpResponse<String> postInc = postForm("/api/incidencias",
                "pacienteId=PAC-1&citaId=CITA-1&tipo=RECLAMACION_PACIENTE&puntuacion=5&descripcion=Excelente");
        assertEquals(201, postInc.statusCode());
        assertTrue(postInc.body().contains("INC-1"));

        // Control RBAC por cabecera X-Portal-Rol en endpoints sensibles
        HttpResponse<String> pacPresc = http.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/prescripciones"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .header("X-Portal-Rol", "PACIENTE")
                        .POST(HttpRequest.BodyPublishers.ofString("pacienteId=PAC-1&prioridad=URGENTE"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(403, pacPresc.statusCode());

        HttpResponse<String> pacAudit = http.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/auditoria"))
                        .header("X-Portal-Rol", "PACIENTE")
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(403, pacAudit.statusCode());

        HttpResponse<String> medAsignar = http.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/citas/asignar"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .header("X-Portal-Rol", "MEDICO")
                        .POST(HttpRequest.BodyPublishers.ofString("solicitudId=SOL-1&turnoId=T-1"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(403, medAsignar.statusCode());
    }

    @Test
    @DisplayName("Debe exponer menú, catálogo, agendas, lista de espera, citas, historial, notificaciones, auditoría y cuadro de mando")
    void testEndpointsConsultaYCreacion() throws Exception {
        HttpResponse<String> menu = get("/api/menu?rol=MEDICO");
        assertEquals(200, menu.statusCode());
        assertTrue(menu.body().contains("\"rol\":\"MEDICO\""));

        PruebaCatalogoDTO prueba = new PruebaCatalogoDTO();
        prueba.setId("TAC-CRANEO");
        prueba.setCodigo("TAC-01");
        prueba.setNombre("TAC Cráneo");
        prueba.setModalidad(ModalidadPrueba.TAC);
        prueba.setDuracionEstimadaMinutos(20);
        prueba.setRequiereContraste(true);
        when(catalogoService.listarCatalogoActivo()).thenReturn(List.of(prueba));
        HttpResponse<String> catalogo = get("/api/catalogo");
        assertEquals(200, catalogo.statusCode());
        assertTrue(catalogo.body().contains("TAC-CRANEO"));

        SolicitudPruebaDTO creada = new SolicitudPruebaDTO();
        creada.setId("SOL-100");
        creada.setPacienteId("PAC-1");
        creada.setMedicoPrescriptorId("MED-1");
        creada.setTipoPruebaId("TAC-CRANEO");
        creada.setPrioridad(Prioridad.URGENTE);
        creada.setEstado(EstadoSolicitud.PENDIENTE_CITACION);
        EntradaListaEsperaDTO entrada = new EntradaListaEsperaDTO(
                "SOL-100", "PAC-1", "TAC-CRANEO", Prioridad.URGENTE,
                LocalDateTime.now(), LocalDateTime.now(), EstadoEntradaEspera.EN_ESPERA, null, null);
        when(prescripcionService.prescribirPrueba(any())).thenReturn(creada);
        when(listaEsperaService.inscribir(creada)).thenReturn(entrada);

        HttpResponse<String> postPresc = postForm("/api/prescripciones",
                "pacienteId=PAC-1&medicoId=MED-1&tipoPruebaId=TAC-CRANEO&prioridad=URGENTE&justificacion=Cefalea");
        assertEquals(201, postPresc.statusCode());
        assertTrue(postPresc.body().contains("\"solicitudId\":\"SOL-100\""));

        when(prescripcionService.listarSolicitudesPorPaciente("PAC-1")).thenReturn(List.of(creada));
        assertTrue(get("/api/prescripciones?pacienteId=PAC-1").body().contains("SOL-100"));

        LocalDate fecha = LocalDate.now().plusDays(1);
        TurnoAgendaDTO turno = new TurnoAgendaDTO(
                "AG-1#09:00", "AG-1", TipoRecurso.SALA, "SALA-TAC-1",
                fecha, LocalTime.of(9, 0), LocalTime.of(9, 20), EstadoTurno.LIBRE, null, null);
        when(gestionAgendaService.consultarAgenda(TipoRecurso.SALA, "SALA-TAC-1", fecha)).thenReturn(List.of(turno));
        when(listaEsperaService.consultarLista("TAC-CRANEO")).thenReturn(List.of(entrada));
        assertTrue(get("/api/agendas?tipo=SALA&recursoId=SALA-TAC-1&fecha=" + fecha).body().contains("AG-1#09:00"));
        assertTrue(get("/api/lista-espera?tipoPruebaId=TAC-CRANEO").body().contains("SOL-100"));

        CitaDTO cita = new CitaDTO();
        cita.setId("CITA-100");
        cita.setSolicitudId("SOL-100");
        cita.setPacienteId("PAC-1");
        cita.setFechaHora(LocalDateTime.now().plusDays(1));
        cita.setEstado(EstadoCita.PROGRAMADA);
        when(citacionAdminService.asignarCita("SOL-100", "AG-1#09:00", "Prioridad urgente")).thenReturn(cita);
        when(consultaCitasService.listarCitasPorSolicitud("SOL-100")).thenReturn(List.of(cita));

        HttpResponse<String> postCita = postForm("/api/citas/asignar",
                "solicitudId=SOL-100&turnoId=AG-1%2309%3A00&motivo=Prioridad+urgente");
        assertEquals(201, postCita.statusCode());
        assertTrue(postCita.body().contains("CITA-100"));
        assertTrue(get("/api/citas?solicitudId=SOL-100").body().contains("CITA-100"));

        InformeRadiologicoDTO informe = new InformeRadiologicoDTO();
        informe.setId("INF-100");
        informe.setPacienteId("PAC-1");
        informe.setMedicoPrescriptorId("MED-1");
        informe.setStudyInstanceUID("1.2.840.10008.1");
        informe.setHallazgos("Hemorragia subdural");
        informe.setHallazgoCritico(true);
        informe.setEstado(EstadoInforme.FIRMADO);
        when(informesService.crearInforme(any())).thenReturn(informe);
        when(informesService.firmarInformeDigitalmente(anyString(), anyString(), anyString())).thenReturn(informe);
        when(informesService.consultarHistorialPruebas("PAC-1")).thenReturn(List.of(informe));

        HttpResponse<String> postInf = postForm("/api/informes/firmar",
                "pacienteId=PAC-1&medicoPrescriptorId=MED-1&radiologoId=RAD-1&hallazgos=Hemorragia+subdural&critico=true");
        assertEquals(201, postInf.statusCode());
        assertTrue(postInf.body().contains("INF-100"));
        verify(informesService).firmarInformeDigitalmente("INF-100", "RAD-1", "SHA256-DEMO");
        assertTrue(get("/api/historial?pacienteId=PAC-1").body().contains("INF-100"));

        NotificacionDTO notif = new NotificacionDTO(
                "NOT-1", "MED-1", TipoNotificacion.ALERTA_HALLAZGO_CRITICO,
                "Hallazgo crítico", "Revisar INF-100", LocalDateTime.now(), false, "INF-100");
        when(notificacionesService.consultarNotificaciones("MED-1")).thenReturn(List.of(notif));
        assertTrue(get("/api/notificaciones?usuarioId=MED-1").body().contains("ALERTA_HALLAZGO_CRITICO"));

        AuditoriaAccesoDTO aud = new AuditoriaAccesoDTO();
        aud.setId("AUD-1");
        aud.setUsuarioId("RAD-1");
        aud.setPacienteIdAfectado("PAC-1");
        aud.setAccion("CONSULTA_HISTORIAL");
        aud.setRecursoAccedido("PAC-1");
        aud.setTimestamp(LocalDateTime.now());
        when(auditoriaService.consultarAuditorias(null, null, "PAC-1")).thenReturn(List.of(aud));
        assertTrue(get("/api/auditoria?pacienteId=PAC-1").body().contains("CONSULTA_HISTORIAL"));

        when(analiticaService.generarCuadroMandoGlobal("ADMIN-1")).thenReturn(Map.of("totalPruebas", 5));
        assertTrue(get("/api/cuadro-mando").body().contains("\"totalPruebas\":5"));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postForm(String path, String body) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
