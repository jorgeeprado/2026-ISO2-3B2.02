package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO / Repositorio para la persistencia de configuraciones de conectividad,
 * estados de salud (health-check) de sistemas externos y caché de filiación sincronizada (CU-20).
 */
public interface IConfiguracionIntegracionRepository {

    /**
     * Guarda o actualiza la configuración de conexión de un sistema externo.
     *
     * @param configuracion DTO de configuración del sistema externo.
     * @return Configuración persistida.
     */
    ConfiguracionSistemaExternoDTO guardarConfiguracion(ConfiguracionSistemaExternoDTO configuracion);

    /**
     * Busca la configuración registrada para un sistema hospitalario externo.
     *
     * @param sistema Clave normalizada del sistema externo (SSO, ADMISION, PACS, HCE).
     * @return Optional con la configuración si existe.
     */
    Optional<ConfiguracionSistemaExternoDTO> buscarConfiguracionPorSistema(String sistema);

    /**
     * Lista todas las configuraciones de sistemas externos registradas.
     *
     * @return Lista inmutable o copia de configuraciones.
     */
    List<ConfiguracionSistemaExternoDTO> listarConfiguraciones();

    /**
     * Registra el último estado de conectividad verificado para un sistema externo.
     *
     * @param estado Resultado de la verificación de conectividad.
     * @return Estado persistido.
     */
    EstadoIntegracionDTO guardarEstadoIntegracion(EstadoIntegracionDTO estado);

    /**
     * Recupera el último estado de conectividad registrado para un sistema externo.
     *
     * @param sistema Clave del sistema externo.
     * @return Optional con el último estado si existe.
     */
    Optional<EstadoIntegracionDTO> buscarUltimoEstadoPorSistema(String sistema);

    /**
     * Lista todos los últimos estados de conectividad registrados.
     *
     * @return Lista de estados por sistema externo.
     */
    List<EstadoIntegracionDTO> listarUltimosEstados();

    /**
     * Almacena o actualiza localmente los datos demográficos sincronizados de un paciente desde Admisión.
     *
     * @param paciente DTO demográfico del paciente sincronizado.
     * @return Paciente almacenado.
     */
    PacienteDTO guardarPacienteSincronizado(PacienteDTO paciente);

    /**
     * Busca un paciente previamente sincronizado por su ID interno o su CIP.
     *
     * @param identificadorOCip ID o CIP del paciente.
     * @return Optional con el paciente si consta en repositorio local.
     */
    Optional<PacienteDTO> buscarPacienteSincronizado(String identificadorOCip);

    /**
     * Limpia las estructuras almacenadas (útil para aislamiento entre pruebas).
     */
    void limpiar();
}
