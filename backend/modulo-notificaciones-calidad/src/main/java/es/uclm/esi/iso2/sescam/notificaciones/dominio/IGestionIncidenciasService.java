package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import java.util.List;

/**
 * Operaciones de CU-04 propias del Módulo 4. Complementa al contrato común
 * {@code INotificacionesCalidadService} con las variantes que identifican al solicitante y aplican RBAC,
 * sin modificar {@code modulo-common-interfaces} (D-042).
 */
public interface IGestionIncidenciasService {

    /**
     * Registra una incidencia o encuesta recibida por el contrato común, de un consumidor interno que ya
     * ha autorizado la operación. Valida los datos, comprueba la cita y audita, pero no aplica RBAC.
     *
     * @throws IllegalArgumentException si los datos no son válidos
     * @throws ServicioNoDisponibleException si falla el repositorio o un puerto necesario
     */
    IncidenciaDTO registrar(IncidenciaDTO incidencia);

    /**
     * Registra una incidencia o encuesta en nombre de un usuario, aplicando RBAC (RN-05 / RNF-05).
     *
     * @throws UsuarioNoIdentificadoException si no se identifica al solicitante
     * @throws IllegalArgumentException si los datos no son válidos
     * @throws AccesoDenegadoException si el solicitante no está autorizado
     * @throws ServicioNoDisponibleException si falla el repositorio o un puerto necesario
     */
    IncidenciaDTO registrar(IncidenciaDTO incidencia, String usuarioSolicitanteId, String ipOrigen);

    /**
     * Consulta las incidencias y encuestas de un paciente, de la más antigua a la más reciente.
     *
     * @throws UsuarioNoIdentificadoException si no se identifica al solicitante
     * @throws IllegalArgumentException si falta el paciente
     * @throws AccesoDenegadoException si el solicitante no está autorizado
     * @throws ServicioNoDisponibleException si falla el repositorio o un puerto necesario
     */
    List<IncidenciaDTO> consultarPorPaciente(String pacienteId, String usuarioSolicitanteId, String ipOrigen);
}
