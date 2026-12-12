package es.uclm.esi.iso2.sescam.integracion;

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
import es.uclm.esi.iso2.sescam.common.enums.EstadoCita;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.enums.TipoNotificacion;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import es.uclm.esi.iso2.sescam.frontend.client.SescamBackendGateway;
import es.uclm.esi.iso2.sescam.frontend.ui.SescamWebPortalServer;
import es.uclm.esi.iso2.sescam.informes.dominio.ConsentimientoRequeridoException;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.Prescripcion;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.SeguimientoNoValidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas de Integración End-to-End :: Frontend + 7 Módulos Backend SESCAM (Iteración N.1)")
class SescamEndToEndIntegrationTest {

    @Test
    @DisplayName("E2E Clínico Real (sin mocks internos): SSO -> Pacientes -> Catálogo -> Prescripción -> Agendas/Espera RN-01 -> Citación/Reasignación -> Consentimiento/DICOM RN-04 -> Informe Crítico CU-24 -> Historial CU-03 -> Auditoría RN-07 -> Calidad CU-04 -> Analítica")
    void testFlujoClinicoCompletoMultiModuloSinMocks() {
        SescamApplicationBootstrap bootstrap = new SescamApplicationBootstrap().seedDemoData();
        SescamBackendGateway gw = bootstrap.getGateway();

        // 1. Autenticación federada y RBAC (Módulo 5 / CU-18)
        UsuarioDTO medico = gw.autenticar("dr.garcia", "SSO-dr.garcia");
        assertEquals(RolUsuario.MEDICO, medico.getRol());
        assertTrue(gw.verificarAcceso("MED-1", "PRESCRIBIR_PRUEBA"));
        assertTrue(gw.verificarAcceso("PAC-1", "CONSULTAR_HISTORIAL"));

        // 2. Alta de paciente por sincronización de censo hospitalario SisAdmision (Módulo 5 / CU-12)
        PacienteDTO pacCenso = gw.consultarPaciente("CIP-CENSO-7788");
        assertNotNull(pacCenso);
        assertEquals("Carlos", pacCenso.getNombre());

        // 3. Catálogo de pruebas (Módulo 6 real / CU-17)
        PruebaCatalogoDTO rm = gw.guardarTipoPrueba(new PruebaCatalogoDTO(
                "RM-CEREBRAL", "RM-01", "Resonancia Magnetica Cerebral", ModalidadPrueba.RM,
                40, false, true, "Retirar objetos metalicos", true, true));
        assertTrue(gw.obtenerCatalogoActivo().stream().anyMatch(p -> "RM-CEREBRAL".equals(p.getId())));

        // 4. Agendas y Prescripciones + ordenación RN-01 en Lista de Espera (Módulos 1 y 2 / CU-06, CU-14, CU-15)
        LocalDate fechaAgenda = LocalDate.now().plusDays(1);
        gw.crearFranjaAgenda(new AgendaMedicaDTO(
                "AG-RM-E2E", "SALA-RM-1", rm.getId(), fechaAgenda,
                LocalTime.of(10, 0), LocalTime.of(10, 40), 40), TipoRecurso.SALA);

        SolicitudPruebaDTO solOrdinaria = new SolicitudPruebaDTO();
        solOrdinaria.setPacienteId("PAC-2");
        solOrdinaria.setMedicoPrescriptorId("MED-1");
        solOrdinaria.setTipoPruebaId(rm.getId());
        solOrdinaria.setPrioridad(Prioridad.ORDINARIO);
        solOrdinaria.setIndicacionClinica("Control anual");
        solOrdinaria.setJustificacionDiagnostica("Seguimiento benigno");
        SolicitudPruebaDTO ordCreada = gw.prescribirPrueba(solOrdinaria);

        SolicitudPruebaDTO solUrgente = new SolicitudPruebaDTO();
        solUrgente.setPacienteId("PAC-1");
        solUrgente.setMedicoPrescriptorId("MED-1");
        solUrgente.setTipoPruebaId(rm.getId());
        solUrgente.setPrioridad(Prioridad.URGENTE);
        solUrgente.setIndicacionClinica("Focalidad neurologica aguda");
        solUrgente.setJustificacionDiagnostica("Descartar isquemia");
        SolicitudPruebaDTO urgCreada = gw.prescribirPrueba(solUrgente);

        // Seguimiento periódico (CU-07): exige solicitud previa COMPLETADA antes del siguiente ciclo
        SolicitudPruebaDTO seguimiento = gw.prescribirSeguimientoPeriodico(ordCreada, 6);
        assertThrows(SeguimientoNoValidoException.class,
                () -> gw.autogenerarSiguienteCicloSeguimiento(seguimiento.getId()));
        seguimiento.setEstado(EstadoSolicitud.COMPLETADA);
        bootstrap.getPrescripcionRepository().guardar(Prescripcion.desdeDTO(seguimiento));
        SolicitudPruebaDTO siguienteCiclo = gw.autogenerarSiguienteCicloSeguimiento(seguimiento.getId());
        assertEquals(EstadoSolicitud.PENDIENTE_CITACION, siguienteCiclo.getEstado());

        gw.inscribirListaEspera(ordCreada);
        gw.inscribirListaEspera(urgCreada);
        List<EntradaListaEsperaDTO> listaEspera = gw.consultarListaEspera(rm.getId());
        assertEquals(2, listaEspera.size());
        assertEquals(urgCreada.getId(), listaEspera.get(0).idSolicitud(),
                "RN-01: La solicitud URGENTE debe priorizarse antes que la ORDINARIO previa");

        // 5. Citación Administrativa + Autogestión + Cancelación + Reasignación de hueco (Módulo 1 / CU-13, CU-01, CU-23)
        List<TurnoAgendaDTO> libres = gw.consultarHuecosLibres(TipoRecurso.SALA, "SALA-RM-1", fechaAgenda);
        assertEquals(1, libres.size());
        String turnoId = libres.get(0).idTurno();

        CitaDTO citaUrgente = gw.asignarCitaAdministrativa(urgCreada.getId(), turnoId, "Prioridad clinica urgente");
        assertEquals(EstadoCita.PROGRAMADA, citaUrgente.getEstado());
        assertEquals(1, gw.listarCitasPaciente("PAC-1").size());
        assertTrue(gw.confirmarCita(citaUrgente.getId()));

        // Cancelación y reasignación automática al siguiente paciente en espera (PAC-2)
        CitaDTO cancelada = gw.cancelarCitaAdministrativa(citaUrgente.getId(), "Paciente ingresa en UCI");
        assertEquals(EstadoCita.CANCELADA, cancelada.getEstado());
        Optional<CitaDTO> reasignada = gw.reasignarHuecoLiberado(turnoId, urgCreada.getId());
        assertTrue(reasignada.isPresent());
        assertEquals("PAC-2", reasignada.get().getPacienteId());

        // 6. Realización técnica DICOM + Bloqueo RN-04 sin consentimiento (Módulo 3 / CU-22, CU-10)
        RegistroRealizacionDTO regSinConsentimiento = new RegistroRealizacionDTO();
        regSinConsentimiento.setCitaId(citaUrgente.getId());
        regSinConsentimiento.setStudyInstanceUID("1.2.840.10008.E2E.99");
        regSinConsentimiento.setMedicoRadiologoId("RAD-1");
        regSinConsentimiento.setContrasteAdministrado(true);
        regSinConsentimiento.setConsentimientoPrevioValidado(false);
        assertThrows(ConsentimientoRequeridoException.class,
                () -> bootstrap.getRealizacionPruebasService()
                        .registrarRealizacion(regSinConsentimiento, "PAC-1", rm.getId(), true));

        ConsentimientoDTO consent = new ConsentimientoDTO();
        consent.setPacienteId("PAC-1");
        consent.setTipoPruebaId(rm.getId());
        consent.setChecklistSeguridadCompletado(true);
        consent.setAlergiaContrasteYodado(false);
        consent.setPortaMarcapasosOImplanteMetalico(false);
        consent.setValorFiltradoGlomerular(85.0);
        gw.firmarConsentimiento(consent);
        assertTrue(gw.validarConsentimientoPrevio("PAC-1", rm.getId()));

        regSinConsentimiento.setConsentimientoPrevioValidado(true);
        RegistroRealizacionDTO realizacion = bootstrap.getRealizacionPruebasService()
                .registrarRealizacion(regSinConsentimiento, "PAC-1", rm.getId(), true);
        assertNotNull(realizacion.getId());

        // 7. Informe radiológico crítico -> HCE + Alerta CU-24 + Historial CU-03 + Auditoría RN-07
        InformeRadiologicoDTO borrador = new InformeRadiologicoDTO();
        borrador.setCitaId(citaUrgente.getId());
        borrador.setPacienteId("PAC-1");
        borrador.setMedicoPrescriptorId("MED-1");
        borrador.setMedicoRadiologoId("RAD-1");
        borrador.setStudyInstanceUID("1.2.840.10008.E2E.99");
        borrador.setHallazgos("Lesion isquemica aguda en arteria cerebral media");
        borrador.setConclusionDiagnostica("Codigo Ictus activado");
        borrador.setHallazgoCritico(true);

        InformeRadiologicoDTO creado = gw.crearInforme(borrador);
        InformeRadiologicoDTO firmado = gw.firmarInformeDigitalmente(creado.getId(), "RAD-1", "SHA256-RAD-E2E");
        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertTrue(bootstrap.getInformesPublicadosHce().containsKey(firmado.getId()),
                "El informe firmado debe publicarse en HCE");

        List<NotificacionDTO> alertasMedico = gw.consultarNotificaciones("MED-1");
        assertEquals(1, alertasMedico.stream()
                .filter(n -> n.getTipo() == TipoNotificacion.ALERTA_HALLAZGO_CRITICO
                        && firmado.getId().equals(n.getReferenciaEntidadId()))
                .count());
        assertFalse(bootstrap.getMensajesEntregadosCanal().isEmpty());

        List<InformeRadiologicoDTO> historial = gw.consultarHistorialInformes("PAC-1");
        assertEquals(1, historial.size());
        assertEquals(firmado.getId(), historial.get(0).getId());

        List<AuditoriaAccesoDTO> trazasPac1 = gw.consultarAuditorias(null, null, "PAC-1");
        assertTrue(trazasPac1.stream().anyMatch(a -> "FIRMA".equals(a.getAccion())));
        assertTrue(trazasPac1.stream().anyMatch(a -> "LECTURA".equals(a.getAccion())));

        // 8. Incidencias y Encuestas de Satisfacción (Módulo 4 / CU-04) y Analítica (Módulo 7 / CU-11, CU-16, CU-21)
        IncidenciaDTO inc = new IncidenciaDTO(
                null, "PAC-1", citaUrgente.getId(), TipoIncidencia.RECLAMACION_PACIENTE,
                "Demora leve en sala", null, null);
        IncidenciaDTO incRegistrada = gw.reportarIncidenciaOEncuesta(inc);
        assertNotNull(incRegistrada.getId());
        assertEquals(TipoIncidencia.RECLAMACION_PACIENTE, incRegistrada.getTipo());

        IncidenciaDTO encuesta = new IncidenciaDTO(
                null, "PAC-1", citaUrgente.getId(), null,
                "Atencion radiologica excelente", 5, null);
        IncidenciaDTO encRegistrada = gw.reportarIncidenciaOEncuesta(encuesta);
        assertNotNull(encRegistrada.getId());
        assertEquals(5, encRegistrada.getPuntuacionSatisfaccion());
        assertEquals(2, bootstrap.getIncidenciaRepository().buscarPorPaciente("PAC-1").size());
        assertThrows(IllegalArgumentException.class, () -> gw.reportarIncidenciaOEncuesta(encuesta),
                "D-043: No debe permitirse duplicar la encuesta de satisfacción para una misma cita");

        bootstrap.getEstadisticasRepository().guardarSolicitud(urgCreada);
        Map<String, Object> statsMedico = gw.consultarEstadisticasMedico("MED-1");
        assertFalse(statsMedico.isEmpty());
        EstadisticaOperativaDTO demoras = gw.obtenerInformeDemoras(LocalDate.now().minusDays(7), LocalDate.now().plusDays(1));
        assertNotNull(demoras);
        assertFalse(gw.obtenerCuadroMando("ADMIN-1").isEmpty());
    }

