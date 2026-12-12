package es.uclm.esi.iso2.sescam.frontend.ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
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
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import es.uclm.esi.iso2.sescam.frontend.client.SescamBackendGateway;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;

/**
 * Servidor Web embebido (Java 17 JDK HttpServer, sin dependencias externas) para la capa Cliente (RNF-11).
 * Expone el Portal Web HTML5 y endpoints JSON delegando 100% en {@link SescamBackendGateway}.
 * <p>
 * Nota de diseño y alcance de la demo web:
 * <ul>
 *   <li>La cabecera {@code X-Portal-Rol} actúa como restricción de interfaz / perfil activo en la fachada web,
 *       no como autenticación SSO completa con tokens; las llamadas sin cabecera mantienen compatibilidad con
 *       los tests de integración y utilidades de línea de comandos.</li>
 *   <li>{@code POST /api/citas/confirmar} delega en Módulo 1 ({@code confirmarCita}, validación de titularidad
 *       RN-02), que no persiste cambio de estado en el repositorio de citas; tras recargar la página la cita
 *       vuelve a mostrarse como {@code PROGRAMADA}.</li>
 * </ul>
 */
public class SescamWebPortalServer implements AutoCloseable {

    private static final Map<String, AssetSpec> ASSETS_PERMITIDOS = Map.of(
            "/assets/portal.css", new AssetSpec("/portal/portal.css", "text/css; charset=UTF-8"),
            "/assets/portal.js", new AssetSpec("/portal/portal.js", "application/javascript; charset=UTF-8"),
            "/assets/img/hero-radiologia.jpg", new AssetSpec("/portal/img/hero-radiologia.jpg", "image/jpeg"),
            "/assets/img/dicom-tac-craneo.jpg", new AssetSpec("/portal/img/dicom-tac-craneo.jpg", "image/jpeg"),
            "/assets/img/dicom-rx-torax.jpg", new AssetSpec("/portal/img/dicom-rx-torax.jpg", "image/jpeg")
    );

    private record AssetSpec(String resourcePath, String contentType) {
    }

    private final SescamBackendGateway gateway;
    private final SescamClientView clientView;
    private HttpServer server;

    public SescamWebPortalServer(SescamBackendGateway gateway) {
        this(gateway, new SescamClientView());
    }

    public SescamWebPortalServer(SescamBackendGateway gateway, SescamClientView clientView) {
        this.gateway = Objects.requireNonNull(gateway, "El gateway no puede ser nulo");
        this.clientView = Objects.requireNonNull(clientView, "La vista cliente no puede ser nula");
    }

    public synchronized int start(int port) throws IOException {
        if (server != null) {
            return server.getAddress().getPort();
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        registrarRutas();
        server.start();
        return server.getAddress().getPort();
    }

    public synchronized int getPort() {
        return server != null ? server.getAddress().getPort() : -1;
    }

    @Override
    public synchronized void close() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private void registrarRutas() {
        server.createContext("/", ex -> {
            if (!"/".equals(ex.getRequestURI().getPath())) {
                enviarJson(ex, 404, "{\"error\":\"Ruta no encontrada\"}");
                return;
            }
            servirRecursoClasspath(ex, "/portal/index.html", "text/html; charset=UTF-8");
        });

        server.createContext("/assets/", ex -> {
            AssetSpec spec = ASSETS_PERMITIDOS.get(ex.getRequestURI().getPath());
            if (spec == null) {
                enviarJson(ex, 404, "{\"error\":\"Recurso estatico no encontrado\"}");
                return;
            }
            servirRecursoClasspath(ex, spec.resourcePath(), spec.contentType());
        });

        server.createContext("/api/health", ex ->
                enviarJson(ex, 200, "{\"status\":\"UP\",\"servicio\":\"SESCAM Portal Radiodiagnostico\"}"));

        server.createContext("/api/menu", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            RolUsuario rol = RolUsuario.valueOf(q.getOrDefault("rol", "PACIENTE").toUpperCase());
            List<String> menu = clientView.obtenerOpcionesMenuPorRol(rol);
            enviarJson(ex, 200, jsonObj(Map.of("rol", rol.name(), "opciones", menu)));
        }));

