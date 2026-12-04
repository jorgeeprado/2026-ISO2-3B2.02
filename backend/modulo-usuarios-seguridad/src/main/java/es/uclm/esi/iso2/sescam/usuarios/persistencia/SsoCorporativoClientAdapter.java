package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.ports.ISsoClient;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador simulado hacia el SSO Corporativo del SESCAM (OIDC / SAML 2.0 / JWT).
 * Implementa el puerto {@link ISsoClient} cumpliendo RNF-04 y RNF-09.
 */
public class SsoCorporativoClientAdapter extends AbstractSistemaExternoAdapter implements ISsoClient {

    public static final String HEALTH_CHECK_TOKEN = "HEALTH_CHECK_TOKEN";

    private final Map<String, UsuarioDTO> directorioTokens = new ConcurrentHashMap<>();

    public SsoCorporativoClientAdapter() {
        this(null);
    }

    public SsoCorporativoClientAdapter(IConfiguracionIntegracionRepository configuracionRepository) {
        super("SSO", configuracionRepository);
        precargarTokensBase();
    }

    private void precargarTokensBase() {
        directorioTokens.put(HEALTH_CHECK_TOKEN, new UsuarioDTO(
                "PROBE-SSO", "probe.sso", "Monitor", "SSO SESCAM",
                "sso-monitor@sescam.es", RolUsuario.ADMIN_SISTEMA, true));
        directorioTokens.put("SSO-VALID-ADMIN", new UsuarioDTO(
                "ADMIN-01", "admin.sescam", "Carlos", "de la Dueña",
                "admin@sescam.es", RolUsuario.ADMIN_SISTEMA, true));
        directorioTokens.put("SSO-VALID-MEDICO", new UsuarioDTO(
                "MED-01", "dr.prado", "Jorge", "Prado",
                "jorge.prado@sescam.es", RolUsuario.MEDICO, true));
    }

    public void registrarTokenValido(String token, UsuarioDTO usuario) {
        if (token == null || token.isBlank() || usuario == null) {
            throw new IllegalArgumentException("El token y el usuario SSO son obligatorios");
        }
        directorioTokens.put(token.trim(), usuario);
    }

    @Override
    public UsuarioDTO validarTokenFederado(String token) {
        verificarConectividadSimulada();
        if (token == null || token.isBlank()) {
            return null;
        }
        return directorioTokens.get(token.trim());
    }
}
