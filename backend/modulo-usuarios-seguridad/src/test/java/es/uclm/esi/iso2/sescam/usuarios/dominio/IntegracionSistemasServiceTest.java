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
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IConfiguracionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IPacienteRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: IntegracionSistemasService y UsuariosSeguridadService CU-20 (RNF-04 / RNF-05 / RNF-06 / RNF-09)")
class IntegracionSistemasServiceTest {

    @Mock
    private IConfiguracionIntegracionRepository configuracionRepositoryMock;

    @Mock
    private IUsuarioRepository usuarioRepositoryMock;

    @Mock
    private IPacienteRepository pacienteRepositoryMock;

    @Mock
    private ISisAdmisionClient sisAdmisionClientMock;

    @Mock
    private ISsoClient ssoClientMock;

    @Mock
    private IAuditoriaService auditoriaServiceMock;

    @Mock
    private IPacsClient pacsClientMock;

    @Mock
    private IHceClient hceClientMock;

    private IntegracionSistemasService integracionService;
    private IUsuariosSeguridadService servicioUnificado;

    @BeforeEach
    void setUp() {
        integracionService = new IntegracionSistemasService(
                configuracionRepositoryMock,
                usuarioRepositoryMock,
                pacienteRepositoryMock,
                sisAdmisionClientMock,
                ssoClientMock,
                auditoriaServiceMock,
                pacsClientMock,
                hceClientMock
        );
        servicioUnificado = new UsuariosSeguridadService(
                usuarioRepositoryMock,
                pacienteRepositoryMock,
                configuracionRepositoryMock,
                ssoClientMock,
                sisAdmisionClientMock,
                pacsClientMock,
                hceClientMock,
                auditoriaServiceMock
        );
    }

