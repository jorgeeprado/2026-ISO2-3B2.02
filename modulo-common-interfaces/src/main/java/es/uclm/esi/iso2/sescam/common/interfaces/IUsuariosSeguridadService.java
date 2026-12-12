package es.uclm.esi.iso2.sescam.common.interfaces;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import java.util.List;

/**
 * Contrato de servicios de usuarios, seguridad RBAC y filiación del Módulo 5 (modulo-usuarios-seguridad).
 * Responsable: Carlos de la Dueña Marques.
 * Casos de uso: CU-12, CU-18, CU-20.
 */
public interface IUsuariosSeguridadService {

    /**
     * Autentica a un usuario federado mediante SSO corporativo (CU-18 / CU-20 / RNF-04).
     */
    UsuarioDTO autenticarUsuario(String username, String tokenSso);

    /**
     * Da de alta a un paciente en el sistema (CU-12 / RF-12).
     */
    PacienteDTO darAltaPaciente(PacienteDTO paciente);

    /**
     * Modifica los datos demográficos o de contacto de un paciente (CU-12 / RF-12).
     */
    PacienteDTO modificarPaciente(PacienteDTO paciente);

    /**
     * Ejecuta la baja lógica de un paciente para preservar integridad referencial (CU-12 / RN-08).
     */
    boolean darBajaLogicaPaciente(String pacienteId);

    /**
     * Obtiene el expediente demográfico de un paciente por su ID o CIP.
     */
    PacienteDTO obtenerPaciente(String pacienteId);

    /**
     * Verifica los permisos de acceso según la matriz RBAC considerando la herencia funcional del médico (RN-05).
     */
    boolean verificarPermiso(String usuarioId, String accionRequerida);

    /**
     * Configura o actualiza los parámetros de conexión hacia un sistema hospitalario externo (CU-20 / RF-20).
     * Operación restringida a administradores del sistema (RNF-05).
     */
    default ConfiguracionSistemaExternoDTO configurarSistemaExterno(String administradorId,
                                                                    ConfiguracionSistemaExternoDTO configuracion) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }

    /**
     * Consulta la configuración registrada para un sistema hospitalario externo (CU-20 / RF-20).
     * Operación restringida a administradores del sistema (RNF-05).
     */
    default ConfiguracionSistemaExternoDTO obtenerConfiguracionSistemaExterno(String administradorId, String sistema) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }

    /**
     * Lista todas las configuraciones de sistemas hospitalarios externos (CU-20 / RF-20).
     * Operación restringida a administradores del sistema (RNF-05).
     */
    default List<ConfiguracionSistemaExternoDTO> listarConfiguracionesSistemasExternos(String administradorId) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }

    /**
     * Comprueba el estado de conectividad y latencia (health-check) frente a un sistema externo (CU-20 / RF-20).
     * Operación restringida a administradores del sistema (RNF-05).
     */
    default EstadoIntegracionDTO verificarEstadoSistemaExterno(String administradorId, String sistema) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }

    /**
     * Comprueba el estado de conectividad (health-check) de todos los sistemas externos configurados (CU-20 / RF-20).
     * Operación restringida a administradores del sistema (RNF-05).
     */
    default List<EstadoIntegracionDTO> verificarEstadoTodosSistemasExternos(String administradorId) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }

    /**
     * Sincroniza datos demográficos de un paciente desde el censo maestro de Admisión/HIS (CU-20 / RF-20).
     */
    default PacienteDTO sincronizarPacienteDesdeAdmision(String usuarioSolicitanteId, String cip) {
        throw new UnsupportedOperationException("Operación CU-20 no implementada en este servicio.");
    }
}

