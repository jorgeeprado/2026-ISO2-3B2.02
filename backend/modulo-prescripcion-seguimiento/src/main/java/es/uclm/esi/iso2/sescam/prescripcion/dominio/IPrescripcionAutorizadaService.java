package es.uclm.esi.iso2.sescam.prescripcion.dominio;

import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IPrescripcionService;
import java.util.List;

/**
 * Operaciones del Módulo 2 con control de acceso RBAC (RNF-05) y auditoría síncrona (RN-07 / RNF-06).
 *
 * <p>Interfaz interna del módulo: amplía el contrato común {@link IPrescripcionService} sin modificarlo
 * (D-054). Cada operación recibe el identificador del usuario ya autenticado, nunca su rol.</p>
 */
public interface IPrescripcionAutorizadaService extends IPrescripcionService {

    /**
     * CU-06: prescribe una prueba puntual en nombre del médico autenticado (permiso {@code PRESCRIBIR_PRUEBA}).
     */
    SolicitudPruebaDTO prescribirPrueba(String usuarioId, SolicitudPruebaDTO solicitud);

    /**
     * CU-07: prescribe un seguimiento periódico (permiso {@code PRESCRIBIR_SEGUIMIENTO}, RN-03).
     */
    SolicitudPruebaDTO prescribirSeguimientoPeriodico(String usuarioId, SolicitudPruebaDTO solicitud,
                                                      int mesesPeriodicidad);

    /**
     * CU-05: consulta las prescripciones activas de un paciente. Permitido a quien tenga
     * {@code CONSULTAR_HISTORIAL_CLINICO} o al propio paciente con {@code CONSULTAR_HISTORIAL}.
     */
    List<SolicitudPruebaDTO> consultarSeguimientoPaciente(String usuarioId, String pacienteId);
}
