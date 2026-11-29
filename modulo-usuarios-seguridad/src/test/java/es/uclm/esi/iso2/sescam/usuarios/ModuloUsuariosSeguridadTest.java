package es.uclm.esi.iso2.sescam.usuarios;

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
import es.uclm.esi.iso2.sescam.usuarios.dominio.IntegracionSistemasService;
import es.uclm.esi.iso2.sescam.usuarios.dominio.SistemaExternoNoDisponibleException;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.AutorizacionIntegracionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.ConfiguracionIntegracionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.HceClientAdapter;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IAutorizacionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.IConfiguracionIntegracionRepository;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.PacsRisClientAdapter;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.SisAdmisionClientAdapter;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.SsoCorporativoClientAdapter;
import es.uclm.esi.iso2.sescam.usuarios.presentacion.IntegracionSistemasController;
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
@DisplayName("Pruebas de Integración de Módulo :: modulo-usuarios-seguridad (CU-20)")
class ModuloUsuariosSeguridadTest {

    @Mock
    private IAuditoriaService auditoriaServiceMock;

    @Test
    void testModuloUsuariosInitialized() {
        assertNotNull(RolUsuario.ADMIN_SISTEMA);
    }

    @Test
    @DisplayName("Flujo completo MVC CU-20: Autenticación SSO, Health-Check, Configuración y Sincronización Admisión")
    void testFlujoCompletoIntegracionSistemasExternos() {
        IConfiguracionIntegracionRepository configRepo = new ConfiguracionIntegracionRepositoryInMemory();
        IAutorizacionIntegracionRepository authRepo = new AutorizacionIntegracionRepositoryInMemory();

        ISsoClient ssoAdapter = new SsoCorporativoClientAdapter(configRepo);
        SisAdmisionClientAdapter admisionAdapter = new SisAdmisionClientAdapter(configRepo);
        IPacsClient pacsAdapter = new PacsRisClientAdapter(configRepo);
        IHceClient hceAdapter = new HceClientAdapter(configRepo);

        IUsuariosSeguridadService servicio = new IntegracionSistemasService(
                configRepo, authRepo, admisionAdapter, ssoAdapter, auditoriaServiceMock, pacsAdapter, hceAdapter);
        IntegracionSistemasController controller = new IntegracionSistemasController(servicio);

        // 1. Autenticación federada con SSO Corporativo (RNF-04 <= 300 ms)
        UsuarioDTO admin = controller.autenticarConSsoCorporativo("admin.sescam", "SSO-VALID-ADMIN");
        assertNotNull(admin);
        assertEquals(RolUsuario.ADMIN_SISTEMA, admin.getRol());

        // 2. Comprobación global de conectividad (health-check) de los 4 sistemas externos
        List<EstadoIntegracionDTO> panelSalud = controller.comprobarSaludTodosSistemas(admin);
        assertEquals(4, panelSalud.size());
        assertTrue(panelSalud.stream().allMatch(EstadoIntegracionDTO::isDisponible));

        // 3. Reconfiguración de endpoint y sincronización demográfica manual con Admisión
        ConfiguracionSistemaExternoDTO nuevaCfgAdm = new ConfiguracionSistemaExternoDTO(
                "CFG-ADMISION", "ADMISION", "https://his-v2.sescam.es/fhir", "HL7 FHIR R4",
                "sescam-adm", "nuevo-secreto", 2000, true, LocalDateTime.now());
        ConfiguracionSistemaExternoDTO guardada = controller.configurarSistemaExterno(admin, nuevaCfgAdm);
        assertEquals("https://his-v2.sescam.es/fhir", guardada.getEndpointUrl());
        assertEquals("********", guardada.getCredencial());

        PacienteDTO paciente = controller.ejecutarSincronizacionManualAdmision(admin, "CIP123456");
        assertEquals("María", paciente.getNombre());

        // 4. Resiliencia ante caída simulada de SisAdmision + auditoría inmutable (RNF-06)
        admisionAdapter.setSimularIndisponible(true);
        assertThrows(SistemaExternoNoDisponibleException.class,
                () -> controller.ejecutarSincronizacionManualAdmision(admin, "CIP123456"));

        List<EstadoIntegracionDTO> panelTrasFallo = controller.comprobarSaludTodosSistemas(admin);
        EstadoIntegracionDTO estadoAdmision = panelTrasFallo.stream()
                .filter(e -> "ADMISION".equals(e.getSistema()))
                .findFirst()
                .orElseThrow();
        assertFalse(estadoAdmision.isDisponible());
        assertEquals("INDISPONIBLE", estadoAdmision.getEstado());

        verify(auditoriaServiceMock, atLeast(7)).registrarAccesoClinico(
                anyString(), anyString(), anyString(), anyString(), anyString());
    }
}


