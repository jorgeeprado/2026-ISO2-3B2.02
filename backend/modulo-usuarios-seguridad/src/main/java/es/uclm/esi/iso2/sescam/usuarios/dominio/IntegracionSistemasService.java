package es.uclm.esi.iso2.sescam.usuarios.dominio;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.common.ports.ISisAdmisionClient;
import es.uclm.esi.iso2.sescam.common.ports.ISsoClient;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IAutorizacionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IConfiguracionIntegracionRepository;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * Servicio de dominio para el caso de uso CU-20: Gestionar integración con sistemas hospitalarios externos.
 * <p>
 * Implementa {@link IUsuariosSeguridadService} orquestando exclusivamente interfaces de {@code modulo-common-interfaces}
 * ({@link ISsoClient}, {@link ISisAdmisionClient}, {@link IPacsClient}, {@link IHceClient} y {@link IAuditoriaService})
 * y repositorios locales desacoplados, cumpliendo RNF-04, RNF-05, RNF-06, RNF-09 y RN-05.
 */
public class IntegracionSistemasService implements IUsuariosSeguridadService {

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

    private static final Map<RolUsuario, Set<String>> PERMISOS_POR_ROL = inicializarMatrizPermisos();

    private final IConfiguracionIntegracionRepository configuracionRepository;
    private final IAutorizacionIntegracionRepository autorizacionRepository;
    private final ISisAdmisionClient sisAdmisionClient;
    private final ISsoClient ssoClient;
    private final IAuditoriaService auditoriaService;
    private final IPacsClient pacsClient;
    private final IHceClient hceClient;

    public IntegracionSistemasService(IConfiguracionIntegracionRepository configuracionRepository,
                                      IAutorizacionIntegracionRepository autorizacionRepository,
                                      ISisAdmisionClient sisAdmisionClient,
                                      ISsoClient ssoClient,
                                      IAuditoriaService auditoriaService) {
        this(configuracionRepository, autorizacionRepository, sisAdmisionClient,
                ssoClient, auditoriaService, null, null);
    }

    public IntegracionSistemasService(IConfiguracionIntegracionRepository configuracionRepository,
                                      IAutorizacionIntegracionRepository autorizacionRepository,
                                      ISisAdmisionClient sisAdmisionClient,
                                      ISsoClient ssoClient,
                                      IAuditoriaService auditoriaService,
                                      IPacsClient pacsClient,
                                      IHceClient hceClient) {
        this.configuracionRepository = Objects.requireNonNull(
                configuracionRepository, "El repositorio de configuración de integración no puede ser nulo");
        this.autorizacionRepository = Objects.requireNonNull(
                autorizacionRepository, "El repositorio de autorización no puede ser nulo");
        this.sisAdmisionClient = Objects.requireNonNull(
                sisAdmisionClient, "El cliente de SisAdmision no puede ser nulo");
        this.ssoClient = Objects.requireNonNull(
                ssoClient, "El cliente de SSO corporativo no puede ser nulo");
        this.auditoriaService = Objects.requireNonNull(
                auditoriaService, "El servicio de auditoría no puede ser nulo");
        this.pacsClient = pacsClient;
        this.hceClient = hceClient;
    }

    private static Map<RolUsuario, Set<String>> inicializarMatrizPermisos() {
        Map<RolUsuario, Set<String>> matriz = new EnumMap<>(RolUsuario.class);

        Set<String> permisosPaciente = Set.of(
                "CONSULTAR_CITAS",
                "SOLICITAR_CAMBIO_CITA",
                "SOLICITAR_CANCELACION_CITA",
                "FIRMAR_CONSENTIMIENTO",
                "CONSULTAR_HISTORIAL",
                "COMUNICAR_INCIDENCIA"
        );
        matriz.put(RolUsuario.PACIENTE, permisosPaciente);

        // RN-05: El rol MEDICO hereda funcionalmente todos los permisos de PACIENTE
        Set<String> permisosMedico = new HashSet<>(permisosPaciente);
        permisosMedico.addAll(Set.of(
                "PRESCRIBIR_PRUEBA",
                "PRESCRIBIR_SEGUIMIENTO",
                "REGISTRAR_REALIZACION",
                "CREAR_INFORME",
                "FIRMAR_INFORME",
                "EMITIR_ALERTA_CRITICA",
                "CONSULTAR_ESTADISTICAS_MEDICO"
        ));
        matriz.put(RolUsuario.MEDICO, Collections.unmodifiableSet(permisosMedico));

        matriz.put(RolUsuario.ADMINISTRATIVO_ADMISION, Set.of(
                "ASIGNAR_CITA",
                "REPROGRAMAR_CITA",
                "CANCELAR_CITA",
                "GESTIONAR_AGENDA",
                "GESTIONAR_LISTA_ESPERA",
                "GESTIONAR_PACIENTE",
                "SINCRONIZAR_ADMISION",
                "GENERAR_INFORME_OPERATIVO"
        ));

        matriz.put(RolUsuario.ADMIN_SISTEMA, Set.of(
                "CONFIGURAR_INTEGRACION",
                "CONSULTAR_ESTADO_INTEGRACION",
                "LISTAR_INTEGRACIONES",
                "SINCRONIZAR_ADMISION",
                "GESTIONAR_ROLES",
                "AUDITORIA_CONSULTA",
                "CONFIGURAR_CATALOGO",
                "GENERAR_CUADRO_MANDO"
        ));

        return Collections.unmodifiableMap(matriz);
    }

