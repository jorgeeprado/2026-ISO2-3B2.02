package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria thread-safe del repositorio de autorización de roles
 * para operaciones administrativas de integración (RNF-05 / RN-05).
 */
public class AutorizacionIntegracionRepositoryInMemory implements IAutorizacionIntegracionRepository {

    private final Map<String, RolUsuario> rolesPorUsuario = new ConcurrentHashMap<>();

    @Override
    public void asignarRolUsuario(String usuarioId, RolUsuario rol) {
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new IllegalArgumentException("El identificador de usuario es obligatorio");
        }
        if (rol == null) {
            throw new IllegalArgumentException("El rol de usuario no puede ser nulo");
        }
        rolesPorUsuario.put(usuarioId.trim(), rol);
    }

    @Override
    public Optional<RolUsuario> obtenerRolUsuario(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(rolesPorUsuario.get(usuarioId.trim()));
    }

    @Override
    public void limpiar() {
        rolesPorUsuario.clear();
    }
}