        server.createContext("/api/pacientes", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String id = q.getOrDefault("id", "PAC-1");
            PacienteDTO pac = gateway.consultarPaciente(id);
            if (pac == null) {
                enviarJson(ex, 404, "{\"error\":\"Paciente no encontrado\"}");
                return;
            }
            enviarJson(ex, 200, jsonObj(pacienteAMap(pac)));
        }));

        server.createContext("/api/catalogo", ex -> ejecutarSeguro(ex, () -> {
            List<Map<String, Object>> lista = gateway.obtenerCatalogoActivo().stream()
                    .map(SescamWebPortalServer::pruebaAMap)
                    .toList();
            enviarJson(ex, 200, jsonArr(lista));
        }));

        server.createContext("/api/consentimientos", ex -> ejecutarSeguro(ex, () -> {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                Map<String, String> form = parseFormBody(ex);
                ConsentimientoDTO c = new ConsentimientoDTO();
                c.setPacienteId(req(form, "pacienteId", "PAC-1"));
                c.setTipoPruebaId(req(form, "tipoPruebaId", "TAC-CRANEO"));
                c.setChecklistSeguridadCompletado(Boolean.parseBoolean(form.getOrDefault("checklist", "true")));
                c.setAlergiaContrasteYodado(Boolean.parseBoolean(form.getOrDefault("alergia", "false")));
                c.setPortaMarcapasosOImplanteMetalico(Boolean.parseBoolean(form.getOrDefault("marcapasos", "false")));
                c.setValorFiltradoGlomerular(Double.parseDouble(form.getOrDefault("filtrado", "85.0")));
                ConsentimientoDTO firmado = gateway.firmarConsentimiento(c);
                boolean valido = gateway.validarConsentimientoPrevio(
                        firmado.getPacienteId(), firmado.getTipoPruebaId());
                Map<String, Object> body = new LinkedHashMap<>(consentimientoAMap(firmado));
                body.put("valido", valido);
                enviarJson(ex, 201, jsonObj(body));
                return;
            }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String pacId = q.getOrDefault("pacienteId", "PAC-1");
            String tipoId = q.getOrDefault("tipoPruebaId", "TAC-CRANEO");
            boolean valido = gateway.validarConsentimientoPrevio(pacId, tipoId);
            enviarJson(ex, 200, jsonObj(Map.of(
                    "pacienteId", pacId,
                    "tipoPruebaId", tipoId,
                    "valido", valido)));
        }));

        server.createContext("/api/prescripciones", ex -> ejecutarSeguro(ex, () -> {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                exigirRolWeb(ex, RolUsuario.MEDICO, RolUsuario.ADMIN_SISTEMA);
                Map<String, String> form = parseFormBody(ex);
                SolicitudPruebaDTO sol = new SolicitudPruebaDTO();
                sol.setPacienteId(req(form, "pacienteId", "PAC-1"));
                sol.setMedicoPrescriptorId(req(form, "medicoId", "MED-1"));
                sol.setTipoPruebaId(req(form, "tipoPruebaId", "TAC-CRANEO"));
                sol.setPrioridad(Prioridad.valueOf(req(form, "prioridad", "PREFERENTE").toUpperCase()));
                String indicacion = req(form, "indicacion", req(form, "justificacion", ""));
                if (indicacion.isBlank()) {
                    throw new IllegalArgumentException("La indicacion clinica es obligatoria para prescribir");
                }
                sol.setIndicacionClinica(indicacion);
                sol.setJustificacionDiagnostica(req(form, "justificacion", indicacion));
                SolicitudPruebaDTO creada = gateway.prescribirPrueba(sol);
                EntradaListaEsperaDTO entrada = gateway.inscribirListaEspera(creada);
                enviarJson(ex, 201, jsonObj(Map.of(
                        "solicitudId", creada.getId(),
                        "estado", String.valueOf(creada.getEstado()),
                        "prioridad", String.valueOf(creada.getPrioridad()),
                        "estadoListaEspera", String.valueOf(entrada.estado()))));
                return;
            }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String pacienteId = q.get("pacienteId");
            String medicoId = q.get("medicoId");
            List<SolicitudPruebaDTO> datos = (pacienteId != null && !pacienteId.isBlank())
                    ? gateway.listarPrescripcionesPaciente(pacienteId)
                    : gateway.listarPrescripcionesMedico(medicoId != null ? medicoId : "MED-1");
            enviarJson(ex, 200, jsonArr(datos.stream().map(SescamWebPortalServer::solicitudAMap).toList()));
        }));

        server.createContext("/api/agendas", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            TipoRecurso tipo = TipoRecurso.valueOf(q.getOrDefault("tipo", "SALA").toUpperCase());
            String recursoId = q.getOrDefault("recursoId", "SALA-TAC-1");
            LocalDate fecha = LocalDate.parse(q.getOrDefault("fecha", LocalDate.now().plusDays(1).toString()));
            List<TurnoAgendaDTO> turnos = gateway.consultarAgenda(tipo, recursoId, fecha);
            enviarJson(ex, 200, jsonArr(turnos.stream().map(SescamWebPortalServer::turnoAMap).toList()));
        }));

        server.createContext("/api/lista-espera", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String tipoPruebaId = q.getOrDefault("tipoPruebaId", "TAC-CRANEO");
            List<EntradaListaEsperaDTO> lista = gateway.consultarListaEspera(tipoPruebaId);
            enviarJson(ex, 200, jsonArr(lista.stream().map(SescamWebPortalServer::entradaAMap).toList()));
        }));

        server.createContext("/api/citas", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String solicitudId = q.get("solicitudId");
            List<CitaDTO> citas = (solicitudId != null && !solicitudId.isBlank())
                    ? gateway.listarCitasPorSolicitud(solicitudId)
                    : gateway.listarCitasPaciente(q.getOrDefault("pacienteId", "PAC-1"));
            enviarJson(ex, 200, jsonArr(citas.stream().map(SescamWebPortalServer::citaAMap).toList()));
        }));

        server.createContext("/api/citas/asignar", ex -> ejecutarSeguro(ex, () -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"error\":\"Metodo no permitido\"}");
                return;
            }
            exigirRolWeb(ex, RolUsuario.ADMINISTRATIVO_ADMISION, RolUsuario.ADMIN_SISTEMA);
            Map<String, String> form = parseFormBody(ex);
            CitaDTO cita = gateway.asignarCitaAdministrativa(
                    req(form, "solicitudId", ""),
                    req(form, "turnoId", ""),
                    form.getOrDefault("motivo", ""));
            enviarJson(ex, 201, jsonObj(citaAMap(cita)));
        }));

        // Módulo 1 confirma titularidad (RN-02) sin mutar estado persistido de CitaDTO (se mantiene en sesión del navegador)
        server.createContext("/api/citas/confirmar", ex -> ejecutarSeguro(ex, () -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"error\":\"Metodo no permitido\"}");
                return;
            }
            Map<String, String> form = parseFormBody(ex);
            String citaId = req(form, "citaId", "");
            boolean confirmada = gateway.confirmarCita(citaId);
            enviarJson(ex, 200, jsonObj(Map.of("citaId", citaId, "confirmada", confirmada)));
        }));

        server.createContext("/api/informes/firmar", ex -> ejecutarSeguro(ex, () -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"error\":\"Metodo no permitido\"}");
                return;
            }
            exigirRolWeb(ex, RolUsuario.MEDICO);
            Map<String, String> form = parseFormBody(ex);
            InformeRadiologicoDTO borrador = new InformeRadiologicoDTO();
            borrador.setCitaId(form.getOrDefault("citaId", "CITA-DEMO"));
            borrador.setPacienteId(req(form, "pacienteId", "PAC-1"));
            borrador.setMedicoPrescriptorId(req(form, "medicoPrescriptorId", "MED-1"));
            borrador.setMedicoRadiologoId(req(form, "radiologoId", "RAD-1"));
            borrador.setStudyInstanceUID(req(form, "studyInstanceUID", "1.2.840.10008.1"));
            borrador.setHallazgos(req(form, "hallazgos", "Estudio sin complicaciones"));
            borrador.setConclusionDiagnostica(req(form, "conclusion", "Valoracion completada"));
            borrador.setHallazgoCritico(Boolean.parseBoolean(form.getOrDefault("critico", "false")));
            InformeRadiologicoDTO creado = gateway.crearInforme(borrador);
            InformeRadiologicoDTO firmado = gateway.firmarInformeDigitalmente(
                    creado.getId(), borrador.getMedicoRadiologoId(), "SHA256-DEMO");
            enviarJson(ex, 201, jsonObj(informeAMap(firmado)));
        }));

        server.createContext("/api/historial", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            List<InformeRadiologicoDTO> informes = gateway.consultarHistorialInformes(q.getOrDefault("pacienteId", "PAC-1"));
            enviarJson(ex, 200, jsonArr(informes.stream().map(SescamWebPortalServer::informeAMap).toList()));
        }));

        server.createContext("/api/notificaciones", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            List<NotificacionDTO> lista = gateway.consultarNotificaciones(q.getOrDefault("usuarioId", "MED-1"));
            enviarJson(ex, 200, jsonArr(lista.stream().map(SescamWebPortalServer::notifAMap).toList()));
        }));

        server.createContext("/api/incidencias", ex -> ejecutarSeguro(ex, () -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"error\":\"Metodo no permitido\"}");
                return;
            }
            Map<String, String> form = parseFormBody(ex);
            String tipoRaw = form.get("tipo");
            TipoIncidencia tipo = (tipoRaw != null && !tipoRaw.isBlank())
                    ? TipoIncidencia.valueOf(tipoRaw.trim().toUpperCase())
                    : null;
            String puntRaw = form.get("puntuacion");
            Integer puntuacion = (puntRaw != null && !puntRaw.isBlank()) ? Integer.valueOf(puntRaw.trim()) : null;
            IncidenciaDTO dto = new IncidenciaDTO(
                    null,
                    req(form, "pacienteId", "PAC-1"),
                    req(form, "citaId", "CITA-DEMO-1"),
                    tipo,
                    req(form, "descripcion", "Valoracion desde Portal Web"),
                    puntuacion,
                    null);
            IncidenciaDTO guardada = gateway.reportarIncidenciaOEncuesta(dto);
            enviarJson(ex, 201, jsonObj(incidenciaAMap(guardada)));
        }));

        server.createContext("/api/auditoria", ex -> ejecutarSeguro(ex, () -> {
            exigirRolWeb(ex, RolUsuario.ADMIN_SISTEMA, RolUsuario.MEDICO);
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String pac = q.get("pacienteId");
            List<AuditoriaAccesoDTO> trazas = gateway.consultarAuditorias(null, null,
                    (pac != null && !pac.isBlank()) ? pac : null);
            enviarJson(ex, 200, jsonArr(trazas.stream().map(SescamWebPortalServer::auditoriaAMap).toList()));
        }));

        server.createContext("/api/cuadro-mando", ex -> ejecutarSeguro(ex, () -> {
            exigirRolWeb(ex, RolUsuario.ADMIN_SISTEMA, RolUsuario.MEDICO, RolUsuario.ADMINISTRATIVO_ADMISION);
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            enviarJson(ex, 200, jsonObj(gateway.obtenerCuadroMando(q.getOrDefault("usuarioId", "ADMIN-1"))));
        }));
    }

    @FunctionalInterface
    private interface HandlerAction {
        void run() throws Exception;
    }

    private static void ejecutarSeguro(HttpExchange ex, HandlerAction action) throws IOException {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            enviarJson(ex, 400, jsonObj(Map.of("error", e.getMessage() != null ? e.getMessage() : "Peticion invalida")));
        } catch (SecurityException e) {
            enviarJson(ex, 403, jsonObj(Map.of("error", e.getMessage() != null ? e.getMessage() : "Acceso denegado")));
        } catch (Exception e) {
            enviarJson(ex, 500, jsonObj(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error interno")));
        }
    }

    private static Map<String, Object> pacienteAMap(PacienteDTO p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("cip", p.getCip());
        m.put("nombre", p.getNombre());
        m.put("apellidos", p.getApellidos());
        m.put("fechaNacimiento", String.valueOf(p.getFechaNacimiento()));
        m.put("activo", p.isActivo());
        return m;
    }

    private static Map<String, Object> pruebaAMap(PruebaCatalogoDTO p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("codigo", p.getCodigo());
        m.put("nombre", p.getNombre());
        m.put("modalidad", String.valueOf(p.getModalidad()));
        m.put("duracionMinutos", p.getDuracionEstimadaMinutos());
        m.put("requiereContraste", p.isRequiereContraste());
        m.put("requiereConsentimiento", p.isRequiereConsentimientoInformado());
        m.put("preparacion", p.getInstruccionesPreparacion());
        m.put("admiteSeguimiento", p.isAdmiteSeguimientoPeriodico());
        return m;
    }

    private static Map<String, Object> consentimientoAMap(ConsentimientoDTO c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("pacienteId", c.getPacienteId());
        m.put("tipoPruebaId", c.getTipoPruebaId());
        m.put("firmado", c.isFirmado());
        m.put("checklist", c.isChecklistSeguridadCompletado());
        m.put("alergia", c.isAlergiaContrasteYodado());
        m.put("marcapasos", c.isPortaMarcapasosOImplanteMetalico());
        m.put("filtradoGlomerular", c.getValorFiltradoGlomerular());
        m.put("fechaFirma", String.valueOf(c.getFechaFirma()));
        return m;
    }

    private static Map<String, Object> solicitudAMap(SolicitudPruebaDTO s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("pacienteId", s.getPacienteId());
        m.put("medicoId", s.getMedicoPrescriptorId());
        m.put("tipoPruebaId", s.getTipoPruebaId());
        m.put("prioridad", String.valueOf(s.getPrioridad()));
        m.put("estado", String.valueOf(s.getEstado()));
        m.put("indicacion", s.getIndicacionClinica());
        m.put("justificacion", s.getJustificacionDiagnostica());
        return m;
    }

    private static Map<String, Object> turnoAMap(TurnoAgendaDTO t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idTurno", t.idTurno());
        m.put("horaInicio", String.valueOf(t.horaInicio()));
        m.put("horaFin", String.valueOf(t.horaFin()));
        m.put("estado", String.valueOf(t.estado()));
        m.put("idCita", t.idCita());
        return m;
    }

    private static Map<String, Object> entradaAMap(EntradaListaEsperaDTO e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idSolicitud", e.idSolicitud());
        m.put("pacienteId", e.pacienteId());
        m.put("prioridad", String.valueOf(e.prioridad()));
        m.put("estado", String.valueOf(e.estado()));
        return m;
    }

    private static Map<String, Object> citaAMap(CitaDTO c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("solicitudId", c.getSolicitudId());
        m.put("pacienteId", c.getPacienteId());
        m.put("tipoPruebaId", c.getTipoPruebaId());
        m.put("salaId", c.getSalaId());
        m.put("duracionMinutos", c.getDuracionMinutos());
        m.put("fechaHora", String.valueOf(c.getFechaHora()));
        m.put("estado", String.valueOf(c.getEstado()));
        return m;
    }

    private static Map<String, Object> informeAMap(InformeRadiologicoDTO i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("pacienteId", i.getPacienteId());
        m.put("radiologoId", i.getMedicoRadiologoId());
        m.put("studyInstanceUID", i.getStudyInstanceUID());
        m.put("hallazgos", i.getHallazgos());
        m.put("conclusion", i.getConclusionDiagnostica());
        m.put("hallazgoCritico", i.isHallazgoCritico());
        m.put("estado", String.valueOf(i.getEstado()));
        m.put("fechaFirma", String.valueOf(i.getFechaFirma()));
        m.put("firmaHash", i.getFirmaDigitalHash());
        return m;
    }

    private static Map<String, Object> notifAMap(NotificacionDTO n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("destinatarioId", n.getDestinatarioId());
        m.put("tipo", String.valueOf(n.getTipo()));
        m.put("titulo", n.getTitulo());
        m.put("mensaje", n.getMensaje());
        m.put("referencia", n.getReferenciaEntidadId());
        m.put("leida", n.isLeida());
        return m;
    }

    private static Map<String, Object> incidenciaAMap(IncidenciaDTO inc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", inc.getId());
        m.put("pacienteId", inc.getPacienteId());
        m.put("citaId", inc.getCitaId());
        m.put("tipo", String.valueOf(inc.getTipo()));
        m.put("descripcion", inc.getDescripcion());
        m.put("puntuacion", inc.getPuntuacionSatisfaccion());
        return m;
    }

    private static Map<String, Object> auditoriaAMap(AuditoriaAccesoDTO a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("usuarioId", a.getUsuarioId());
        m.put("pacienteId", a.getPacienteIdAfectado());
        m.put("accion", a.getAccion());
        m.put("recurso", a.getRecursoAccedido());
        m.put("timestamp", String.valueOf(a.getTimestamp()));
        return m;
    }

    private static String req(Map<String, String> map, String key, String fallback) {
        String v = map.get(key);
        return (v != null && !v.isBlank()) ? v.trim() : fallback;
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static Map<String, String> parseFormBody(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    /**
     * Aplica restricción de perfil simulado en la interfaz web mediante {@code X-Portal-Rol}.
     * No sustituye una autenticación SSO ni bloquea llamadas sin cabecera (p. ej. modo CLI o tests E2E heredados).
     */
    private static void exigirRolWeb(HttpExchange ex, RolUsuario... permitidos) {
        String rawRol = ex.getRequestHeaders().getFirst("X-Portal-Rol");
        if (rawRol == null || rawRol.isBlank()) {
            return;
        }
        RolUsuario actual = RolUsuario.valueOf(rawRol.trim().toUpperCase());
        for (RolUsuario p : permitidos) {
            if (p == actual) {
                return;
            }
        }
        throw new SecurityException("Perfil [" + actual.name() + "] no autorizado para esta operación");
    }

    private static void servirRecursoClasspath(HttpExchange ex, String resourcePath, String contentType) throws IOException {
        try (InputStream in = SescamWebPortalServer.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                enviarJson(ex, 404, "{\"error\":\"Recurso no disponible\"}");
                return;
            }
            enviarRespuesta(ex, 200, contentType, in.readAllBytes());
        }
    }

    private static void enviarJson(HttpExchange ex, int status, String json) throws IOException {
        enviarRespuesta(ex, status, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviarRespuesta(HttpExchange ex, int status, String contentType, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String jsonObj(Map<?, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(escapeJson(String.valueOf(entry.getKey()))).append("\":");
            sb.append(jsonVal(entry.getValue()));
        }
        return sb.append('}').toString();
    }

    private static String jsonArr(List<?> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(jsonVal(items.get(i)));
        }
        return sb.append(']').toString();
    }

    private static String jsonVal(Object val) {
        if (val == null) return "null";
        if (val instanceof Number || val instanceof Boolean) return val.toString();
        if (val instanceof Map<?, ?> m) return jsonObj(m);
        if (val instanceof List<?> l) return jsonArr(l);
        return "\"" + escapeJson(String.valueOf(val)) + "\"";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