    @Test
    @DisplayName("E2E Web Portal Real HTTP: HTML5 + prescripción -> citación -> informe crítico -> alerta CU-24 sin duplicados -> historial -> auditoría -> dashboard")
    void testPortalWebHttpRealDePuntaAPunta() throws Exception {
        SescamApplicationBootstrap bootstrap = new SescamApplicationBootstrap().seedDemoData();
        HttpClient http = HttpClient.newHttpClient();

        try (SescamWebPortalServer portal = new SescamWebPortalServer(bootstrap.getGateway())) {
            int port = portal.start(0);
            String baseUrl = "http://127.0.0.1:" + port;

            HttpResponse<String> landing = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, landing.statusCode());
            assertTrue(landing.body().contains("SESCAM"));

            HttpResponse<String> catalogo = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/catalogo")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, catalogo.statusCode());
            assertTrue(catalogo.body().contains("TAC-CRANEO"));

            HttpResponse<String> presc = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/prescripciones"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "pacienteId=PAC-1&medicoId=MED-1&tipoPruebaId=TAC-CRANEO&prioridad=URGENTE&justificacion=Trauma"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(201, presc.statusCode());
            String solId = extraerCampoJson(presc.body(), "solicitudId");
            assertNotNull(solId);

            LocalDate manana = LocalDate.now().plusDays(1);
            String turnoEncoded = URLEncoder.encode("AG-TAC-MANANA#09:00", StandardCharsets.UTF_8);
            HttpResponse<String> asignar = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/citas/asignar"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "solicitudId=" + URLEncoder.encode(solId, StandardCharsets.UTF_8)
                                            + "&turnoId=" + turnoEncoded + "&motivo=Urgencia"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(201, asignar.statusCode());
            assertTrue(asignar.body().contains("PROGRAMADA"));
            String citaId = extraerCampoJson(asignar.body(), "id");

            HttpResponse<String> citasPaciente = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/citas?pacienteId=PAC-1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, citasPaciente.statusCode());
            assertTrue(citasPaciente.body().contains(citaId));

