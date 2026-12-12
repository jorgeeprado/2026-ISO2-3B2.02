package es.uclm.esi.iso2.sescam.usuarios.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.usuarios.dominio.AccesoDenegadoIntegracionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: IntegracionSistemasController (Capa Presentación CU-20 / RNF-05)")
class IntegracionSistemasControllerTest {

    @Mock
    private IUsuariosSeguridadService usuariosSeguridadServiceMock;

    private IntegracionSistemasController controller;
    private UsuarioDTO adminActivo;

    @BeforeEach
    void setUp() {
        controller = new IntegracionSistemasController(usuariosSeguridadServiceMock);
        adminActivo = new UsuarioDTO(
                "ADMIN-01", "admin.sescam", "Carlos", "de la Dueña",
                "admin@sescam.es", RolUsuario.ADMIN_SISTEMA, true);
    }

    @Test
    @DisplayName("Debe validar servicio no nulo en constructor")
    void testConstructorNulo() {
        assertThrows(NullPointerException.class, () -> new IntegracionSistemasController(null));
    }

    @Test
    @DisplayName("Debe permitir a ADMIN_SISTEMA configurar y consultar integraciones externas")
    void testOperacionesConfiguracionYMonitorizacionAdmin() {
        ConfiguracionSistemaExternoDTO cfg = new ConfiguracionSistemaExternoDTO(
                "CFG-SSO", "SSO", "https://sso.sescam.es/oauth", "OIDC", "cli", "********", 300, true, LocalDateTime.now());
        EstadoIntegracionDTO estado = new EstadoIntegracionDTO(
                "SSO", true, "OPERATIVO", 25L, true, "OK", LocalDateTime.now());
        PacienteDTO paciente = new PacienteDTO();
        paciente.setCip("CIP123456");

        when(usuariosSeguridadServiceMock.configurarSistemaExterno("ADMIN-01", cfg)).thenReturn(cfg);
        when(usuariosSeguridadServiceMock.obtenerConfiguracionSistemaExterno("ADMIN-01", "SSO")).thenReturn(cfg);
        when(usuariosSeguridadServiceMock.listarConfiguracionesSistemasExternos("ADMIN-01")).thenReturn(List.of(cfg));
        when(usuariosSeguridadServiceMock.verificarEstadoSistemaExterno("ADMIN-01", "SSO")).thenReturn(estado);
        when(usuariosSeguridadServiceMock.verificarEstadoTodosSistemasExternos("ADMIN-01")).thenReturn(List.of(estado));
        when(usuariosSeguridadServiceMock.sincronizarPacienteDesdeAdmision("ADMIN-01", "CIP123456")).thenReturn(paciente);

        assertSame(cfg, controller.configurarSistemaExterno(adminActivo, cfg));
        assertSame(cfg, controller.consultarConfiguracionSistema(adminActivo, "SSO"));
        assertEquals(1, controller.listarConfiguracionesSistemas(adminActivo).size());
        assertSame(estado, controller.comprobarSaludSistema(adminActivo, "SSO"));
        assertEquals(1, controller.comprobarSaludTodosSistemas(adminActivo).size());
        assertSame(paciente, controller.ejecutarSincronizacionManualAdmision(adminActivo, "CIP123456"));

        verify(usuariosSeguridadServiceMock).configurarSistemaExterno("ADMIN-01", cfg);
        verify(usuariosSeguridadServiceMock).obtenerConfiguracionSistemaExterno("ADMIN-01", "SSO");
        verify(usuariosSeguridadServiceMock).listarConfiguracionesSistemasExternos("ADMIN-01");
        verify(usuariosSeguridadServiceMock).verificarEstadoSistemaExterno("ADMIN-01", "SSO");
        verify(usuariosSeguridadServiceMock).verificarEstadoTodosSistemasExternos("ADMIN-01");
        verify(usuariosSeguridadServiceMock).sincronizarPacienteDesdeAdmision("ADMIN-01", "CIP123456");
    }

    @Test
    @DisplayName("RNF-05: Debe bloquear cualquier operación de administración a usuarios que no sean ADMIN_SISTEMA activos")
    void testAccesoDenegadoNoAdministradores() {
        UsuarioDTO medico = new UsuarioDTO("MED-1", "dr", "Jorge", "Prado", "j@s.es", RolUsuario.MEDICO, true);
        UsuarioDTO paciente = new UsuarioDTO("PAC-1", "pac", "Ana", "Gil", "a@s.es", RolUsuario.PACIENTE, true);
        UsuarioDTO administrativo = new UsuarioDTO("ADM-1", "adm", "Luis", "Paz", "l@s.es", RolUsuario.ADMINISTRATIVO_ADMISION, true);
        UsuarioDTO adminInactivo = new UsuarioDTO("ADMIN-2", "old", "Old", "Admin", "o@s.es", RolUsuario.ADMIN_SISTEMA, false);

        assertThrows(AccesoDenegadoIntegracionException.class, () -> controller.comprobarSaludTodosSistemas(null));
        assertThrows(AccesoDenegadoIntegracionException.class, () -> controller.comprobarSaludTodosSistemas(adminInactivo));
        assertThrows(AccesoDenegadoIntegracionException.class, () -> controller.comprobarSaludSistema(medico, "SSO"));
        assertThrows(AccesoDenegadoIntegracionException.class, () -> controller.listarConfiguracionesSistemas(paciente));
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> controller.consultarConfiguracionSistema(administrativo, "ADMISION"));
        assertThrows(AccesoDenegadoIntegracionException.class,
                () -> controller.ejecutarSincronizacionManualAdmision(medico, "CIP123"));

        verifyNoInteractions(usuariosSeguridadServiceMock);
    }

    @Test
    @DisplayName("Debe delegar autenticación SSO y verificación de permisos al servicio")
    void testAutenticacionYPermisos() {
        when(usuariosSeguridadServiceMock.autenticarUsuario("carlos", "TOK-1")).thenReturn(adminActivo);
        when(usuariosSeguridadServiceMock.verificarPermiso("ADMIN-01", "CONFIGURAR_INTEGRACION")).thenReturn(true);

        UsuarioDTO res = controller.autenticarConSsoCorporativo("carlos", "TOK-1");
        boolean permitido = controller.verificarPermisoUsuario("ADMIN-01", "CONFIGURAR_INTEGRACION");

        assertSame(adminActivo, res);
        assertTrue(permitido);
        verify(usuariosSeguridadServiceMock).autenticarUsuario("carlos", "TOK-1");
        verify(usuariosSeguridadServiceMock).verificarPermiso("ADMIN-01", "CONFIGURAR_INTEGRACION");
    }
}
