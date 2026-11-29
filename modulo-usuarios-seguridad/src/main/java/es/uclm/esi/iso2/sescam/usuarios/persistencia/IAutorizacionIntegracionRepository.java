package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import java.util.Optional;

/**
 * Contrato de persistencia para la resolución de roles de usuarios en la capa
 * de integración y control de acceso administrativo (RNF-05 / RN-05).
 */
public interface IAutorizacionIntegracionRepository {

    /**
     * Asigna o actualiza el rol asociado a un identificador de usuario.
     *
     * @param usuarioId Identificador único del usuario.
     * @param rol       Rol RBAC asignado.
     */
    void asignarRolUsuario(String usuarioId, RolUsuario rol);

    /**
     * Recupera el rol RBAC asociado a un usuario.
     *
     * @param usuarioId Identificador del usuario.
     * @return Optional con el rol si el usuario está registrado.
     */
    Optional<RolUsuario> obtenerRolUsuario(String usuarioId);

    /**
     * Limpia los roles registrados (útil en pruebas unitarias).
     */
    void limpiar();
}
