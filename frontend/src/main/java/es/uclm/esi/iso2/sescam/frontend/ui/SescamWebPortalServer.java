package es.uclm.esi.iso2.sescam.frontend.ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import es.uclm.esi.iso2.sescam.common.dto.AuditoriaAccesoDTO;
import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.EntradaListaEsperaDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.dto.TurnoAgendaDTO;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import es.uclm.esi.iso2.sescam.frontend.client.SescamBackendGateway;

import java.io.IOException;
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
 */
public class SescamWebPortalServer implements AutoCloseable {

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
            enviarHtml(ex, 200, construirHtmlPortal());
        });

        server.createContext("/api/health", ex ->
                enviarJson(ex, 200, "{\"status\":\"UP\",\"servicio\":\"SESCAM Portal Radiodiagnostico\"}"));

        server.createContext("/api/menu", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            RolUsuario rol = RolUsuario.valueOf(q.getOrDefault("rol", "PACIENTE").toUpperCase());
            List<String> menu = clientView.obtenerOpcionesMenuPorRol(rol);
            enviarJson(ex, 200, jsonObj(Map.of("rol", rol.name(), "opciones", menu)));
        }));

        server.createContext("/api/catalogo", ex -> ejecutarSeguro(ex, () -> {
            List<Map<String, Object>> lista = gateway.obtenerCatalogoActivo().stream()
                    .map(SescamWebPortalServer::pruebaAMap)
                    .toList();
            enviarJson(ex, 200, jsonArr(lista));
        }));

        server.createContext("/api/prescripciones", ex -> ejecutarSeguro(ex, () -> {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                Map<String, String> form = parseFormBody(ex);
                SolicitudPruebaDTO sol = new SolicitudPruebaDTO();
                sol.setPacienteId(req(form, "pacienteId", "PAC-1"));
                sol.setMedicoPrescriptorId(req(form, "medicoId", "MED-1"));
                sol.setTipoPruebaId(req(form, "tipoPruebaId", "TAC-CRANEO"));
                sol.setPrioridad(Prioridad.valueOf(req(form, "prioridad", "PREFERENTE").toUpperCase()));
                sol.setIndicacionClinica(req(form, "indicacion", "Sospecha clinica"));
                sol.setJustificacionDiagnostica(req(form, "justificacion", "Valoracion radiologica"));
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
            Map<String, String> form = parseFormBody(ex);
            CitaDTO cita = gateway.asignarCitaAdministrativa(
                    req(form, "solicitudId", ""),
                    req(form, "turnoId", ""),
                    form.getOrDefault("motivo", ""));
            enviarJson(ex, 201, jsonObj(citaAMap(cita)));
        }));

        server.createContext("/api/informes/firmar", ex -> ejecutarSeguro(ex, () -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                enviarJson(ex, 405, "{\"error\":\"Metodo no permitido\"}");
                return;
            }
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

        server.createContext("/api/auditoria", ex -> ejecutarSeguro(ex, () -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String pac = q.get("pacienteId");
            List<AuditoriaAccesoDTO> trazas = gateway.consultarAuditorias(null, null,
                    (pac != null && !pac.isBlank()) ? pac : null);
            enviarJson(ex, 200, jsonArr(trazas.stream().map(SescamWebPortalServer::auditoriaAMap).toList()));
        }));

        server.createContext("/api/cuadro-mando", ex -> ejecutarSeguro(ex, () -> {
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

    private static Map<String, Object> pruebaAMap(PruebaCatalogoDTO p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("codigo", p.getCodigo());
        m.put("nombre", p.getNombre());
        m.put("modalidad", String.valueOf(p.getModalidad()));
        m.put("duracionMinutos", p.getDuracionEstimadaMinutos());
        m.put("requiereContraste", p.isRequiereContraste());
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
        m.put("fechaHora", String.valueOf(c.getFechaHora()));
        m.put("estado", String.valueOf(c.getEstado()));
        return m;
    }

    private static Map<String, Object> informeAMap(InformeRadiologicoDTO i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("pacienteId", i.getPacienteId());
        m.put("studyInstanceUID", i.getStudyInstanceUID());
        m.put("hallazgos", i.getHallazgos());
        m.put("hallazgoCritico", i.isHallazgoCritico());
        m.put("estado", String.valueOf(i.getEstado()));
        return m;
    }

    private static Map<String, Object> notifAMap(NotificacionDTO n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("destinatarioId", n.getDestinatarioId());
        m.put("tipo", String.valueOf(n.getTipo()));
        m.put("titulo", n.getTitulo());
        m.put("mensaje", n.getMensaje());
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

    private static void enviarHtml(HttpExchange ex, int status, String html) throws IOException {
        enviarRespuesta(ex, status, "text/html; charset=UTF-8", html.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviarJson(HttpExchange ex, int status, String json) throws IOException {
        enviarRespuesta(ex, status, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviarRespuesta(HttpExchange ex, int status, String contentType, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", contentType);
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

    private static String construirHtmlPortal() {
        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>SESCAM · Portal Radiodiagnóstico e Imagen Médica</title>
                  <style>
                    body { font-family: system-ui, sans-serif; margin: 0; background: #f4f7fb; color: #1f2937; }
                    header { background: #0b4f6c; color: #fff; padding: 16px 24px; display: flex; justify-content: space-between; align-items: center; }
                    main { max-width: 1120px; margin: 24px auto; padding: 0 16px; display: grid; gap: 16px; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); }
                    section { background: #fff; border-radius: 10px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
                    h2 { margin-top: 0; font-size: 1.05rem; color: #0b4f6c; border-bottom: 1px solid #e5e7eb; padding-bottom: 8px; }
                    button, select, input { padding: 8px 10px; border-radius: 6px; border: 1px solid #cbd5e1; margin: 4px 0; }
                    button { background: #0b4f6c; color: #fff; border: none; cursor: pointer; font-weight: 600; }
                    button:hover { background: #093d54; }
                    pre { background: #0f172a; color: #e2e8f0; padding: 12px; border-radius: 8px; overflow-x: auto; max-height: 220px; font-size: 0.8rem; }
                  </style>
                </head>
                <body>
                  <header>
                    <div><strong>SESCAM · Radiodiagnóstico e Imagen Médica</strong><br><small>Grupo 3B2.02 · Arquitectura Cliente-Servidor (RNF-11)</small></div>
                    <div>
                      <label for="rol">Perfil:</label>
                      <select id="rol" onchange="cargarMenu()">
                        <option value="PACIENTE">PACIENTE</option>
                        <option value="MEDICO">MEDICO</option>
                        <option value="ADMINISTRATIVO_ADMISION">ADMINISTRATIVO_ADMISION</option>
                        <option value="ADMIN_SISTEMA">ADMIN_SISTEMA</option>
                      </select>
                    </div>
                  </header>
                  <main>
                    <section>
                      <h2>Menú Activo y Catálogo (CU-17 / CU-18)</h2>
                      <div id="menu"></div>
                      <button onclick="cargar('/api/catalogo','out-catalogo')">Ver Catálogo de Pruebas</button>
                      <pre id="out-catalogo">Pulsa para consultar el catálogo...</pre>
                    </section>
                    <section>
                      <h2>Prescribir Prueba y Lista de Espera (CU-06 / CU-15)</h2>
                      <input id="pacId" value="PAC-1" placeholder="ID Paciente">
                      <select id="prio"><option>URGENTE</option><option>PREFERENTE</option><option>ORDINARIO</option></select>
                      <button onclick="prescribir()">Prescribir TAC Cráneo</button>
                      <button onclick="cargar('/api/lista-espera?tipoPruebaId=TAC-CRANEO','out-espera')">Ver Lista Espera</button>
                      <pre id="out-espera">Sin operaciones...</pre>
                    </section>
                    <section>
                      <h2>Agendas, Citas e Informes DICOM (CU-14 / CU-09 / CU-24)</h2>
                      <button onclick="cargar('/api/agendas?tipo=SALA&recursoId=SALA-TAC-1','out-clinica')">Turnos SALA-TAC-1</button>
                      <button onclick="firmarCritico()">Firmar Informe Crítico (CU-09 + CU-24)</button>
                      <button onclick="cargar('/api/historial?pacienteId=PAC-1','out-clinica')">Historial PAC-1 (CU-03)</button>
                      <pre id="out-clinica">Sin consultas...</pre>
                    </section>
                    <section>
                      <h2>Alertas, Auditoría RN-07 y Cuadro de Mando (CU-19 / CU-21)</h2>
                      <button onclick="cargar('/api/notificaciones?usuarioId=MED-1','out-gob')">Alertas MED-1</button>
                      <button onclick="cargar('/api/auditoria','out-gob')">Log Auditoría (RN-07)</button>
                      <button onclick="cargar('/api/cuadro-mando','out-gob')">Cuadro de Mando (CU-21)</button>
                      <pre id="out-gob">Listo para auditar...</pre>
                    </section>
                  </main>
                  <script>
                    async function cargar(url, target) {
                      const r = await fetch(url); const t = await r.text();
                      document.getElementById(target).textContent = JSON.stringify(JSON.parse(t), null, 2);
                    }
                    async function cargarMenu() {
                      const rol = document.getElementById('rol').value;
                      const r = await fetch('/api/menu?rol=' + encodeURIComponent(rol));
                      const data = await r.json();
                      document.getElementById('menu').innerHTML = '<ul>' + data.opciones.map(o => '<li>' + o + '</li>').join('') + '</ul>';
                    }
                    async function prescribir() {
                      const body = new URLSearchParams({ pacienteId: document.getElementById('pacId').value, medicoId: 'MED-1', tipoPruebaId: 'TAC-CRANEO', prioridad: document.getElementById('prio').value });
                      const r = await fetch('/api/prescripciones', { method: 'POST', body });
                      document.getElementById('out-espera').textContent = JSON.stringify(await r.json(), null, 2);
                    }
                    async function firmarCritico() {
                      const body = new URLSearchParams({ pacienteId: 'PAC-1', medicoPrescriptorId: 'MED-1', radiologoId: 'RAD-1', studyInstanceUID: '1.2.840.10008.DEMO.1', hallazgos: 'Hemorragia subdural aguda', critico: 'true' });
                      const r = await fetch('/api/informes/firmar', { method: 'POST', body });
                      document.getElementById('out-clinica').textContent = JSON.stringify(await r.json(), null, 2);
                    }
                    cargarMenu();
                  </script>
                </body>
                </html>
                """;
    }
}