    @Override
    public UsuarioDTO autenticarUsuario(String username, String tokenSso) {
        if (username == null || username.isBlank() || tokenSso == null || tokenSso.isBlank()) {
            String usuarioAudit = (username == null || username.isBlank()) ? "ANONIMO" : username.trim();
            registrarAuditoria(usuarioAudit, "N/A", "AUTENTICACION_SSO_INVALIDA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new IllegalArgumentException("El nombre de usuario y el token SSO son obligatorios");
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
            autenticado = ssoClient.validarTokenFederado(tokenSso);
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

        if (autenticado == null || !autenticado.isActivo()) {
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_RECHAZADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new AccesoDenegadoIntegracionException(
                    "Token federado SSO inválido o cuenta de usuario inactiva");
        }

        if (autenticado.getUsername() == null || autenticado.getUsername().isBlank()) {
            autenticado.setUsername(usuarioLimpio);
        } else if (!autenticado.getUsername().equalsIgnoreCase(usuarioLimpio)) {
            registrarAuditoria(usuarioLimpio, "N/A", "AUTENTICACION_SSO_RECHAZADA",
                    "INTEGRACION_SSO", "PASARELA_SSO");
            throw new AccesoDenegadoIntegracionException(
                    "La identidad devuelta por el SSO corporativo no coincide con el usuario solicitado");
        }

        if (autenticado.getId() != null && !autenticado.getId().isBlank() && autenticado.getRol() != null) {
            autorizacionRepository.asignarRolUsuario(autenticado.getId(), autenticado.getRol());
        }

        registrarEstadoConectividad(SISTEMA_SSO, true, "OPERATIVO", latenciaMs, true,
                "Autenticación federada SSO completada en " + latenciaMs + " ms");
        String idAudit = (autenticado.getId() != null && !autenticado.getId().isBlank())
                ? autenticado.getId() : usuarioLimpio;
        registrarAuditoria(idAudit, "N/A", "AUTENTICACION_SSO_OK", "INTEGRACION_SSO", "PASARELA_SSO");
        return autenticado;
    }

    @Override
    public ConfiguracionSistemaExternoDTO configurarSistemaExterno(String administradorId,
                                                                   ConfiguracionSistemaExternoDTO configuracion) {
        exigirRol(administradorId, Set.of(RolUsuario.ADMIN_SISTEMA), "PANEL_INTEGRACIONES");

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

    @Override
    public ConfiguracionSistemaExternoDTO obtenerConfiguracionSistemaExterno(String administradorId, String sistema) {
        exigirRol(administradorId, Set.of(RolUsuario.ADMIN_SISTEMA), "PANEL_INTEGRACIONES");
        String sistemaNormalizado = normalizarSistemaRequerido(sistema);

        ConfiguracionSistemaExternoDTO encontrada = configuracionRepository
                .buscarConfiguracionPorSistema(sistemaNormalizado)
                .orElseThrow(() -> new IntegracionExternaException(
                        "No existe configuración registrada para el sistema externo [" + sistemaNormalizado + "]"));

        registrarAuditoria(administradorId, "N/A", "CONSULTA_CONFIGURACION_INTEGRACION",
                "INTEGRACION_" + sistemaNormalizado, "CONSOLA_ADMIN");
        return enmascararCredencial(encontrada);
    }

    @Override
    public List<ConfiguracionSistemaExternoDTO> listarConfiguracionesSistemasExternos(String administradorId) {
        exigirRol(administradorId, Set.of(RolUsuario.ADMIN_SISTEMA), "PANEL_INTEGRACIONES");

        List<ConfiguracionSistemaExternoDTO> configs = configuracionRepository.listarConfiguraciones();
        List<ConfiguracionSistemaExternoDTO> sanitizadas = new ArrayList<>(configs.size());
        for (ConfiguracionSistemaExternoDTO cfg : configs) {
            sanitizadas.add(enmascararCredencial(cfg));
        }
        registrarAuditoria(administradorId, "N/A", "CONSULTA_CONFIGURACIONES_INTEGRACION",
                "PANEL_INTEGRACIONES", "CONSOLA_ADMIN");
        return sanitizadas;
    }

    @Override
    public EstadoIntegracionDTO verificarEstadoSistemaExterno(String administradorId, String sistema) {
        exigirRol(administradorId, Set.of(RolUsuario.ADMIN_SISTEMA), "PANEL_INTEGRACIONES");
        String sistemaNormalizado = normalizarSistemaRequerido(sistema);
        return ejecutarHealthCheckSistema(administradorId, sistemaNormalizado);
    }

    @Override
    public List<EstadoIntegracionDTO> verificarEstadoTodosSistemasExternos(String administradorId) {
        exigirRol(administradorId, Set.of(RolUsuario.ADMIN_SISTEMA), "PANEL_INTEGRACIONES");
        List<EstadoIntegracionDTO> resultados = new ArrayList<>(SISTEMAS_SOPORTADOS.size());
        for (String sistema : SISTEMAS_SOPORTADOS) {
            resultados.add(ejecutarHealthCheckSistema(administradorId, sistema));
        }
        return resultados;
    }

    @Override
    public PacienteDTO sincronizarPacienteDesdeAdmision(String usuarioSolicitanteId, String cip) {
        exigirRol(usuarioSolicitanteId,
                Set.of(RolUsuario.ADMIN_SISTEMA, RolUsuario.ADMINISTRATIVO_ADMISION),
                "INTEGRACION_ADMISION");

        if (cip == null || cip.isBlank()) {
            registrarAuditoria(usuarioSolicitanteId, "N/A", "SINCRONIZACION_ADMISION_INVALIDA",
                    "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
            throw new IllegalArgumentException("El CIP del paciente es obligatorio para sincronizar con Admisión");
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
        registrarEstadoConectividad(SISTEMA_ADMISION, true, "OPERATIVO", latenciaMs, true,
                "Sincronización demográfica completada en " + latenciaMs + " ms");
        String pacienteAudit = (persistido.getId() != null && !persistido.getId().isBlank())
                ? persistido.getId() : cipLimpio;
        registrarAuditoria(usuarioSolicitanteId, pacienteAudit, "SINCRONIZACION_ADMISION_OK",
                "INTEGRACION_ADMISION", "CONSOLA_ADMIN");
        return persistido;
    }

    @Override
    public PacienteDTO darAltaPaciente(PacienteDTO paciente) {
        throw new UnsupportedOperationException("Operación perteneciente a CU-12 (Gestión de Pacientes).");
    }

    @Override
    public PacienteDTO modificarPaciente(PacienteDTO paciente) {
        throw new UnsupportedOperationException("Operación perteneciente a CU-12 (Gestión de Pacientes).");
    }

    @Override
    public boolean darBajaLogicaPaciente(String pacienteId) {
        throw new UnsupportedOperationException("Operación perteneciente a CU-12 (Gestión de Pacientes).");
    }

    @Override
    public PacienteDTO obtenerPaciente(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El identificador o CIP del paciente es obligatorio");
        }
        return configuracionRepository.buscarPacienteSincronizado(pacienteId)
                .orElseThrow(() -> new IntegracionExternaException(
                        "No constan datos demográficos sincronizados para [" + pacienteId.trim() + "]"));
    }

    @Override
    public boolean verificarPermiso(String usuarioId, String accionRequerida) {
        if (usuarioId == null || usuarioId.isBlank() || accionRequerida == null || accionRequerida.isBlank()) {
            return false;
        }
        return autorizacionRepository.obtenerRolUsuario(usuarioId.trim())
                .map(rol -> PERMISOS_POR_ROL.getOrDefault(rol, Collections.emptySet())
                        .contains(accionRequerida.trim().toUpperCase(Locale.ROOT)))
                .orElse(false);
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

        if ((SISTEMA_PACS.equals(sistemaNormalizado) && pacsClient == null)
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

    private void exigirRol(String usuarioId, Set<RolUsuario> rolesPermitidos, String recurso) {
        String actor = (usuarioId == null || usuarioId.isBlank()) ? "ANONIMO" : usuarioId.trim();
        RolUsuario rol = autorizacionRepository.obtenerRolUsuario(actor).orElse(null);
        if (rol == null || !rolesPermitidos.contains(rol)) {
            registrarAuditoria(actor, "N/A", "ACCESO_DENEGADO_INTEGRACION", recurso, "CONSOLA_ADMIN");
            throw new AccesoDenegadoIntegracionException(
                    "RNF-05: Acceso denegado. La operación requiere rol autorizado " + rolesPermitidos);
        }
    }

    private void registrarAuditoria(String usuarioId, String pacienteId, String accion,
                                    String recurso, String ipOrigen) {
        auditoriaService.registrarAccesoClinico(usuarioId, pacienteId, accion, recurso, ipOrigen);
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
