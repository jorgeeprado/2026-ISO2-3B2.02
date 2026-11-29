package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import es.uclm.esi.iso2.sescam.common.dto.EstadoIntegracionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias :: Capa de Persistencia y Adaptadores Simulados (CU-20)")
class PersistenciaEIntegracionAdaptersTest {

    private ConfiguracionIntegracionRepositoryInMemory configRepo;
    private AutorizacionIntegracionRepositoryInMemory authRepo;

    @BeforeEach
    void setUp() {
        configRepo = new ConfiguracionIntegracionRepositoryInMemory();
        authRepo = new AutorizacionIntegracionRepositoryInMemory();
    }

    @Test
    @DisplayName("Debe inicializar configuraciones base, guardar estados, pacientes sincronizados y limpiar repositorio")
    void testRepositoriosEnMemoria() {
        List<ConfiguracionSistemaExternoDTO> iniciales = configRepo.listarConfiguraciones();
        assertEquals(4, iniciales.size());
        assertTrue(configRepo.buscarConfiguracionPorSistema("sso").isPresent());

        EstadoIntegracionDTO estado = new EstadoIntegracionDTO(
                "sso", true, "OPERATIVO", 20L, true, "OK", LocalDateTime.now());
        configRepo.guardarEstadoIntegracion(estado);
        assertTrue(configRepo.buscarUltimoEstadoPorSistema("SSO").isPresent());
        assertEquals(1, configRepo.listarUltimosEstados().size());

        PacienteDTO paciente = new PacienteDTO("P-20", "CIP2020", "99887766C",
                "Elena", "Gómez", LocalDate.of(1995, 3, 10), "600999888", "elena@sescam.es", true);
        configRepo.guardarPacienteSincronizado(paciente);
        assertTrue(configRepo.buscarPacienteSincronizado("P-20").isPresent());
        assertTrue(configRepo.buscarPacienteSincronizado("cip2020").isPresent());
        assertTrue(configRepo.buscarPacienteSincronizado("   ").isEmpty());

        authRepo.asignarRolUsuario("ADMIN-1", RolUsuario.ADMIN_SISTEMA);
        assertEquals(RolUsuario.ADMIN_SISTEMA, authRepo.obtenerRolUsuario("ADMIN-1").orElseThrow());
        authRepo.limpiar();
        assertTrue(authRepo.obtenerRolUsuario("ADMIN-1").isEmpty());

        assertThrows(IllegalArgumentException.class, () -> configRepo.guardarConfiguracion(null));
        assertThrows(IllegalArgumentException.class, () -> configRepo.guardarEstadoIntegracion(null));
        assertThrows(IllegalArgumentException.class, () -> configRepo.guardarPacienteSincronizado(null));
        assertThrows(IllegalArgumentException.class, () -> authRepo.asignarRolUsuario(" ", RolUsuario.PACIENTE));
        assertThrows(IllegalArgumentException.class, () -> authRepo.asignarRolUsuario("U1", null));

        configRepo.limpiar();
        assertTrue(configRepo.listarConfiguraciones().isEmpty());
        assertTrue(configRepo.listarUltimosEstados().isEmpty());
    }

    @Test
    @DisplayName("Debe simular respuestas exitosas, deshabilitación, indisponibilidad y timeout en los 4 adaptadores")
    void testAdaptadoresHospitalariosSimulados() {
        SsoCorporativoClientAdapter ssoAdapter = new SsoCorporativoClientAdapter(configRepo);
        SisAdmisionClientAdapter admisionAdapter = new SisAdmisionClientAdapter(configRepo);
        PacsRisClientAdapter pacsAdapter = new PacsRisClientAdapter(configRepo);
        HceClientAdapter hceAdapter = new HceClientAdapter(configRepo);

        assertNotNull(ssoAdapter.validarTokenFederado("SSO-VALID-ADMIN"));
        assertNull(ssoAdapter.validarTokenFederado(" "));
        assertNotNull(admisionAdapter.sincronizarCensoPaciente("CIP123456"));
        assertTrue(pacsAdapter.validarEstudioDicom(PacsRisClientAdapter.HEALTH_CHECK_UID));
        assertTrue(pacsAdapter.recuperarSerieDicom(PacsRisClientAdapter.HEALTH_CHECK_UID).length > 0);
        assertEquals("HCE_OPERATIVA", hceAdapter.consultarAntecedentesAlergiasHce(HceClientAdapter.HEALTH_CHECK_CIP));

        // Registro de fixtures personalizados
        ssoAdapter.registrarTokenValido("TOK-CUSTOM", new UsuarioDTO(
                "U-C", "custom", "Custom", "User", "c@s.es", RolUsuario.MEDICO, true));
        assertEquals("U-C", ssoAdapter.validarTokenFederado("TOK-CUSTOM").getId());

        pacsAdapter.registrarEstudioDicom("1.2.3.4");
        assertTrue(pacsAdapter.validarEstudioDicom("1.2.3.4"));

        hceAdapter.registrarAntecedentes("CIP123456", "Sin alergias");
        assertEquals("Sin alergias", hceAdapter.consultarAntecedentesAlergiasHce("CIP123456"));

        // Simulación de indisponibilidad y timeout
        ssoAdapter.setSimularIndisponible(true);
        assertThrows(IllegalStateException.class, () -> ssoAdapter.validarTokenFederado("SSO-VALID-ADMIN"));
        ssoAdapter.setSimularIndisponible(false);

        admisionAdapter.setSimularTimeout(true);
        assertThrows(IllegalStateException.class, () -> admisionAdapter.sincronizarCensoPaciente("CIP123456"));
        admisionAdapter.setSimularTimeout(false);

        assertThrows(IllegalArgumentException.class, () -> ssoAdapter.setLatenciaSimuladaMs(-1));
        ssoAdapter.setLatenciaSimuladaMs(5L);
        assertEquals(5L, ssoAdapter.getLatenciaSimuladaMs());
        assertNotNull(ssoAdapter.validarTokenFederado(SsoCorporativoClientAdapter.HEALTH_CHECK_TOKEN));

        // Deshabilitación vía configuración en repositorio
        ConfiguracionSistemaExternoDTO cfgHceOff = configRepo.buscarConfiguracionPorSistema("HCE").orElseThrow();
        cfgHceOff.setHabilitado(false);
        configRepo.guardarConfiguracion(cfgHceOff);
        assertThrows(IllegalStateException.class,
                () -> hceAdapter.consultarAntecedentesAlergiasHce(HceClientAdapter.HEALTH_CHECK_CIP));
    }
}
