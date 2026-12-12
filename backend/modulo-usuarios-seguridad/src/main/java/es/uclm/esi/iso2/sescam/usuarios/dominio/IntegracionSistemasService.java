package es.uclm.esi.iso2.sescam.usuarios.dominio;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.common.ports.ISisAdmisionClient;
import es.uclm.esi.iso2.sescam.common.ports.ISsoClient;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IConfiguracionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IPacienteRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IUsuarioRepository;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * Servicio de dominio especializado para el caso de uso CU-20:
 * Gestionar integración con sistemas hospitalarios externos (SSO, Admisión/HIS, RIS/PACS y HCE).
 * <p>
 * Actúa como colaborador interno de {@link UsuariosSeguridadService} (siguiendo el mismo patrón de delegación
 * que {@link PacienteService} para CU-12), reutilizando {@link IUsuarioRepository} y la matriz RBAC única
 * definida en {@link UsuariosSeguridadService}. Cumple RNF-04, RNF-05, RNF-06, RNF-07 y RNF-09.
 */
public class IntegracionSistemasService {

    public static final long TIMEOUT_SSO_OBJETIVO_MS = 300L;
    public static final int DEFAULT_TIMEOUT_EXTERNO_MS = 3000;

    public static final String SISTEMA_SSO = "SSO";
    public static final String SISTEMA_ADMISION = "ADMISION";
    public static final String SISTEMA_PACS = "PACS";
    public static final String SISTEMA_HCE = "HCE";

    private static final String HEALTH_CHECK_SSO_TOKEN = "HEALTH_CHECK_TOKEN";
    private static final String HEALTH_CHECK_CIP = "HEALTH_CHECK_CIP";
    private static final String HEALTH_CHECK_DICOM_UID = "1.2.840.HEALTH.CHECK";
    private static final String MASCARA_CREDENCIAL = "********";
    private static final String IP_LOCAL = "127.0.0.1";

    private static final List<String> SISTEMAS_SOPORTADOS = List.of(
            SISTEMA_SSO, SISTEMA_ADMISION, SISTEMA_PACS, SISTEMA_HCE);

    private static final Map<String, String> ALIAS_SISTEMAS = Map.ofEntries(
            Map.entry("SSO", SISTEMA_SSO),
            Map.entry("SSO_CORPORATIVO", SISTEMA_SSO),
            Map.entry("ADMISION", SISTEMA_ADMISION),
            Map.entry("SIS_ADMISION", SISTEMA_ADMISION),
            Map.entry("HIS", SISTEMA_ADMISION),
            Map.entry("PACS", SISTEMA_PACS),
            Map.entry("RIS_PACS", SISTEMA_PACS),
            Map.entry("RIS/PACS", SISTEMA_PACS),
            Map.entry("HCE", SISTEMA_HCE)
    );

    private final IConfiguracionIntegracionRepository configuracionRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IPacienteRepository pacienteRepository;
    private final ISisAdmisionClient sisAdmisionClient;
    private final ISsoClient ssoClient;
    private final IAuditoriaService auditoriaService;
    private final IPacsClient pacsClient;
    private final IHceClient hceClient;

    public IntegracionSistemasService(IConfiguracionIntegracionRepository configuracionRepository,
                                      IUsuarioRepository usuarioRepository,
                                      ISisAdmisionClient sisAdmisionClient,
                                      ISsoClient ssoClient,
                                      IAuditoriaService auditoriaService) {
        this(configuracionRepository, usuarioRepository, null,
                sisAdmisionClient, ssoClient, auditoriaService, null, null);
    }

    public IntegracionSistemasService(IConfiguracionIntegracionRepository configuracionRepository,
                                      IUsuarioRepository usuarioRepository,
                                      ISisAdmisionClient sisAdmisionClient,
                                      ISsoClient ssoClient,
                                      IAuditoriaService auditoriaService,
                                      IPacsClient pacsClient,
                                      IHceClient hceClient) {
        this(configuracionRepository, usuarioRepository, null,
                sisAdmisionClient, ssoClient, auditoriaService, pacsClient, hceClient);
    }

