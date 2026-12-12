package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;

/**
 * RBAC de la API de notificaciones (CU-02.2 y CU-24, RNF-05).
 *
 * <p>El contrato común {@code INotificacionesCalidadService} no identifica al solicitante, así que la
 * comprobación se hace en la frontera REST, igual que en CU-04 (D-042). Si no se puede comprobar un permiso,
 * la operación se rechaza.</p>
 */
public class ControlAccesoNotificaciones {

    static final String PERMISO_EMITIR_ALERTA = "EMITIR_ALERTA_CRITICA";

    private static final String SIN_COMPROBACION =
            "No se ha podido comprobar la autorización. Inténtelo de nuevo más tarde.";

    private final IUsuariosSeguridadService seguridad;

    /** @param seguridad puerto RBAC del Módulo 5; puede ser {@code null} si no está desplegado */
    public ControlAccesoNotificaciones(IUsuariosSeguridadService seguridad) {
        this.seguridad = seguridad;
    }

    /** Devuelve el identificador normalizado del solicitante. */
    public String identificar(String usuarioSolicitanteId) {
        if (usuarioSolicitanteId == null || usuarioSolicitanteId.isBlank()) {
            throw new UsuarioNoIdentificadoException();
        }
        return usuarioSolicitanteId.strip();
    }

    /** Cada usuario consulta solo las notificaciones que ha recibido. */
    public void exigirBuzonPropio(String usuarioSolicitanteId, String destinatarioId) {
        if (!identificar(usuarioSolicitanteId).equals(destinatarioId)) {
            throw new AccesoDenegadoException("Solo puede consultar sus propias notificaciones");
        }
    }

    /** CU-24: solo quien tiene el permiso puede emitir una alerta clínica. */
    public void exigirEmisionDeAlertas(String usuarioSolicitanteId) {
        String solicitante = identificar(usuarioSolicitanteId);
        if (seguridad == null) {
            throw new ServicioNoDisponibleException(SIN_COMPROBACION);
        }
        boolean autorizado;
        try {
            autorizado = seguridad.verificarPermiso(solicitante, PERMISO_EMITIR_ALERTA);
        } catch (RuntimeException error) {
            throw new ServicioNoDisponibleException(SIN_COMPROBACION, error);
        }
        if (!autorizado) {
            throw new AccesoDenegadoException(
                    "No tiene permiso para realizar esta operación (" + PERMISO_EMITIR_ALERTA + ")");
        }
    }
}