    @Test
    @DisplayName("Debe validar dependencias obligatorias en constructor y soportar constructor mínimo de 5 parámetros")
    void testConstructoresYValidacionNulos() {
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                null, usuarioRepositoryMock, sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock));
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                configuracionRepositoryMock, null, sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock));

        IntegracionSistemasService servicioMinimo = new IntegracionSistemasService(
                configuracionRepositoryMock, usuarioRepositoryMock,
                sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock);
        UsuarioDTO admin = new UsuarioDTO("ADMIN-1", "admin", "Admin", "Sys", "a@s.es", RolUsuario.ADMIN_SISTEMA, true);
        when(usuarioRepositoryMock.buscarPorId("ADMIN-1")).thenReturn(Optional.of(admin));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("PACS")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        EstadoIntegracionDTO estadoPacs = servicioMinimo.verificarEstadoSistemaExterno("ADMIN-1", "PACS");
        assertFalse(estadoPacs.isDisponible());
        assertEquals("NO_CONFIGURADO", estadoPacs.getEstado());
    }

    @Test
    @DisplayName("RNF-04 / RNF-06: Debe autenticar vía SSO dentro de <= 300 ms, guardar usuario y auditar")
    void testAutenticarUsuarioSsoExitoso() {
        UsuarioDTO usuario = new UsuarioDTO(
                "USR-01", "carlos.duena", "Carlos", "de la Dueña",
                "carlos@sescam.es", RolUsuario.ADMIN_SISTEMA, true);
        ConfiguracionSistemaExternoDTO cfg = new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/token", "OIDC", "cli", "sec", 300, true, LocalDateTime.now());

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(cfg));
        when(ssoClientMock.validarTokenFederado("TOK-OK")).thenReturn(usuario);
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepositoryMock.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        UsuarioDTO res = servicioUnificado.autenticarUsuario("carlos.duena", "TOK-OK");

        assertNotNull(res);
        assertEquals("USR-01", res.getId());
        verify(usuarioRepositoryMock).guardar(usuario);
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "SISTEMA_SEGURIDAD", "USR-01", "LOGIN_SSO_EXITOSO", "SSO_CORPORATIVO", "127.0.0.1");
    }

    @Test
    @DisplayName("Debe rechazar parámetros nulos, conector deshabilitado y credenciales inválidas en SSO")
    void testAutenticarUsuarioSsoErroresValidacionYRechazo() {
        assertThrows(IllegalArgumentException.class, () -> servicioUnificado.autenticarUsuario(null, "TOK"));
        assertThrows(IllegalArgumentException.class, () -> servicioUnificado.autenticarUsuario("user", "  "));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ANONIMO", "N/A", "AUTENTICACION_SSO_INVALIDA", "INTEGRACION_SSO", "PASARELA_SSO");

        ConfiguracionSistemaExternoDTO cfgDeshabilitada = new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/token", "OIDC", "cli", "sec", 300, false, LocalDateTime.now());
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(cfgDeshabilitada));
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-1"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_BLOQUEADA", "INTEGRACION_SSO", "PASARELA_SSO");

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.empty());
        when(ssoClientMock.validarTokenFederado("TOK-BAD")).thenReturn(null);
        assertThrows(AutenticacionException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-BAD"));

        UsuarioDTO otroUsuario = new UsuarioDTO("U2", "otro", "Otro", "User", "o@s.es", RolUsuario.PACIENTE, true);
        when(ssoClientMock.validarTokenFederado("TOK-MISMATCH")).thenReturn(otroUsuario);
        assertThrows(AutenticacionException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-MISMATCH"));

        UsuarioDTO inactivo = new UsuarioDTO("U3", "carlos", "Carlos", "User", "c@s.es", RolUsuario.PACIENTE, false);
        when(ssoClientMock.validarTokenFederado("TOK-INACT")).thenReturn(inactivo);
        assertThrows(AutenticacionException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-INACT"));
    }

    @Test
    @DisplayName("RNF-04: Debe lanzar TimeoutIntegracionException si SSO supera 300 ms o devuelve timeout")
    void testAutenticarUsuarioSsoTimeoutEIndisponibilidad() {
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        when(ssoClientMock.validarTokenFederado("TOK-TIMEOUT")).thenThrow(
                new RuntimeException("Fallo en pasarela", new TimeoutException("Read timed out")));
        assertThrows(TimeoutIntegracionException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-TIMEOUT"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_TIMEOUT", "INTEGRACION_SSO", "PASARELA_SSO");

        when(ssoClientMock.validarTokenFederado("TOK-DOWN")).thenThrow(
                new IllegalStateException("Connection refused"));
        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> servicioUnificado.autenticarUsuario("carlos", "TOK-DOWN"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_FALLO", "INTEGRACION_SSO", "PASARELA_SSO");

        UsuarioDTO lento = new UsuarioDTO(null, "ana.ruiz", "Ana", "Ruiz", "ana@sescam.es", RolUsuario.MEDICO, true);
        when(ssoClientMock.validarTokenFederado("TOK-LENTO")).thenAnswer(inv -> {
            Thread.sleep(320L);
            return lento;
        });
        assertThrows(TimeoutIntegracionException.class,
                () -> servicioUnificado.autenticarUsuario("ana.ruiz", "TOK-LENTO"));
    }

    @Test
    @DisplayName("RNF-05 / RNF-04 / RNF-06: Solo ADMIN_SISTEMA puede configurar y consultar sistemas externos")
    void testConfiguracionSistemasExternosRbacYValidaciones() {
        UsuarioDTO admin = new UsuarioDTO("ADMIN-1", "admin", "Admin", "Sys", "a@s.es", RolUsuario.ADMIN_SISTEMA, true);
        UsuarioDTO medico = new UsuarioDTO("MED-1", "med", "Med", "One", "m@s.es", RolUsuario.MEDICO, true);
        when(usuarioRepositoryMock.buscarPorId("ADMIN-1")).thenReturn(Optional.of(admin));
        when(usuarioRepositoryMock.buscarPorId("MED-1")).thenReturn(Optional.of(medico));

        ConfiguracionSistemaExternoDTO input = new ConfiguracionSistemaExternoDTO(
                null, "sso_corporativo", "https://sso.sescam.es/oauth", "OIDC",
                "client-id", "mi-secreto-privado", 250, true, null);

        when(configuracionRepositoryMock.guardarConfiguracion(any())).thenAnswer(inv -> inv.getArgument(0));

        ConfiguracionSistemaExternoDTO guardada = servicioUnificado.configurarSistemaExterno("ADMIN-1", input);
        assertEquals("SSO", guardada.getSistema());
        assertEquals("********", guardada.getCredencial());
        assertEquals(250, guardada.getTimeoutMs());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ADMIN-1", "N/A", "CONFIGURACION_SISTEMA_EXTERNO", "INTEGRACION_SSO", "CONSOLA_ADMIN");

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(input));
        ConfiguracionSistemaExternoDTO consultada = servicioUnificado.obtenerConfiguracionSistemaExterno("ADMIN-1", "SSO");
        assertEquals("********", consultada.getCredencial());

        when(configuracionRepositoryMock.listarConfiguraciones()).thenReturn(List.of(input));
        List<ConfiguracionSistemaExternoDTO> lista = servicioUnificado.listarConfiguracionesSistemasExternos("ADMIN-1");
        assertEquals(1, lista.size());
        assertEquals("********", lista.get(0).getCredencial());

        // Rechazo RNF-05 para no administrador
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> servicioUnificado.configurarSistemaExterno("MED-1", input));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "MED-1", "N/A", "ACCESO_DENEGADO_INTEGRACION", "PANEL_INTEGRACIONES", "CONSOLA_ADMIN");

        // Rechazo RNF-04 SSO > 300 ms, URL inválida y sistema no soportado
        ConfiguracionSistemaExternoDTO ssoExcedido = new ConfiguracionSistemaExternoDTO(
                null, "SSO", "https://sso.sescam.es/oauth", "OIDC", "c", "s", 500, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> servicioUnificado.configurarSistemaExterno("ADMIN-1", ssoExcedido));

        ConfiguracionSistemaExternoDTO urlInvalida = new ConfiguracionSistemaExternoDTO(
                null, "ADMISION", "url-sin-esquema", "HL7", "c", "s", 1000, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> servicioUnificado.configurarSistemaExterno("ADMIN-1", urlInvalida));

        ConfiguracionSistemaExternoDTO sistemaDesconocido = new ConfiguracionSistemaExternoDTO(
                null, "OTRO_DESCONOCIDO", "https://x.es", "HTTP", "c", "s", 1000, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> servicioUnificado.configurarSistemaExterno("ADMIN-1", sistemaDesconocido));
    }

    @Test
    @DisplayName("Debe ejecutar health-check resiliente sobre todos los sistemas externos aunque alguno falle")
    void testHealthCheckTodosLosSistemasResiliente() {
        UsuarioDTO admin = new UsuarioDTO("ADMIN-1", "admin", "Admin", "Sys", "a@s.es", RolUsuario.ADMIN_SISTEMA, true);
        when(usuarioRepositoryMock.buscarPorId("ADMIN-1")).thenReturn(Optional.of(admin));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema(anyString())).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        when(ssoClientMock.validarTokenFederado("HEALTH_CHECK_TOKEN"))
                .thenReturn(new UsuarioDTO("PROBE", "probe", "Probe", "SSO", "p@s.es", RolUsuario.ADMIN_SISTEMA, true));
        when(sisAdmisionClientMock.sincronizarCensoPaciente("HEALTH_CHECK_CIP"))
                .thenThrow(new IllegalStateException("Error de socket HL7"));
        when(pacsClientMock.validarEstudioDicom("1.2.840.HEALTH.CHECK")).thenReturn(false);
        when(hceClientMock.consultarAntecedentesAlergiasHce("HEALTH_CHECK_CIP"))
                .thenThrow(new RuntimeException("Timeout FHIR HCE"));

        List<EstadoIntegracionDTO> panel = servicioUnificado.verificarEstadoTodosSistemasExternos("ADMIN-1");

        assertEquals(4, panel.size());
        assertEquals("OPERATIVO", panel.get(0).getEstado());
        assertTrue(panel.get(0).isDisponible());
        assertEquals("INDISPONIBLE", panel.get(1).getEstado());
        assertFalse(panel.get(1).isDisponible());
        assertEquals("DEGRADADO", panel.get(2).getEstado());
        assertFalse(panel.get(2).isDisponible());
        assertEquals("TIMEOUT", panel.get(3).getEstado());
        assertFalse(panel.get(3).isDisponible());

        verify(auditoriaServiceMock, times(1)).registrarAccesoClinico(
                "ADMIN-1", "N/A", "HEALTH_CHECK_OK", "INTEGRACION_SSO", "CONSOLA_ADMIN");
        verify(auditoriaServiceMock, times(3)).registrarAccesoClinico(
                eq("ADMIN-1"), eq("N/A"), eq("HEALTH_CHECK_FALLO"), anyString(), eq("CONSOLA_ADMIN"));
    }

    @Test
    @DisplayName("Debe sincronizar paciente desde Admisión y manejar fallos, timeouts y control de acceso")
    void testSincronizarPacienteDesdeAdmision() {
        UsuarioDTO admin = new UsuarioDTO("ADMIN-1", "admin", "Admin", "Sys", "a@s.es", RolUsuario.ADMIN_SISTEMA, true);
        UsuarioDTO pacienteUser = new UsuarioDTO("PAC-1", "pac", "Ana", "Gil", "p@s.es", RolUsuario.PACIENTE, true);
        when(usuarioRepositoryMock.buscarPorId("ADMIN-1")).thenReturn(Optional.of(admin));
        when(usuarioRepositoryMock.buscarPorId("PAC-1")).thenReturn(Optional.of(pacienteUser));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("ADMISION")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        PacienteDTO pacienteCenso = new PacienteDTO("P-100", "CIP999", "11223344A",
                "Lucía", "Fernández", LocalDate.of(1992, 8, 20), "600112233", "lucia@sescam.es", true);
        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP999")).thenReturn(pacienteCenso);
        when(configuracionRepositoryMock.guardarPacienteSincronizado(pacienteCenso)).thenReturn(pacienteCenso);
        when(pacienteRepositoryMock.guardar(pacienteCenso)).thenReturn(pacienteCenso);

        PacienteDTO resultado = servicioUnificado.sincronizarPacienteDesdeAdmision("ADMIN-1", "cip999");
        assertNotNull(resultado);
        assertEquals("P-100", resultado.getId());
        verify(pacienteRepositoryMock).guardar(pacienteCenso);
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ADMIN-1", "P-100", "SINCRONIZACION_ADMISION_OK", "INTEGRACION_ADMISION", "CONSOLA_ADMIN");

        when(pacienteRepositoryMock.buscarPorIdOCip("CIP999")).thenReturn(Optional.of(pacienteCenso));
        assertEquals("Lucía", servicioUnificado.obtenerPaciente("CIP999").getNombre());

        // Control de acceso para rol PACIENTE
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> servicioUnificado.sincronizarPacienteDesdeAdmision("PAC-1", "CIP999"));

        // Timeout y caída externa en Admisión
        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-TIMEOUT"))
                .thenThrow(new TimeoutIntegracionException("Timeout HL7 ADT"));
        assertThrows(TimeoutIntegracionException.class,
                () -> servicioUnificado.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-TIMEOUT"));

        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-DOWN"))
                .thenThrow(new IllegalStateException("HIS offline"));
        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> servicioUnificado.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-DOWN"));

        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-404")).thenReturn(null);
        assertThrows(IntegracionExternaException.class,
                () -> servicioUnificado.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-404"));
    }

    @Test
    @DisplayName("Servicio unificado cubre CU-12, CU-18 y CU-20 sobre la misma instancia sin UnsupportedOperationException")
    void testServicioUnificadoCubreCu12Cu18YCu20() {
        UsuarioDTO medico = new UsuarioDTO("MED-1", "med", "Med", "One", "m@s.es", RolUsuario.MEDICO, true);
        UsuarioDTO paciente = new UsuarioDTO("PAC-1", "pac", "Pac", "One", "p@s.es", RolUsuario.PACIENTE, true);
        UsuarioDTO adminAdm = new UsuarioDTO("ADM-1", "adm", "Adm", "One", "ad@s.es", RolUsuario.ADMINISTRATIVO_ADMISION, true);
        UsuarioDTO adminSys = new UsuarioDTO("ADMIN-1", "admin", "Admin", "Sys", "a@s.es", RolUsuario.ADMIN_SISTEMA, true);

        when(usuarioRepositoryMock.buscarPorId("MED-1")).thenReturn(Optional.of(medico));
        when(usuarioRepositoryMock.buscarPorId("PAC-1")).thenReturn(Optional.of(paciente));
        when(usuarioRepositoryMock.buscarPorId("ADM-1")).thenReturn(Optional.of(adminAdm));
        when(usuarioRepositoryMock.buscarPorId("ADMIN-1")).thenReturn(Optional.of(adminSys));

        // RBAC unificado (CU-18 + CU-04 + CU-20)
        assertTrue(servicioUnificado.verificarPermiso("MED-1", "REGISTRAR_REALIZACION_PRUEBA"));
        assertTrue(servicioUnificado.verificarPermiso("MED-1", "REGISTRAR_INCIDENCIA"));
        assertTrue(servicioUnificado.verificarPermiso("MED-1", "CONSULTAR_CITA"));
        assertTrue(servicioUnificado.verificarPermiso("MED-1", "REALIZAR_ENCUESTA"));
        assertFalse(servicioUnificado.verificarPermiso("MED-1", "SUPERVISAR_CONECTORES"));
        assertTrue(servicioUnificado.verificarPermiso("PAC-1", "REALIZAR_ENCUESTA"));
        assertTrue(servicioUnificado.verificarPermiso("ADM-1", "GESTION_LISTA_ESPERA"));
        assertTrue(servicioUnificado.verificarPermiso("ADM-1", "SINCRONIZAR_ADMISION"));
        assertTrue(servicioUnificado.verificarPermiso("ADMIN-1", "SUPERVISAR_CONECTORES"));

        // CU-12 en la misma instancia (sin UnsupportedOperationException)
        PacienteDTO nuevo = new PacienteDTO(null, "CIP777", "44556677K", "Rosa", "Díaz",
                LocalDate.of(1990, 5, 20), "600777888", "rosa@sescam.es", true);
        when(pacienteRepositoryMock.existePorDni("44556677K")).thenReturn(false);
        when(pacienteRepositoryMock.existePorCip("CIP777")).thenReturn(false);
        when(pacienteRepositoryMock.guardar(any())).thenAnswer(inv -> inv.getArgument(0));
        PacienteDTO creado = servicioUnificado.darAltaPaciente(nuevo);
        assertTrue(creado.isActivo());

        when(pacienteRepositoryMock.buscarPorIdOCip(creado.getId())).thenReturn(Optional.of(creado));
        creado.setTelefono("699000111");
        assertEquals("699000111", servicioUnificado.modificarPaciente(creado).getTelefono());
        assertTrue(servicioUnificado.darBajaLogicaPaciente(creado.getId()));
        assertFalse(creado.isActivo());
    }
}