    public IntegracionSistemasService(IConfiguracionIntegracionRepository configuracionRepository,
                                      IUsuarioRepository usuarioRepository,
                                      IPacienteRepository pacienteRepository,
                                      ISisAdmisionClient sisAdmisionClient,
                                      ISsoClient ssoClient,
                                      IAuditoriaService auditoriaService,
                                      IPacsClient pacsClient,
                                      IHceClient hceClient) {
        this.configuracionRepository = Objects.requireNonNull(
                configuracionRepository, "El repositorio de configuración de integración no puede ser nulo");
        this.usuarioRepository = Objects.requireNonNull(
                usuarioRepository, "El repositorio de usuarios no puede ser nulo");
        this.pacienteRepository = pacienteRepository;
        this.sisAdmisionClient = sisAdmisionClient;
        this.ssoClient = ssoClient;
        this.auditoriaService = auditoriaService;
        this.pacsClient = pacsClient;
        this.hceClient = hceClient;
    }

    /**
     * Autentica a un usuario federado contra el SSO corporativo respetando RNF-04 (<= 300 ms)
     * y registrando traza síncrona e inmutable en auditoría (RNF-06).
     */
    public UsuarioDTO autenticarUsuarioSso(String username, String tokenSso) {
        if (username == null || username.isBlank() || tokenSso == null || tokenSso.isBlank()) {
            String usuarioAudit = (username == null || username.isBlank()) ? "ANONIMO" : username.trim();
            registrarAuditoria(usuarioAudit, "N/A", "AUTENTICACION_SSO_INVALIDA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new IllegalArgumentException("El nombre de usuario y el token SSO son obligatorios");
        }
        if (ssoClient == null) {
            throw new IllegalStateException("El puerto de SSO corporativo (ISsoClient) no ha sido inyectado");
        }

        String usuarioLimpio = username.trim();
        ConfiguracionSistemaExternoDTO configSso = configuracionRepository
                .buscarConfiguracionPorSistema(SISTEMA_SSO).orElse(null);

        if (configSso != null && !configSso.isHabilitado()) {
            registrarEstadoConectividad(SISTEMA_SSO, false, "DESHABILITADO", 0L, false,
                    "El conector SSO corporativo está deshabilitado administrativamente");
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_BLOQUEADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new SistemaExternoNoDisponibleException(
                    "La integración con el SSO corporativo se encuentra deshabilitada");
        }

        long limiteSlaMs = calcularLimiteSla(SISTEMA_SSO, configSso);
        long inicioNs = System.nanoTime();
        UsuarioDTO autenticado;
        try {
            autenticado = ssoClient.validarTokenFederado(tokenSso.trim());
        } catch (RuntimeException ex) {
            long latenciaMs = calcularLatenciaMs(inicioNs);
            throw manejarFalloComunicacion("SSO corporativo", SISTEMA_SSO,
                    usuarioLimpio, "N/A", "AUTENTICACION_SSO", "PASARELA_SSO", latenciaMs, ex);
        }

        long latenciaMs = calcularLatenciaMs(inicioNs);
        if (latenciaMs > limiteSlaMs) {
            registrarEstadoConectividad(SISTEMA_SSO, false, "TIMEOUT", latenciaMs, false,
                    "Validación SSO fuera de objetivo SLA (<= " + limiteSlaMs + " ms)");
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_TIMEOUT",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new TimeoutIntegracionException(
                    "RNF-04: La validación SSO superó el límite de " + limiteSlaMs + " ms (" + latenciaMs + " ms)");
        }

        if (autenticado == null) {
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_RECHAZADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new AutenticacionException("El token federado SSO proporcionado no es válido o ha expirado");
        }

        if (autenticado.getUsername() == null || !autenticado.getUsername().equalsIgnoreCase(usuarioLimpio)) {
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_RECHAZADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new AutenticacionException(
                    "El usuario asociado al token SSO no coincide con las credenciales solicitadas");
        }

        if (!autenticado.isActivo()) {
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_RECHAZADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new AutenticacionException(
                    "La cuenta de usuario se encuentra inactiva o bloqueada en el censo corporativo");
        }

        if (autenticado.getId() == null || autenticado.getId().isBlank()) {
            autenticado.setId("USU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        }
        if (autenticado.getRol() == null) {
            autenticado.setRol(RolUsuario.PACIENTE);
        }

        usuarioRepository.guardar(autenticado);
        registrarEstadoConectividad(SISTEMA_SSO, true, "OPERATIVO", latenciaMs, true,
                "Autenticación federada SSO completada en " + latenciaMs + " ms");
        registrarAuditoria("SISTEMA_SEGURIDAD", autenticado.getId(),
                "LOGIN_SSO_EXITOSO", "SSO_CORPORATIVO", IP_LOCAL);
        return autenticado;
    }

    /**
     * Crea o actualiza la configuración de conectividad hacia un sistema hospitalario externo (RNF-05 / RNF-04).
     */
    public ConfiguracionSistemaExternoDTO configurarSistemaExterno(String administradorId,
                                                                   ConfiguracionSistemaExternoDTO configuracion) {
        exigirPermiso(administradorId, "CONFIG_SISTEMA", "PANEL_INTEGRACIONES");

        if (configuracion == null) {
            throw new IllegalArgumentException("La configuración del sistema externo no puede ser nula");
        }
        String sistemaNormalizado = normalizarSistemaRequerido(configuracion.getSistema());
        validarEndpointUrl(configuracion.getEndpointUrl());
        if (configuracion.getTimeoutMs() <= 0) {
            throw new IllegalArgumentException("El timeout configurado debe ser mayor que cero milisegundos");
        }
        if (SISTEMA_SSO.equals(sistemaNormalizado) && configuracion.getTimeoutMs() > TIMEOUT_SSO_OBJETIVO_MS) {
            throw new IllegalArgumentException(
                    "RNF-04: El timeout objetivo para el SSO corporativo no puede superar "
                            + TIMEOUT_SSO_OBJETIVO_MS + " ms");
        }

        ConfiguracionSistemaExternoDTO aPersistir = copiarConfiguracion(configuracion);
        aPersistir.setSistema(sistemaNormalizado);
        aPersistir.setUltimaActualizacion(LocalDateTime.now());
        if (aPersistir.getId() == null || aPersistir.getId().isBlank()) {
            aPersistir.setId("CFG-" + sistemaNormalizado);
        }

        ConfiguracionSistemaExternoDTO guardada = configuracionRepository.guardarConfiguracion(aPersistir);
        registrarAuditoria(administradorId, "N/A", "CONFIGURACION_SISTEMA_EXTERNO",
                "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
        return enmascararCredencial(guardada);
    }

    /**
     * Consulta la configuración de un sistema hospitalario externo enmascarando credenciales.
     */
    public ConfiguracionSistemaExternoDTO obtenerConfiguracionSistemaExterno(String administradorId, String sistema) {
        exigirPermiso(administradorId, "SUPERVISAR_CONECTORES", "PANEL_INTEGRACIONES");
        String sistemaNormalizado = normalizarSistemaRequerido(sistema);

        ConfiguracionSistemaExternoDTO encontrada = configuracionRepository
                .buscarConfiguracionPorSistema(sistemaNormalizado)
                .orElseThrow(() -> new IntegracionExternaException(
                        "No existe configuración registrada para el sistema externo [" + sistemaNormalizado + "]"));

        registrarAuditoria(administradorId, "N/A", "CONSULTA_CONFIGURACION_INTEGRACION",
                "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
        return enmascararCredencial(encontrada);
    }

    /**
     * Lista todas las configuraciones de conectores externos registradas con credenciales enmascaradas.
     */
    public List<ConfiguracionSistemaExternoDTO> listarConfiguracionesSistemasExternos(String administradorId) {
        exigirPermiso(administradorId, "SUPERVISAR_CONECTORES", "PANEL_INTEGRACIONES");

        List<ConfiguracionSistemaExternoDTO> configs = configuracionRepository.listarConfiguraciones();
        List<ConfiguracionSistemaExternoDTO> sanitizadas = new ArrayList<>(configs.size());
        for (ConfiguracionSistemaExternoDTO cfg : configs) {
            sanitizadas.add(enmascararCredencial(cfg));
        }
        registrarAuditoria(administradorId, "N/A", "CONSULTA_CONFIGURACIONES_INTEGRACION",
                "PANEL_INTEGRACIONES", "CONSOLA_ADMIN");
        return sanitizadas;
    }

    /**
     * Ejecuta una sonda de salud (health-check) sobre un sistema hospitalario externo concreto.
     */
    public EstadoIntegracionDTO verificarEstadoSistemaExterno(String administradorId, String sistema) {
        exigirPermiso(administradorId, "SUPERVISAR_CONECTORES", "PANEL_INTEGRACIONES");
        String sistemaNormalizado = normalizarSistemaRequerido(sistema);
        return ejecutarHealthCheckSistema(administradorId, sistemaNormalizado);
    }

    /**
     * Ejecuta un panel global de health-check sobre SSO, Admisión, RIS/PACS y HCE.
     */
    public List<EstadoIntegracionDTO> verificarEstadoTodosSistemasExternos(String administradorId) {
        exigirPermiso(administradorId, "SUPERVISAR_CONECTORES", "PANEL_INTEGRACIONES");
        List<EstadoIntegracionDTO> resultados = new ArrayList<>(SISTEMAS_SOPORTADOS.size());
        for (String sistema : SISTEMAS_SOPORTADOS) {
            resultados.add(ejecutarHealthCheckSistema(administradorId, sistema));
        }
        return resultados;
    }

    /**
     * Sincroniza datos demográficos de un paciente desde el censo maestro de Admisión/HIS (ISisAdmisionClient).
     */
    public PacienteDTO sincronizarPacienteDesdeAdmision(String usuarioSolicitanteId, String cip) {
        exigirPermiso(usuarioSolicitanteId, "SINCRONIZAR_ADMISION", "INTEGRACION_ADMISION");

        if (cip == null || cip.isBlank()) {
            registrarAuditoria(usuarioSolicitanteId, "N/A", "SINCRONIZACION_ADMISION_INVALIDA",
                    "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
            throw new IllegalArgumentException("El CIP del paciente es obligatorio para sincronizar con Admisión");
        }
        if (sisAdmisionClient == null) {
            throw new SistemaExternoNoDisponibleException(
                    "El puerto de Admisión/HIS (ISisAdmisionClient) no está configurado");
        }

        String cipLimpio = cip.trim().toUpperCase(Locale.ROOT);
        ConfiguracionSistemaExternoDTO configAdmision = configuracionRepository
                .buscarConfiguracionPorSistema(SISTEMA_ADMISION).orElse(null);
        if (configAdmision != null && !configAdmision.isHabilitado()) {
            registrarEstadoConectividad(SISTEMA_ADMISION, false, "DESHABILITADO", 0L, false,
                    "El conector con Admisión/HIS está deshabilitado administrativamente");
            registrarAuditoria(usuarioSolicitanteId, cipLimpio, "SINCRONIZACION_ADMISION_FALLO",
                    "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
            throw new SistemaExternoNoDisponibleException(
                    "La integración con Admisión/HIS se encuentra deshabilitada");
        }

        long limiteMs = calcularLimiteSla(SISTEMA_ADMISION, configAdmision);
        long inicioNs = System.nanoTime();
        PacienteDTO paciente;
        try {
            paciente = sisAdmisionClient.sincronizarCensoPaciente(cipLimpio);
        } catch (RuntimeException ex) {
            long latenciaMs = calcularLatenciaMs(inicioNs);
            throw manejarFalloComunicacion("Admisión/HIS", SISTEMA_ADMISION,
                    usuarioSolicitanteId, cipLimpio, "SINCRONIZACION_ADMISION", "CONSOLA_ADMIN", latenciaMs, ex);
        }

        long latenciaMs = calcularLatenciaMs(inicioNs);
        if (latenciaMs > limiteMs) {
            registrarEstadoConectividad(SISTEMA_ADMISION, false, "TIMEOUT", latenciaMs, false,
                    "Sincronización fuera de umbral máximo (" + limiteMs + " ms)");
            registrarAuditoria(usuarioSolicitanteId, cipLimpio, "SINCRONIZACION_ADMISION_TIMEOUT",
                    "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
            throw new TimeoutIntegracionException(
                    "La sincronización con Admisión/HIS superó el timeout configurado de " + limiteMs + " ms");
        }

        if (paciente == null) {
            registrarEstadoConectividad(SISTEMA_ADMISION, true, "OPERATIVO", latenciaMs, true,
                    "Conectividad operativa; CIP no hallado en censo maestro");
            registrarAuditoria(usuarioSolicitanteId, cipLimpio, "SINCRONIZACION_ADMISION_NO_ENCONTRADO",
                    "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
            throw new IntegracionExternaException(
                    "No se encontraron datos demográficos en Admisión/HIS para el CIP [" + cipLimpio + "]");
        }

        PacienteDTO persistido = configuracionRepository.guardarPacienteSincronizado(paciente);
        if (pacienteRepository != null) {
            pacienteRepository.guardar(persistido);
        }
        registrarEstadoConectividad(SISTEMA_ADMISION, true, "OPERATIVO", latenciaMs, true,
                "Sincronización demográfica completada en " + latenciaMs + " ms");
        String pacienteAudit = (persistido.getId() != null && !persistido.getId().isBlank())
                ? persistido.getId() : cipLimpio;
        registrarAuditoria(usuarioSolicitanteId, pacienteAudit, "SINCRONIZACION_ADMISION_OK",
                "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
        return persistido;
    }

    /**
     * Recupera un paciente previamente sincronizado desde el caché local de integración.
     */
    public Optional<PacienteDTO> buscarPacienteSincronizado(String identificadorOCip) {
        if (identificadorOCip == null || identificadorOCip.isBlank()) {
            return Optional.empty();
        }
        return configuracionRepository.buscarPacienteSincronizado(identificadorOCip);
    }

    private EstadoIntegracionDTO ejecutarHealthCheckSistema(String administradorId, String sistemaNormalizado) {
        ConfiguracionSistemaExternoDTO config = configuracionRepository
                .buscarConfiguracionPorSistema(sistemaNormalizado).orElse(null);

        if (config != null && !config.isHabilitado()) {
            EstadoIntegracionDTO deshabilitado = registrarEstadoConectividad(
                    sistemaNormalizado, false, "DESHABILITADO", 0L, false,
                    "Conector externo deshabilitado administrativamente");
            registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_FALLO",
                    "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
            return deshabilitado;
        }

        if ((SISTEMA_SSO.equals(sistemaNormalizado) && ssoClient == null)
                || (SISTEMA_ADMISION.equals(sistemaNormalizado) && sisAdmisionClient == null)
                || (SISTEMA_PACS.equals(sistemaNormalizado) && pacsClient == null)
                || (SISTEMA_HCE.equals(sistemaNormalizado) && hceClient == null)) {
            EstadoIntegracionDTO noConfigurado = registrarEstadoConectividad(
                    sistemaNormalizado, false, "NO_CONFIGURADO", 0L, false,
                    "Adaptador externo [" + sistemaNormalizado + "] no inyectado en el servicio");
            registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_FALLO",
                    "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
            return noConfigurado;
        }

        long limiteSlaMs = calcularLimiteSla(sistemaNormalizado, config);
        Supplier<Boolean> sonda = seleccionarSonda(sistemaNormalizado);
        long inicioNs = System.nanoTime();
        try {
            boolean ok = Boolean.TRUE.equals(sonda.get());
            long latenciaMs = calcularLatenciaMs(inicioNs);
            if (latenciaMs > limiteSlaMs) {
                EstadoIntegracionDTO timeout = registrarEstadoConectividad(
                        sistemaNormalizado, false, "TIMEOUT", latenciaMs, false,
                        "Tiempo de respuesta (" + latenciaMs + " ms) excede el SLA objetivo (" + limiteSlaMs + " ms)");
                registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_FALLO",
                        "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
                return timeout;
            }
            if (ok) {
                EstadoIntegracionDTO operativo = registrarEstadoConectividad(
                        sistemaNormalizado, true, "OPERATIVO", latenciaMs, true,
                        "Conectividad verificada correctamente dentro del SLA objetivo");
                registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_OK",
                        "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
                return operativo;
            }
            EstadoIntegracionDTO degradado = registrarEstadoConectividad(
                    sistemaNormalizado, false, "DEGRADADO", latenciaMs, true,
                    "El sistema externo [" + sistemaNormalizado + "] no superó la sonda de verificación");
            registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_FALLO",
                    "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
            return degradado;
        } catch (RuntimeException ex) {
            long latenciaMs = calcularLatenciaMs(inicioNs);
            boolean timeout = esTimeout(ex);
            String codigoEstado = timeout ? "TIMEOUT" : "INDISPONIBLE";
            String mensaje = timeout
                    ? "Tiempo de espera agotado al comunicar con [" + sistemaNormalizado + "]"
                    : "El sistema externo [" + sistemaNormalizado + "] no se encuentra disponible temporalmente";
            EstadoIntegracionDTO fallo = registrarEstadoConectividad(
                    sistemaNormalizado, false, codigoEstado, latenciaMs, false, mensaje);
            registrarAuditoria(administradorId, "N/A", "HEALTH_CHECK_FALLO",
                    "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
            return fallo;
        }
    }

    private Supplier<Boolean> seleccionarSonda(String sistemaNormalizado) {
        return switch (sistemaNormalizado) {
            case SISTEMA_SSO -> () -> ssoClient.validarTokenFederado(HEALTH_CHECK_SSO_TOKEN) != null;
            case SISTEMA_ADMISION -> () -> sisAdmisionClient.sincronizarCensoPaciente(HEALTH_CHECK_CIP) != null;
            case SISTEMA_PACS -> () -> pacsClient.validarEstudioDicom(HEALTH_CHECK_DICOM_UID);
            case SISTEMA_HCE -> () -> {
                String res = hceClient.consultarAntecedentesAlergiasHce(HEALTH_CHECK_CIP);
                return res != null && !res.isBlank();
            };
            default -> throw new IllegalArgumentException("Sistema externo no soportado: " + sistemaNormalizado);
        };
    }

    private IntegracionExternaException manejarFalloComunicacion(String nombreLegible,
                                                                String sistemaNormalizado,
                                                                String usuarioId,
                                                                String pacienteAfectado,
                                                                String prefijoAccionAudit,
                                                                String origen,
                                                                long latenciaMs,
                                                                RuntimeException ex) {
        if (esTimeout(ex)) {
            registrarEstadoConectividad(sistemaNormalizado, false, "TIMEOUT", latenciaMs, false,
                    "Tiempo de espera agotado al comunicar con [" + sistemaNormalizado + "]");
            registrarAuditoria(usuarioId, pacienteAfectado, prefijoAccionAudit + "_TIMEOUT",
                    "INTEGRACION_" + sistemaNormalizado, origen);
            if (ex instanceof TimeoutIntegracionException timeoutEx) {
                return timeoutEx;
            }
            return new TimeoutIntegracionException(
                    "Timeout al comunicar con el sistema externo " + nombreLegible, ex);
        }

        registrarEstadoConectividad(sistemaNormalizado, false, "INDISPONIBLE", latenciaMs, false,
                "El sistema externo [" + sistemaNormalizado + "] no se encuentra disponible temporalmente");
        registrarAuditoria(usuarioId, pacienteAfectado, prefijoAccionAudit + "_FALLO",
                "INTEGRACION_" + sistemaNormalizado, origen);
        if (ex instanceof SistemaExternoNoDisponibleException noDispEx) {
            return noDispEx;
        }
        return new SistemaExternoNoDisponibleException(
                "Sistema externo " + nombreLegible + " no disponible temporalmente", ex);
    }

    private void exigirPermiso(String usuarioId, String accionRequerida, String recurso) {
        String actor = (usuarioId == null || usuarioId.isBlank()) ? "ANONIMO" : usuarioId.trim();
        Optional<UsuarioDTO> optUser = buscarUsuarioPorIdOUsername(actor);
        if (optUser.isEmpty() || !optUser.get().isActivo()
                || !UsuariosSeguridadService.tienePermisoRol(optUser.get().getRol(), accionRequerida)) {
            registrarAuditoria(actor, "N/A", "ACCESO_DENEGADO_INTEGRACION", recurso, "CONSOLA_ADMIN");
            throw new AccesoDenegadoIntegracionException(
                    "RNF-05: Acceso denegado. La operación [" + accionRequerida + "] requiere permiso RBAC autorizado");
        }
    }

    private Optional<UsuarioDTO> buscarUsuarioPorIdOUsername(String idOUsername) {
        if (idOUsername == null || idOUsername.isBlank()) {
            return Optional.empty();
        }
        Optional<UsuarioDTO> porId = usuarioRepository.buscarPorId(idOUsername);
        if (porId.isPresent()) {
            return porId;
        }
        return usuarioRepository.buscarPorUsername(idOUsername);
    }

    private void registrarAuditoria(String usuarioId, String pacienteId, String accion,
                                    String recurso, String ipOrigen) {
        if (auditoriaService != null) {
            auditoriaService.registrarAccesoClinico(usuarioId, pacienteId, accion, recurso, ipOrigen);
        }
    }

    private EstadoIntegracionDTO registrarEstadoConectividad(String sistema, boolean disponible, String estado,
                                                             long latenciaMs, boolean cumpleSla, String detalle) {
        EstadoIntegracionDTO dto = new EstadoIntegracionDTO(
                sistema, disponible, estado, latenciaMs, cumpleSla, detalle, LocalDateTime.now());
        return configuracionRepository.guardarEstadoIntegracion(dto);
    }

    private String normalizarSistemaRequerido(String sistema) {
        if (sistema == null || sistema.isBlank()) {
            throw new IllegalArgumentException("El identificador del sistema externo es obligatorio");
        }
        String normalizado = ALIAS_SISTEMAS.get(sistema.trim().toUpperCase(Locale.ROOT));
        if (normalizado == null) {
            throw new IllegalArgumentException("Sistema hospitalario externo no soportado: " + sistema);
        }
        return normalizado;
    }

    private void validarEndpointUrl(String endpointUrl) {
        if (endpointUrl == null || endpointUrl.isBlank()) {
            throw new IllegalArgumentException("La URL del endpoint externo es obligatoria");
        }
        try {
            URI uri = URI.create(endpointUrl.trim());
            if (uri.getScheme() == null || uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("La URL del endpoint externo debe incluir esquema y host válidos");
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("La URL del endpoint externo no tiene un formato válido", ex);
        }
    }

    private long calcularLimiteSla(String sistemaNormalizado, ConfiguracionSistemaExternoDTO config) {
        if (SISTEMA_SSO.equals(sistemaNormalizado)) {
            if (config != null && config.getTimeoutMs() > 0) {
                return Math.min(config.getTimeoutMs(), TIMEOUT_SSO_OBJETIVO_MS);
            }
            return TIMEOUT_SSO_OBJETIVO_MS;
        }
        if (config != null && config.getTimeoutMs() > 0) {
            return config.getTimeoutMs();
        }
        return DEFAULT_TIMEOUT_EXTERNO_MS;
    }

    private long calcularLatenciaMs(long inicioNs) {
        return Math.max(0L, (System.nanoTime() - inicioNs) / 1_000_000L);
    }

    private boolean esTimeout(Throwable ex) {
        Throwable actual = ex;
        while (actual != null) {
            if (actual instanceof TimeoutIntegracionException || actual instanceof TimeoutException) {
                return true;
            }
            String msg = actual.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase(Locale.ROOT);
                if (lower.contains("timeout") || lower.contains("timed out") || lower.contains("tiempo de espera")) {
                    return true;
                }
            }
            actual = actual.getCause();
        }
        return false;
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

    private ConfiguracionSistemaExternoDTO enmascararCredencial(ConfiguracionSistemaExternoDTO src) {
        ConfiguracionSistemaExternoDTO copia = copiarConfiguracion(src);
        if (copia.getCredencial() != null && !copia.getCredencial().isBlank()) {
            copia.setCredencial(MASCARA_CREDENCIAL);
        }
        return copia;
    }
}
