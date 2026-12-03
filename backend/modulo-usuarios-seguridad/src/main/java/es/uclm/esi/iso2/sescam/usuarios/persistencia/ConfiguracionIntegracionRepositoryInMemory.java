package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria thread-safe del repositorio de configuración y conectividad
 * con sistemas hospitalarios externos (CU-20 / RF-20).
 */
public class ConfiguracionIntegracionRepositoryInMemory implements IConfiguracionIntegracionRepository {

    private final Map<String, ConfiguracionSistemaExternoDTO> configuraciones = new ConcurrentHashMap<>();
    private final Map<String, EstadoIntegracionDTO> estados = new ConcurrentHashMap<>();
    private final Map<String, PacienteDTO> pacientesSincronizados = new ConcurrentHashMap<>();

    public ConfiguracionIntegracionRepositoryInMemory() {
        cargarConfiguracionesIniciales();
    }

    /**
     * Precarga la parametrización base estándar del entorno SESCAM para los 4 conectores externos.
     */
    public final void cargarConfiguracionesIniciales() {
        LocalDateTime ahora = LocalDateTime.now();
        guardarConfiguracion(new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/oauth2/token", "OIDC/JWT",
                "sescam-radiologia-client", "sso-managed-secret", 300, true, ahora));
        guardarConfiguracion(new ConfiguracionSistemaExternoDTO(
                "CFG-ADMISION", "ADMISION", "https://his.sescam.es/hl7/adt", "HL7 v2 / FHIR R4",
                "sescam-admision-client", "his-managed-secret", 2500, true, ahora));
        guardarConfiguracion(new ConfiguracionSistemaExternoDTO(
                "CFG-PACS", "PACS", "dicom://pacs.sescam.es:104/wado-rs", "DICOM 3.0 / WADO-RS",
                "sescam-pacs-ae", "pacs-managed-secret", 3000, true, ahora));
        guardarConfiguracion(new ConfiguracionSistemaExternoDTO(
                "CFG-HCE", "HCE", "https://hce.sescam.es/fhir/r4", "HL7 FHIR R4",
                "sescam-hce-client", "hce-managed-secret", 3000, true, ahora));
    }

    @Override
    public ConfiguracionSistemaExternoDTO guardarConfiguracion(ConfiguracionSistemaExternoDTO configuracion) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuración del sistema externo no puede ser nula");
        }
        String clave = normalizarClaveSistema(configuracion.getSistema());
        if (clave == null) {
            throw new IllegalArgumentException("El nombre del sistema externo es obligatorio");
        }

        ConfiguracionSistemaExternoDTO copia = copiarConfiguracion(configuracion);
        copia.setSistema(clave);
        if (copia.getId() == null || copia.getId().isBlank()) {
            copia.setId("CFG-" + clave);
        }
        if (copia.getUltimaActualizacion() == null) {
            copia.setUltimaActualizacion(LocalDateTime.now());
        }
        configuraciones.put(clave, copia);
        return copiarConfiguracion(copia);
    }

    @Override
    public Optional<ConfiguracionSistemaExternoDTO> buscarConfiguracionPorSistema(String sistema) {
        String clave = normalizarClaveSistema(sistema);
        if (clave == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(configuraciones.get(clave)).map(this::copiarConfiguracion);
    }

    @Override
    public List<ConfiguracionSistemaExternoDTO> listarConfiguraciones() {
        List<ConfiguracionSistemaExternoDTO> resultado = new ArrayList<>();
        configuraciones.values().stream()
                .sorted(Comparator.comparing(ConfiguracionSistemaExternoDTO::getSistema))
                .map(this::copiarConfiguracion)
                .forEach(resultado::add);
        return resultado;
    }

    @Override
    public EstadoIntegracionDTO guardarEstadoIntegracion(EstadoIntegracionDTO estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de integración no puede ser nulo");
        }
        String clave = normalizarClaveSistema(estado.getSistema());
        if (clave == null) {
            throw new IllegalArgumentException("El identificador del sistema en el estado es obligatorio");
        }
        EstadoIntegracionDTO copia = copiarEstado(estado);
        copia.setSistema(clave);
        if (copia.getFechaComprobacion() == null) {
            copia.setFechaComprobacion(LocalDateTime.now());
        }
        estados.put(clave, copia);
        return copiarEstado(copia);
    }

    @Override
    public Optional<EstadoIntegracionDTO> buscarUltimoEstadoPorSistema(String sistema) {
        String clave = normalizarClaveSistema(sistema);
        if (clave == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(estados.get(clave)).map(this::copiarEstado);
    }

    @Override
    public List<EstadoIntegracionDTO> listarUltimosEstados() {
        List<EstadoIntegracionDTO> resultado = new ArrayList<>();
        estados.values().stream()
                .sorted(Comparator.comparing(EstadoIntegracionDTO::getSistema))
                .map(this::copiarEstado)
                .forEach(resultado::add);
        return resultado;
    }

    @Override
    public PacienteDTO guardarPacienteSincronizado(PacienteDTO paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente sincronizado no puede ser nulo");
        }
        String key = (paciente.getCip() != null && !paciente.getCip().isBlank())
                ? paciente.getCip().trim().toUpperCase(Locale.ROOT)
                : paciente.getId();
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("El paciente sincronizado debe tener CIP o ID");
        }
        PacienteDTO copia = copiarPaciente(paciente);
        pacientesSincronizados.put(key, copia);
        return copiarPaciente(copia);
    }

    @Override
    public Optional<PacienteDTO> buscarPacienteSincronizado(String identificadorOCip) {
        if (identificadorOCip == null || identificadorOCip.isBlank()) {
            return Optional.empty();
        }
        String buscado = identificadorOCip.trim();
        PacienteDTO directo = pacientesSincronizados.get(buscado.toUpperCase(Locale.ROOT));
        if (directo != null) {
            return Optional.of(copiarPaciente(directo));
        }
        return pacientesSincronizados.values().stream()
                .filter(p -> buscado.equalsIgnoreCase(p.getId()) || buscado.equalsIgnoreCase(p.getCip()))
                .findFirst()
                .map(this::copiarPaciente);
    }

    @Override
    public void limpiar() {
        configuraciones.clear();
        estados.clear();
        pacientesSincronizados.clear();
    }

    private String normalizarClaveSistema(String sistema) {
        if (sistema == null || sistema.isBlank()) {
            return null;
        }
        return sistema.trim().toUpperCase(Locale.ROOT);
    }

    private ConfiguracionSistemaExternoDTO copiarConfiguracion(ConfiguracionSistemaExternoDTO src) {
        return new ConfiguracionSistemaExternoDTO(
                src.getId(),
                src.getSistema(),
                src.getEndpointUrl(),
                src.getProtocolo(),
                src.getIdentificadorCliente(),
                src.getCredencial(),
                src.getTimeoutMs(),
                src.isHabilitado(),
                src.getUltimaActualizacion()
        );
    }

    private EstadoIntegracionDTO copiarEstado(EstadoIntegracionDTO src) {
        return new EstadoIntegracionDTO(
                src.getSistema(),
                src.isDisponible(),
                src.getEstado(),
                src.getLatenciaMs(),
                src.isCumpleSla(),
                src.getMensajeDetalle(),
                src.getFechaComprobacion()
        );
    }

    private PacienteDTO copiarPaciente(PacienteDTO src) {
        return new PacienteDTO(
                src.getId(),
                src.getCip(),
                src.getDni(),
                src.getNombre(),
                src.getApellidos(),
                src.getFechaNacimiento(),
                src.getTelefono(),
                src.getEmail(),
                src.isActivo()
        );
    }
}
