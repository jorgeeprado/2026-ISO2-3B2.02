package es.uclm.esi.iso2.sescam.usuarios.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.usuarios.dominio.AccesoDenegadoIntegracionException;
import java.util.List;
import java.util.Objects;

/**
 * Controlador de la capa de presentación para la administración, configuración,
 * monitorización (health-check) y sincronización manual de integraciones externas (CU-20 / RF-20).
 * <p>
 * Cumple RNF-05 restringiendo el panel administrativo exclusivamente al rol {@link RolUsuario#ADMIN_SISTEMA}
 * y RNF-09 comunicándose únicamente a través de la interfaz {@link IUsuariosSeguridadService}.
 */
public class IntegracionSistemasController {

    private final IUsuariosSeguridadService usuariosSeguridadService;

    public IntegracionSistemasController(IUsuariosSeguridadService usuariosSeguridadService) {
        this.usuariosSeguridadService = Objects.requireNonNull(
                usuariosSeguridadService, "El servicio de usuarios y seguridad no puede ser nulo");
    }

    /**
     * Crea o actualiza la configuración de conexión hacia un sistema hospitalario externo.
     *
     * @param usuarioActual Usuario autenticado que realiza la acción (debe ser ADMIN_SISTEMA).
     * @param configuracion Parámetros del conector externo.
     * @return Configuración guardada con credenciales enmascaradas.
     */
    public ConfiguracionSistemaExternoDTO configurarSistemaExterno(UsuarioDTO usuarioActual,
                                                                   ConfiguracionSistemaExternoDTO configuracion) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.configurarSistemaExterno(adminId, configuracion);
    }

    /**
     * Consulta la configuración actual de un sistema hospitalario externo.
     *
     * @param usuarioActual Administrador del sistema autenticado.
     * @param sistema       Identificador del sistema externo (SSO, ADMISION, PACS, HCE).
     * @return Configuración registrada.
     */
    public ConfiguracionSistemaExternoDTO consultarConfiguracionSistema(UsuarioDTO usuarioActual, String sistema) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.obtenerConfiguracionSistemaExterno(adminId, sistema);
    }

    /**
     * Lista todas las configuraciones de conectores externos registradas.
     *
     * @param usuarioActual Administrador del sistema autenticado.
     * @return Lista de configuraciones sanitizadas.
     */
    public List<ConfiguracionSistemaExternoDTO> listarConfiguracionesSistemas(UsuarioDTO usuarioActual) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.listarConfiguracionesSistemasExternos(adminId);
    }

    /**
     * Ejecuta una comprobación de salud (health-check) frente a un sistema externo concreto.
     *
     * @param usuarioActual Administrador del sistema autenticado.
     * @param sistema       Sistema externo a comprobar.
     * @return Resultado de disponibilidad, estado y latencia.
     */
    public EstadoIntegracionDTO comprobarSaludSistema(UsuarioDTO usuarioActual, String sistema) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.verificarEstadoSistemaExterno(adminId, sistema);
    }

    /**
     * Ejecuta un panel completo de comprobación de salud sobre todos los conectores externos.
     *
     * @param usuarioActual Administrador del sistema autenticado.
     * @return Lista de estados de conectividad de todos los sistemas configurados.
     */
    public List<EstadoIntegracionDTO> comprobarSaludTodosSistemas(UsuarioDTO usuarioActual) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.verificarEstadoTodosSistemasExternos(adminId);
    }

    /**
     * Lanza manualmente la sincronización de datos demográficos de un paciente contra Admisión/HIS.
     *
     * @param usuarioActual Administrador del sistema autenticado.
     * @param cip           Código de Identificación del Paciente (SESCAM).
     * @return Datos demográficos sincronizados del paciente.
     */
    public PacienteDTO ejecutarSincronizacionManualAdmision(UsuarioDTO usuarioActual, String cip) {
        String adminId = validarAdministradorSistema(usuarioActual);
        return usuariosSeguridadService.sincronizarPacienteDesdeAdmision(adminId, cip);
    }

    /**
     * Autentica a un usuario final frente al SSO corporativo mediante token federado (RNF-04).
     *
     * @param username Nombre de usuario corporativo.
     * @param tokenSso Token OIDC/SAML/JWT proporcionado.
     * @return Identidad del usuario validado.
     */
    public UsuarioDTO autenticarConSsoCorporativo(String username, String tokenSso) {
        return usuariosSeguridadService.autenticarUsuario(username, tokenSso);
    }

    /**
     * Verifica si un usuario dispone de permiso RBAC para ejecutar una acción (contempla RN-05).
     *
     * @param usuarioId       Identificador del usuario.
     * @param accionRequerida Clave de acción solicitada.
     * @return true si está autorizado; false en caso contrario.
     */
    public boolean verificarPermisoUsuario(String usuarioId, String accionRequerida) {
        return usuariosSeguridadService.verificarPermiso(usuarioId, accionRequerida);
    }

    private String validarAdministradorSistema(UsuarioDTO usuarioActual) {
        if (usuarioActual == null || !usuarioActual.isActivo()
                || usuarioActual.getId() == null || usuarioActual.getId().isBlank()) {
            throw new AccesoDenegadoIntegracionException(
                    "RNF-05: Se requiere una sesión activa de administrador del sistema");
        }
        if (usuarioActual.getRol() != RolUsuario.ADMIN_SISTEMA) {
            throw new AccesoDenegadoIntegracionException(
                    "RNF-05: Acceso restringido exclusivamente al rol ADMIN_SISTEMA");
        }
        return usuarioActual.getId().trim();
    }
}