            HttpResponse<String> informe = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/informes/firmar"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "pacienteId=PAC-1&medicoPrescriptorId=MED-1&radiologoId=RAD-1&studyInstanceUID=1.2.840.10008.HTTP.1&hallazgos=Neumotorax+a+tension&critico=true"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(201, informe.statusCode());
            String informeId = extraerCampoJson(informe.body(), "id");
            assertNotNull(informeId);

            // Verifica que CU-24 se emitió una sola vez desde Módulo 3 y no duplicada por el frontend
            List<NotificacionDTO> alertasMedico = bootstrap.getGateway().consultarNotificaciones("MED-1").stream()
                    .filter(n -> n.getTipo() == TipoNotificacion.ALERTA_HALLAZGO_CRITICO
                            && informeId.equals(n.getReferenciaEntidadId()))
                    .toList();
            assertEquals(1, alertasMedico.size(),
                    "La firma de un informe crítico vía HTTP debe generar exactamente una alerta CU-24");

            HttpResponse<String> notifsHttp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/notificaciones?usuarioId=MED-1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, notifsHttp.statusCode());
            assertTrue(notifsHttp.body().contains(informeId));

            HttpResponse<String> historialHttp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/historial?pacienteId=PAC-1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, historialHttp.statusCode());
            assertTrue(historialHttp.body().contains(informeId));

            HttpResponse<String> auditoriaHttp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/auditoria?pacienteId=PAC-1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, auditoriaHttp.statusCode());
            assertTrue(auditoriaHttp.body().contains("FIRMA"));

            HttpResponse<String> agendasHttp = http.send(
                    HttpRequest.newBuilder(URI.create(
                            baseUrl + "/api/agendas?tipo=SALA&recursoId=SALA-TAC-1&fecha=" + manana)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, agendasHttp.statusCode());
            assertTrue(agendasHttp.body().contains("OCUPADO"));

            HttpResponse<String> cuadroHttp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/cuadro-mando")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, cuadroHttp.statusCode());
            assertTrue(cuadroHttp.body().contains("pruebasRealizadas") || !cuadroHttp.body().isBlank());
        }
    }

    @Test
    @DisplayName("E2E Web Portal HTTP: un StudyInstanceUID rechazado por el PACS devuelve 400 y no crea ningún informe")
    void testPortalWebEstudioDicomNoValidoDevuelve400() throws Exception {
        SescamApplicationBootstrap bootstrap = new SescamApplicationBootstrap().seedDemoData();
        HttpClient http = HttpClient.newHttpClient();

        try (SescamWebPortalServer portal = new SescamWebPortalServer(bootstrap.getGateway())) {
            String baseUrl = "http://127.0.0.1:" + portal.start(0);

            HttpResponse<String> informe = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/informes/firmar"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "pacienteId=PAC-1&studyInstanceUID=INVALIDO-1&hallazgos=Sin+hallazgos"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(400, informe.statusCode(), "Un estudio DICOM no válido es un error del cliente: " + informe.body());
            assertTrue(informe.body().contains("INVALIDO-1"));
            assertTrue(bootstrap.getGateway().consultarHistorialInformes("PAC-1").isEmpty(),
                    "No debe quedar ningún informe creado para un estudio rechazado por el PACS");
        }
    }

    @Test
    @DisplayName("Arranque humo de SescamDemoApplication con --smoke")
    void testDemoApplicationSmokeMode() throws Exception {
        assertDoesNotThrow(() -> SescamDemoApplication.main(new String[]{"--smoke"}));
    }

    private static String extraerCampoJson(String json, String campo) {
        String clave = "\"" + campo + "\":\"";
        int idx = json.indexOf(clave);
        assertTrue(idx >= 0, "Falta el campo " + campo + " en JSON: " + json);
        int start = idx + clave.length();
        int end = json.indexOf('"', start);
        return json.substring(start, end);
    }
}
