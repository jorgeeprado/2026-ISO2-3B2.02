package es.uclm.esi.iso2.sescam.prescripcion.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IPrescripcionService;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.IPrescripcionAutorizadaService;
import java.util.List;
import java.util.Objects;

/**
 * Controlador de presentación para prescripciones y seguimientos diagnósticos (CU-05, CU-06 y CU-07).
 *
 * <p>Las operaciones que reciben {@code usuarioId} aplican RBAC y auditoría (D-054) y solo están
 * disponibles si el controlador se construye con un {@link IPrescripcionAutorizadaService}.</p>
 */
public class PrescripcionController {

    private final IPrescripcionService prescripcionService;
    private final IPrescripcionAutorizadaService prescripcionAutorizada;

    public PrescripcionController(IPrescripcionService prescripcionService) {
        this.prescripcionService = Objects.requireNonNull(prescripcionService,
                "El servicio de prescripcion no puede ser nulo");
        this.prescripcionAutorizada = null;
    }

    public PrescripcionController(IPrescripcionAutorizadaService prescripcionAutorizada) {
        this.prescripcionAutorizada = Objects.requireNonNull(prescripcionAutorizada,
                "El servicio de prescripcion no puede ser nulo");
        this.prescripcionService = prescripcionAutorizada;
    }

    // --- Operaciones autorizadas y auditadas (RNF-05 / RNF-06 / RN-07) ---

    public SolicitudPruebaDTO prescribirPrueba(String usuarioId, SolicitudPruebaDTO solicitud) {
        return autorizada().prescribirPrueba(usuarioId, solicitud);
    }

    public SolicitudPruebaDTO prescribirSeguimientoPeriodico(String usuarioId, SolicitudPruebaDTO solicitud,
                                                             int mesesPeriodicidad) {
        return autorizada().prescribirSeguimientoPeriodico(usuarioId, solicitud, mesesPeriodicidad);
    }

    public List<SolicitudPruebaDTO> consultarSeguimientoPaciente(String usuarioId, String pacienteId) {
        return autorizada().consultarSeguimientoPaciente(usuarioId, pacienteId);
    }

    // --- Operaciones del contrato común IPrescripcionService ---

    public SolicitudPruebaDTO prescribirPrueba(SolicitudPruebaDTO solicitud) {
        return prescripcionService.prescribirPrueba(solicitud);
    }

    public SolicitudPruebaDTO prescribirSeguimientoPeriodico(SolicitudPruebaDTO solicitud, int mesesPeriodicidad) {
        return prescripcionService.prescribirSeguimientoPeriodico(solicitud, mesesPeriodicidad);
    }

    public SolicitudPruebaDTO consultarSolicitud(String solicitudId) {
        return prescripcionService.consultarSolicitud(solicitudId);
    }

    public List<SolicitudPruebaDTO> listarSolicitudesPorPaciente(String pacienteId) {
        return prescripcionService.listarSolicitudesPorPaciente(pacienteId);
    }

    public List<SolicitudPruebaDTO> listarSolicitudesPorMedico(String medicoId) {
        return prescripcionService.listarSolicitudesPorMedico(medicoId);
    }

    public SolicitudPruebaDTO autogenerarSiguienteCicloSeguimiento(String solicitudOriginalId) {
        return prescripcionService.autogenerarSiguienteCicloSeguimiento(solicitudOriginalId);
    }

    private IPrescripcionAutorizadaService autorizada() {
        if (prescripcionAutorizada == null) {
            throw new IllegalStateException("El controlador no tiene configurado el control de acceso (RNF-05)");
        }
        return prescripcionAutorizada;
    }
}
