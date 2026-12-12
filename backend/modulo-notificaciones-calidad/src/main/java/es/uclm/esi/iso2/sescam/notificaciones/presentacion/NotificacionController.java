package es.uclm.esi.iso2.sescam.notificaciones.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.FiltroNotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.ControlAccesoNotificaciones;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.IGestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionNoEncontradaException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    /** Identificador del usuario ya autenticado, propagado por la capa de acceso (D-042). */
    static final String CABECERA_USUARIO = "X-Usuario-Id";

    static final int TAMANO_PAGINA_POR_DEFECTO = 20;
    static final int TAMANO_PAGINA_MAXIMO = 100;

    private final INotificacionesCalidadService service;
    private final IGestionIncidenciasService incidencias;
    private final ControlAccesoNotificaciones acceso;

    public NotificacionController(INotificacionesCalidadService service) {
        this.service = Objects.requireNonNull(service, "El servicio de notificaciones no puede ser nulo");
        this.incidencias = null;
        this.acceso = new ControlAccesoNotificaciones(null);
    }

    public NotificacionController(
            INotificacionesCalidadService service, IGestionIncidenciasService incidencias) {
        this(service, incidencias, (IUsuariosSeguridadService) null);
    }

    @Autowired
    public NotificacionController(
            INotificacionesCalidadService service,
            IGestionIncidenciasService incidencias,
            ObjectProvider<IUsuariosSeguridadService> seguridad) {
        this(service, incidencias, seguridad.getIfAvailable());
    }

    /**
     * @param seguridad puerto RBAC del Módulo 5; si es {@code null} no se pueden emitir alertas por la API
     */
    public NotificacionController(
            INotificacionesCalidadService service,
            IGestionIncidenciasService incidencias,
            IUsuariosSeguridadService seguridad) {
        this.service = Objects.requireNonNull(service, "El servicio de notificaciones no puede ser nulo");
        this.incidencias = Objects.requireNonNull(incidencias, "La gestión de incidencias no puede ser nula");
        this.acceso = new ControlAccesoNotificaciones(seguridad);
    }

    /**
     * CU-04: registra una incidencia asistencial o una encuesta de satisfacción.
     */
    @PostMapping("/incidencias")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaDTO registrarIncidenciaOEncuesta(
            @RequestHeader(name = CABECERA_USUARIO, required = false) String usuarioId,
            @RequestBody IncidenciaDTO incidencia,
            HttpServletRequest peticion) {
        return gestionIncidencias().registrar(incidencia, usuarioId, peticion.getRemoteAddr());
    }

    /**
     * CU-04: consulta las incidencias y encuestas de un paciente.
     */
    @GetMapping("/incidencias")
    public List<IncidenciaDTO> consultarIncidencias(
            @RequestHeader(name = CABECERA_USUARIO, required = false) String usuarioId,
            @RequestParam("pacienteId") String pacienteId,
            HttpServletRequest peticion) {
        return gestionIncidencias().consultarPorPaciente(pacienteId, usuarioId, peticion.getRemoteAddr());
    }

    private IGestionIncidenciasService gestionIncidencias() {
        if (incidencias == null) {
            throw new IllegalStateException("La gestión de incidencias y encuestas no está configurada");
        }
        return incidencias;
    }

    public NotificacionDTO enviarRecordatorioCita(String citaId, String pacienteId) {
        return service.enviarRecordatorioCita(citaId, pacienteId);
    }

    public NotificacionDTO notificarInformeDisponible(String pacienteId, String informeId) {
        return service.notificarInformeDisponible(pacienteId, informeId);
    }

    /**
     * CU-24: alerta prioritaria al prescriptor por hallazgo radiológico crítico (RN-06).
     */
    @PostMapping("/alertas-hallazgo-critico")
    @ResponseStatus(HttpStatus.CREATED)
    public NotificacionDTO emitirAlertaHallazgoCritico(
            @RequestHeader(name = CABECERA_USUARIO, required = false) String usuarioSolicitanteId,
            @RequestBody AlertaHallazgoCriticoRequest peticion) {
        acceso.exigirEmisionDeAlertas(usuarioSolicitanteId);
        if (peticion == null) {
            throw new IllegalArgumentException("La petición de alerta es obligatoria");
        }
        return service.emitirAlertaHallazgoCritico(
                peticion.medicoPrescriptorId(), peticion.informeId(), peticion.detalleAlerta());
    }

    public List<NotificacionDTO> consultarNotificaciones(String usuarioId) {
        return service.consultarNotificaciones(usuarioId);
    }

    /**
     * CU-02.2 con paginación opcional (D-043). Sin {@code pagina} ni {@code tamano} devuelve la lista completa.
     */
    @GetMapping
    public List<NotificacionDTO> consultarNotificacionesPaginadas(
            @RequestHeader(name = CABECERA_USUARIO, required = false) String usuarioSolicitanteId,
            @RequestParam("usuarioId") String usuarioId,
            @RequestParam(name = "leida", required = false) Boolean leida,
            @RequestParam(name = "fechaDesde", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDesde,
            @RequestParam(name = "fechaHasta", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHasta,
            @RequestParam(name = "pagina", required = false) Integer pagina,
            @RequestParam(name = "tamano", required = false) Integer tamano) {
        acceso.exigirBuzonPropio(usuarioSolicitanteId, usuarioId);
        if (pagina == null && tamano == null) {
            return consultarNotificacionesPorUsuario(usuarioId, leida, fechaDesde, fechaHasta);
        }
        int numero = pagina == null ? 0 : pagina;
        int limite = tamano == null ? TAMANO_PAGINA_POR_DEFECTO : tamano;
        if (numero < 0 || limite < 1 || limite > TAMANO_PAGINA_MAXIMO) {
            throw new IllegalArgumentException(
                    "pagina debe ser 0 o mayor y tamano debe estar entre 1 y " + TAMANO_PAGINA_MAXIMO);
        }
        return consultarNotificacionesPorUsuario(usuarioId, leida, fechaDesde, fechaHasta).stream()
                .skip((long) numero * limite)
                .limit(limite)
                .toList();
    }

    public List<NotificacionDTO> consultarNotificacionesPorUsuario(
            String usuarioId, Boolean leida, LocalDateTime fechaDesde, LocalDateTime fechaHasta) {
        return service.consultarNotificacionesPorUsuario(
                new FiltroNotificacionDTO(usuarioId, leida, fechaDesde, fechaHasta));
    }

    /**
     * CU-02.2: solo el destinatario marca su notificación. Una ajena responde igual que una inexistente,
     * para no revelar que existe.
     */
    @PutMapping("/{notificacionId}/leida")
    public NotificacionDTO marcarComoLeida(
            @RequestHeader(name = CABECERA_USUARIO, required = false) String usuarioSolicitanteId,
            @PathVariable("notificacionId") Long notificacionId) {
        String solicitante = acceso.identificar(usuarioSolicitanteId);
        boolean propia = service.consultarNotificaciones(solicitante).stream()
                .anyMatch(n -> Objects.equals(n.getNotificacionId(), notificacionId));
        if (!propia) {
            throw new NotificacionNoEncontradaException(notificacionId);
        }
        return service.marcarComoLeida(notificacionId);
    }
}
