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
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IAutorizacionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IConfiguracionIntegracionRepository;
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
@DisplayName("Pruebas Unitarias :: IntegracionSistemasService (CU-20 / RNF-04 / RNF-05 / RNF-06 / RNF-09)")
class IntegracionSistemasServiceTest {

    @Mock
    private IConfiguracionIntegracionRepository configuracionRepositoryMock;

    @Mock
    private IAutorizacionIntegracionRepository autorizacionRepositoryMock;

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

    private IntegracionSistemasService service;

    @BeforeEach
    void setUp() {
        service = new IntegracionSistemasService(
                configuracionRepositoryMock,
                autorizacionRepositoryMock,
                sisAdmisionClientMock,
                ssoClientMock,
                auditoriaServiceMock,
                pacsClientMock,
                hceClientMock
        );
    }

    @Test
    @DisplayName("Debe validar dependencias obligatorias en constructor y soportar constructor de 5 parámetros")
    void testConstructoresYValidacionNulos() {
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                null, autorizacionRepositoryMock, sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock));
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                configuracionRepositoryMock, null, sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock));
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                configuracionRepositoryMock, autorizacionRepositoryMock, null, ssoClientMock, auditoriaServiceMock));
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                configuracionRepositoryMock, autorizacionRepositoryMock, sisAdmisionClientMock, null, auditoriaServiceMock));
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasService(
                configuracionRepositoryMock, autorizacionRepositoryMock, sisAdmisionClientMock, ssoClientMock, null));

        IntegracionSistemasService servicioMinimo = new IntegracionSistemasService(
                configuracionRepositoryMock, autorizacionRepositoryMock,
                sisAdmisionClientMock, ssoClientMock, auditoriaServiceMock);
        when(autorizacionRepositoryMock.obtenerRolUsuario("ADMIN-1")).thenReturn(Optional.of(RolUsuario.ADMIN_SISTEMA));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("PACS")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        EstadoIntegracionDTO estadoPacs = servicioMinimo.verificarEstadoSistemaExterno("ADMIN-1", "PACS");
        assertFalse(estadoPacs.isDisponible());
        assertEquals("NO_CONFIGURADO", estadoPacs.getEstado());
    }

    @Test
    @DisplayName("RNF-04 / RNF-06: Debe autenticar vía SSO dentro de <= 300 ms y registrar auditoría síncrona")
    void testAutenticarUsuarioSsoExitoso() {
        UsuarioDTO usuario = new UsuarioDTO(
                "USR-01", "carlos.duena", "Carlos", "de la Dueña",
                "carlos@sescam.es", RolUsuario.ADMIN_SISTEMA, true);
        ConfiguracionSistemaExternoDTO cfg = new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/token", "OIDC", "cli", "sec", 300, true, LocalDateTime.now());

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(cfg));
        when(ssoClientMock.validarTokenFederado("TOK-OK")).thenReturn(usuario);
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        UsuarioDTO res = service.autenticarUsuario("carlos.duena", "TOK-OK");

        assertNotNull(res);
        assertEquals("USR-01", res.getId());
        verify(autorizacionRepositoryMock).asignarRolUsuario("USR-01", RolUsuario.ADMIN_SISTEMA);
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "USR-01", "N/A", "AUTENTICACION_SSO_OK", "INTEGRACION_SSO", "PASARELA_SSO");
    }

    @Test
    @DisplayName("Debe rechazar parámetros nulos, conector deshabilitado y credenciales inválidas en SSO")
    void testAutenticarUsuarioSsoErroresValidacionYRechazo() {
        assertThrows(IllegalArgumentException.class, () -> service.autenticarUsuario(null, "TOK"));
        assertThrows(IllegalArgumentException.class, () -> service.autenticarUsuario("user", "  "));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ANONIMO", "N/A", "AUTENTICACION_SSO_INVALIDA", "INTEGRACION_SSO", "PASARELA_SSO");

        ConfiguracionSistemaExternoDTO cfgDeshabilitada = new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/token", "OIDC", "cli", "sec", 300, false, LocalDateTime.now());
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(cfgDeshabilitada));
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> service.autenticarUsuario("carlos", "TOK-1"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_BLOQUEADA", "INTEGRACION_SSO", "PASARELA_SSO");

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.empty());
        when(ssoClientMock.validarTokenFederado("TOK-BAD")).thenReturn(null);
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> service.autenticarUsuario("carlos", "TOK-BAD"));

        UsuarioDTO otroUsuario = new UsuarioDTO("U2", "otro", "Otro", "User", "o@s.es", RolUsuario.PACIENTE, true);
        when(ssoClientMock.validarTokenFederado("TOK-MISMATCH")).thenReturn(otroUsuario);
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> service.autenticarUsuario("carlos", "TOK-MISMATCH"));
    }

    @Test
    @DisplayName("RNF-04: Debe lanzar TimeoutIntegracionException si SSO supera 300 ms o devuelve timeout")
    void testAutenticarUsuarioSsoTimeoutYIndisponibilidad() {
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        when(ssoClientMock.validarTokenFederado("TOK-TIMEOUT")).thenThrow(
                new RuntimeException("Fallo en pasarela", new TimeoutException("Read timed out")));
        assertThrows(TimeoutIntegracionException.class,
                () -> service.autenticarUsuario("carlos", "TOK-TIMEOUT"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_TIMEOUT", "INTEGRACION_SSO", "PASARELA_SSO");

        when(ssoClientMock.validarTokenFederado("TOK-DOWN")).thenThrow(
                new IllegalStateException("Connection refused"));
        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> service.autenticarUsuario("carlos", "TOK-DOWN"));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "carlos", "N/A", "AUTENTICACION_SSO_FALLO", "INTEGRACION_SSO", "PASARELA_SSO");

        UsuarioDTO lento = new UsuarioDTO("U3", null, "Ana", "Ruiz", "ana@sescam.es", RolUsuario.MEDICO, true);
        when(ssoClientMock.validarTokenFederado("TOK-LENTO")).thenAnswer(inv -> {
            Thread.sleep(320L);
            return lento;
        });
        assertThrows(TimeoutIntegracionException.class,
                () -> service.autenticarUsuario("ana.ruiz", "TOK-LENTO"));
    }

    @Test
    @DisplayName("RNF-05 / RNF-04 / RNF-06: Solo ADMIN_SISTEMA puede configurar y consultar sistemas externos")
    void testConfiguracionSistemasExternosRbacYValidaciones() {
        when(autorizacionRepositoryMock.obtenerRolUsuario("ADMIN-1")).thenReturn(Optional.of(RolUsuario.ADMIN_SISTEMA));
        when(autorizacionRepositoryMock.obtenerRolUsuario("MED-1")).thenReturn(Optional.of(RolUsuario.MEDICO));

        ConfiguracionSistemaExternoDTO input = new ConfiguracionSistemaExternoDTO(
                null, "sso_corporativo", "https://sso.sescam.es/oauth", "OIDC",
                "client-id", "mi-secreto-privado", 250, true, null);

        when(configuracionRepositoryMock.guardarConfiguracion(any())).thenAnswer(inv -> inv.getArgument(0));

        ConfiguracionSistemaExternoDTO guardada = service.configurarSistemaExterno("ADMIN-1", input);
        assertEquals("SSO", guardada.getSistema());
        assertEquals("********", guardada.getCredencial());
        assertEquals(250, guardada.getTimeoutMs());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ADMIN-1", "N/A", "CONFIGURACION_SISTEMA_EXTERNO", "INTEGRACION_SSO", "CONSOLA_ADMIN");

        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("SSO")).thenReturn(Optional.of(input));
        ConfiguracionSistemaExternoDTO consultada = service.obtenerConfiguracionSistemaExterno("ADMIN-1", "SSO");
        assertEquals("********", consultada.getCredencial());

        when(configuracionRepositoryMock.listarConfiguraciones()).thenReturn(List.of(input));
        List<ConfiguracionSistemaExternoDTO> lista = service.listarConfiguracionesSistemasExternos("ADMIN-1");
        assertEquals(1, lista.size());
        assertEquals("********", lista.get(0).getCredencial());

        // Rechazo RNF-05 para no administrador
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> service.configurarSistemaExterno("MED-1", input));
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "MED-1", "N/A", "ACCESO_DENEGADO_INTEGRACION", "PANEL_INTEGRACIONES", "CONSOLA_ADMIN");

        // Rechazo RNF-04 SSO > 300 ms, URL inválida y sistema no soportado
        ConfiguracionSistemaExternoDTO ssoExcedido = new ConfiguracionSistemaExternoDTO(
                null, "SSO", "https://sso.sescam.es/oauth", "OIDC", "c", "s", 500, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> service.configurarSistemaExterno("ADMIN-1", ssoExcedido));

        ConfiguracionSistemaExternoDTO urlInvalida = new ConfiguracionSistemaExternoDTO(
                null, "ADMISION", "url-sin-esquema", "HL7", "c", "s", 1000, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> service.configurarSistemaExterno("ADMIN-1", urlInvalida));

        ConfiguracionSistemaExternoDTO sistemaDesconocido = new ConfiguracionSistemaExternoDTO(
                null, "OTRO_DESCONOCIDO", "https://x.es", "HTTP", "c", "s", 1000, true, null);
        assertThrows(IllegalArgumentException.class,
                () -> service.configurarSistemaExterno("ADMIN-1", sistemaDesconocido));
    }

    @Test
    @DisplayName("Debe ejecutar health-check resiliente sobre todos los sistemas externos aunque alguno falle")
    void testHealthCheckTodosLosSistemasResiliente() {
        when(autorizacionRepositoryMock.obtenerRolUsuario("ADMIN-1")).thenReturn(Optional.of(RolUsuario.ADMIN_SISTEMA));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema(anyString())).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        when(ssoClientMock.validarTokenFederado("HEALTH_CHECK_TOKEN"))
                .thenReturn(new UsuarioDTO("PROBE", "probe", "Probe", "SSO", "p@s.es", RolUsuario.ADMIN_SISTEMA, true));
        when(sisAdmisionClientMock.sincronizarCensoPaciente("HEALTH_CHECK_CIP"))
                .thenThrow(new IllegalStateException("Error de socket HL7"));
        when(pacsClientMock.validarEstudioDicom("1.2.840.HEALTH.CHECK")).thenReturn(false);
        when(hceClientMock.consultarAntecedentesAlergiasHce("HEALTH_CHECK_CIP"))
                .thenThrow(new RuntimeException("Timeout FHIR HCE"));

        List<EstadoIntegracionDTO> panel = service.verificarEstadoTodosSistemasExternos("ADMIN-1");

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
        when(autorizacionRepositoryMock.obtenerRolUsuario("ADMIN-1")).thenReturn(Optional.of(RolUsuario.ADMIN_SISTEMA));
        when(autorizacionRepositoryMock.obtenerRolUsuario("PAC-1")).thenReturn(Optional.of(RolUsuario.PACIENTE));
        when(configuracionRepositoryMock.buscarConfiguracionPorSistema("ADMISION")).thenReturn(Optional.empty());
        when(configuracionRepositoryMock.guardarEstadoIntegracion(any())).thenAnswer(inv -> inv.getArgument(0));

        PacienteDTO pacienteCenso = new PacienteDTO("P-100", "CIP999", "11223344A",
                "Lucía", "Fernández", LocalDate.of(1992, 8, 20), "600112233", "lucia@sescam.es", true);
        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP999")).thenReturn(pacienteCenso);
        when(configuracionRepositoryMock.guardarPacienteSincronizado(pacienteCenso)).thenReturn(pacienteCenso);

        PacienteDTO resultado = service.sincronizarPacienteDesdeAdmision("ADMIN-1", "cip999");
        assertNotNull(resultado);
        assertEquals("P-100", resultado.getId());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "ADMIN-1", "P-100", "SINCRONIZACION_ADMISION_OK", "INTEGRACION_ADMISION", "CONSOLA_ADMIN");

        when(configuracionRepositoryMock.buscarPacienteSincronizado("CIP999")).thenReturn(Optional.of(pacienteCenso));
        assertEquals("Lucía", service.obtenerPaciente("CIP999").getNombre());

        // Control de acceso para rol PACIENTE
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> service.sincronizarPacienteDesdeAdmision("PAC-1", "CIP999"));

        // Timeout y caída externa en Admisión
        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-TIMEOUT"))
                .thenThrow(new TimeoutIntegracionException("Timeout HL7 ADT"));
        assertThrows(TimeoutIntegracionException.class,
                () -> service.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-TIMEOUT"));

        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-DOWN"))
                .thenThrow(new IllegalStateException("HIS offline"));
        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> service.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-DOWN"));

        when(sisAdmisionClientMock.sincronizarCensoPaciente("CIP-404")).thenReturn(null);
        assertThrows(IntegracionExternaException.class,
                () -> service.sincronizarPacienteDesdeAdmision("ADMIN-1", "CIP-404"));
    }

    @Test
    @DisplayName("RN-05 / RNF-05: Debe verificar herencia funcional MEDICO -> PACIENTE y restringir administración")
    void testVerificarPermisosRbacYHerenciaRN05() {
        when(autorizacionRepositoryMock.obtenerRolUsuario("MED-1")).thenReturn(Optional.of(RolUsuario.MEDICO));
        when(autorizacionRepositoryMock.obtenerRolUsuario("PAC-1")).thenReturn(Optional.of(RolUsuario.PACIENTE));
        when(autorizacionRepositoryMock.obtenerRolUsuario("ADMIN-1")).thenReturn(Optional.of(RolUsuario.ADMIN_SISTEMA));

        assertTrue(service.verificarPermiso("MED-1", "PRESCRIBIR_PRUEBA"));
        assertTrue(service.verificarPermiso("MED-1", "CONSULTAR_CITAS")); // RN-05 heredado de PACIENTE
        assertFalse(service.verificarPermiso("MED-1", "CONFIGURAR_INTEGRACION")); // RNF-05
        assertTrue(service.verificarPermiso("PAC-1", "FIRMAR_CONSENTIMIENTO"));
        assertFalse(service.verificarPermiso("PAC-1", "PRESCRIBIR_PRUEBA"));
        assertTrue(service.verificarPermiso("ADMIN-1", "CONFIGURAR_INTEGRACION"));
        assertFalse(service.verificarPermiso(null, "CONFIGURAR_INTEGRACION"));
        assertFalse(service.verificarPermiso("ADMIN-1", "  "));

        assertThrows(UnsupportedOperationException.class, () -> service.darAltaPaciente(new PacienteDTO()));
        assertThrows(UnsupportedOperationException.class, () -> service.modificarPaciente(new PacienteDTO()));
        assertThrows(UnsupportedOperationException.class, () -> service.darBajaLogicaPaciente("P-1"));
    }
}
