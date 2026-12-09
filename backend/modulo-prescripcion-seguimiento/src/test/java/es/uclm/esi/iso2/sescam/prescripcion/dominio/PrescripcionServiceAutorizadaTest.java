package es.uclm.esi.iso2.sescam.prescripcion.dominio;

import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.prescripcion.persistencia.PrescripcionRepositoryInMemory;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de las operaciones con RBAC y auditoría de {@link PrescripcionService} (D-054).
 */
@ExtendWith(MockitoExtension.class)
class PrescripcionServiceAutorizadaTest {

    private static final String MEDICO = "MED-1";
    private static final String PACIENTE = "PAC-1";
    private static final String ORIGEN = PrescripcionService.ORIGEN_MODULO;

    @Mock
    private IUsuariosSeguridadService usuariosService;

    @Mock
    private IAuditoriaService auditoriaService;

    private PrescripcionRepositoryInMemory repositorio;
    private PrescripcionService service;

    @BeforeEach
    void setUp() {
        repositorio = new PrescripcionRepositoryInMemory();
        service = new PrescripcionService(repositorio, usuariosService, auditoriaService);
    }

    @Test
    @DisplayName("CU-06: un médico autorizado prescribe y la auditoría se registra antes de persistir")
    void prescribirPruebaAutorizadaAuditaYPersiste() {
        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_PRUEBA)).thenReturn(true);
        when(usuariosService.obtenerPaciente(PACIENTE)).thenReturn(paciente(true));

        SolicitudPruebaDTO resultado = service.prescribirPrueba(MEDICO, solicitud("PRES-A"));

        assertEquals("PRES-A", resultado.getId());
        assertFalse(resultado.isEsSeguimientoPeriodico());
        assertTrue(repositorio.buscarPorId("PRES-A").isPresent());
        InOrder orden = inOrder(usuariosService, auditoriaService);
        orden.verify(usuariosService).verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_PRUEBA);
        orden.verify(usuariosService).obtenerPaciente(PACIENTE);
        orden.verify(auditoriaService).registrarAccesoClinico(MEDICO, PACIENTE,
                PrescripcionService.ACCION_PRESCRIBIR_PRUEBA, "SOLICITUD_PRUEBA:PRES-A", ORIGEN);
    }

    @Test
    @DisplayName("CU-07: un médico autorizado prescribe un seguimiento periódico auditado")
    void prescribirSeguimientoAutorizadoAuditaYPersiste() {
        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_SEGUIMIENTO))
                .thenReturn(true);
        when(usuariosService.obtenerPaciente(PACIENTE)).thenReturn(paciente(true));

        SolicitudPruebaDTO resultado = service.prescribirSeguimientoPeriodico(MEDICO, solicitud("SEG-A"), 6);

        assertTrue(resultado.isEsSeguimientoPeriodico());
        assertEquals(6, resultado.getPeriodicidadMeses());
        verify(auditoriaService).registrarAccesoClinico(MEDICO, PACIENTE,
                PrescripcionService.ACCION_PRESCRIBIR_SEGUIMIENTO, "SOLICITUD_PRUEBA:SEG-A", ORIGEN);
    }

    @Test
    @DisplayName("RBAC: sin permiso se audita el intento denegado, se lanza SecurityException y no se persiste")
    void prescribirSinPermisoSeDeniegaYAudita() {
        when(usuariosService.verificarPermiso(anyString(), anyString())).thenReturn(false);

        assertThrows(SecurityException.class, () -> service.prescribirPrueba(MEDICO, solicitud("X")));
        assertThrows(SecurityException.class,
                () -> service.prescribirSeguimientoPeriodico(MEDICO, solicitud("Y"), 3));

        assertTrue(repositorio.listarTodos().isEmpty());
        verify(auditoriaService).registrarAccesoClinico(MEDICO, PACIENTE,
                "ACCESO_DENEGADO_PRESCRIBIR_PRUEBA", "PACIENTE:PAC-1", ORIGEN);
        verify(auditoriaService).registrarAccesoClinico(MEDICO, PACIENTE,
                "ACCESO_DENEGADO_PRESCRIBIR_SEGUIMIENTO", "PACIENTE:PAC-1", ORIGEN);
        verify(usuariosService, never()).obtenerPaciente(anyString());
    }

    @Test
    @DisplayName("RBAC: una solicitud nula denegada se audita sobre el recurso genérico")
    void prescribirSolicitudNulaSinPermisoAuditaRecursoGenerico() {
        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_PRUEBA))
                .thenReturn(false);

        assertThrows(SecurityException.class, () -> service.prescribirPrueba(MEDICO, null));
        verify(auditoriaService).registrarAccesoClinico(MEDICO, null,
                "ACCESO_DENEGADO_PRESCRIBIR_PRUEBA", "PRESCRIPCION", ORIGEN);
    }

    @Test
    @DisplayName("No repudio: un médico no puede prescribir en nombre de otro")
    void prescribirEnNombreDeOtroMedicoSeRechaza() {
        when(usuariosService.verificarPermiso(eq("MED-2"), anyString())).thenReturn(true);

        assertThrows(SecurityException.class, () -> service.prescribirPrueba("MED-2", solicitud("X")));
        assertThrows(SecurityException.class,
                () -> service.prescribirSeguimientoPeriodico("MED-2", solicitud("Y"), 3));
        assertTrue(repositorio.listarTodos().isEmpty());
        verifyNoInteractions(auditoriaService);
    }

    @Test
    @DisplayName("Validación: usuario vacío y solicitud nula autorizada se rechazan sin persistir")
    void prescribirValidaUsuarioYSolicitud() {
        assertThrows(IllegalArgumentException.class, () -> service.prescribirPrueba(" ", solicitud("X")));
        assertThrows(IllegalArgumentException.class, () -> service.prescribirPrueba(null, solicitud("X")));

        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_PRUEBA)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.prescribirPrueba(MEDICO, null));

        assertTrue(repositorio.listarTodos().isEmpty());
        verifyNoInteractions(auditoriaService);
    }

    @Test
    @DisplayName("Una solicitud sin médico se rechaza por validación aunque el usuario tenga permiso")
    void prescribirSinMedicoInformadoSeRechazaPorValidacion() {
        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_PRESCRIBIR_PRUEBA)).thenReturn(true);
        SolicitudPruebaDTO sinMedico = solicitud("X");
        sinMedico.setMedicoPrescriptorId(null);

        assertThrows(IllegalArgumentException.class, () -> service.prescribirPrueba(MEDICO, sinMedico));
        verifyNoInteractions(auditoriaService);
    }

    @Test
    @DisplayName("CU-05: el personal clínico consulta el seguimiento de un paciente y se audita la lectura")
    void consultarSeguimientoComoMedico() {
        when(usuariosService.verificarPermiso(MEDICO, PrescripcionService.PERMISO_CONSULTAR_HISTORIAL_CLINICO))
                .thenReturn(true);
        when(usuariosService.obtenerPaciente(PACIENTE)).thenReturn(paciente(true));
        guardar("ACTIVA", EstadoSolicitud.PENDIENTE_CITACION);
        guardar("CERRADA", EstadoSolicitud.COMPLETADA);

        List<SolicitudPruebaDTO> resultado = service.consultarSeguimientoPaciente(MEDICO, PACIENTE);

        assertEquals(List.of("ACTIVA"), resultado.stream().map(SolicitudPruebaDTO::getId).toList());
        verify(auditoriaService).registrarAccesoClinico(MEDICO, PACIENTE,
                PrescripcionService.ACCION_CONSULTAR_SEGUIMIENTO, "PACIENTE:PAC-1", ORIGEN);
    }

    @Test
    @DisplayName("CU-05: el paciente consulta su propio seguimiento con CONSULTAR_HISTORIAL")
    void consultarSeguimientoPropioComoPaciente() {
        when(usuariosService.verificarPermiso(PACIENTE, PrescripcionService.PERMISO_CONSULTAR_HISTORIAL_CLINICO))
                .thenReturn(false);
        when(usuariosService.verificarPermiso(PACIENTE, PrescripcionService.PERMISO_CONSULTAR_HISTORIAL))
                .thenReturn(true);
        when(usuariosService.obtenerPaciente(PACIENTE)).thenReturn(paciente(true));

        assertTrue(service.consultarSeguimientoPaciente(PACIENTE, PACIENTE).isEmpty());
        verify(auditoriaService).registrarAccesoClinico(PACIENTE, PACIENTE,
                PrescripcionService.ACCION_CONSULTAR_SEGUIMIENTO, "PACIENTE:PAC-1", ORIGEN);
    }

    @Test
    @DisplayName("CU-05 / RNF-05: un paciente no puede consultar el seguimiento de otro paciente")
    void consultarSeguimientoAjenoComoPacienteSeDeniega() {
        when(usuariosService.verificarPermiso("PAC-2", PrescripcionService.PERMISO_CONSULTAR_HISTORIAL_CLINICO))
                .thenReturn(false);

        assertThrows(SecurityException.class, () -> service.consultarSeguimientoPaciente("PAC-2", PACIENTE));
        verify(auditoriaService).registrarAccesoClinico("PAC-2", PACIENTE,
                "ACCESO_DENEGADO_CONSULTAR_SEGUIMIENTO", "PACIENTE:PAC-1", ORIGEN);
        verify(usuariosService, never()).verificarPermiso("PAC-2", PrescripcionService.PERMISO_CONSULTAR_HISTORIAL);
        verify(usuariosService, never()).obtenerPaciente(anyString());
    }

    @Test
    @DisplayName("CU-05: el propio paciente sin CONSULTAR_HISTORIAL también se deniega")
    void consultarSeguimientoPropioSinPermisoSeDeniega() {
        when(usuariosService.verificarPermiso(eq(PACIENTE), anyString())).thenReturn(false);

        assertThrows(SecurityException.class, () -> service.consultarSeguimientoPaciente(PACIENTE, PACIENTE));
        verify(auditoriaService).registrarAccesoClinico(eq(PACIENTE), eq(PACIENTE),
                startsWith(PrescripcionService.PREFIJO_ACCESO_DENEGADO), anyString(), eq(ORIGEN));
    }

    @Test
    @DisplayName("CU-05: identificadores obligatorios")
    void consultarSeguimientoValidaIdentificadores() {
        assertThrows(IllegalArgumentException.class, () -> service.consultarSeguimientoPaciente(null, PACIENTE));
        assertThrows(IllegalArgumentException.class, () -> service.consultarSeguimientoPaciente(MEDICO, " "));
        verifyNoInteractions(usuariosService, auditoriaService);
    }

    @Test
    @DisplayName("Sin auditoría configurada las operaciones autorizadas fallan de forma cerrada")
    void operacionesAutorizadasSinAuditoriaFallanCerradas() {
        PrescripcionService sinAuditoria = new PrescripcionService(repositorio, usuariosService);

        assertThrows(IllegalStateException.class, () -> sinAuditoria.prescribirPrueba(MEDICO, solicitud("X")));
        assertThrows(IllegalStateException.class,
                () -> sinAuditoria.prescribirSeguimientoPeriodico(MEDICO, solicitud("X"), 3));
        assertThrows(IllegalStateException.class,
                () -> sinAuditoria.consultarSeguimientoPaciente(MEDICO, PACIENTE));
        verifyNoInteractions(usuariosService);
        assertTrue(repositorio.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("El constructor con auditoría rechaza dependencias nulas")
    void constructorConAuditoriaRechazaNulos() {
        assertThrows(NullPointerException.class,
                () -> new PrescripcionService(null, usuariosService, auditoriaService));
        assertThrows(NullPointerException.class,
                () -> new PrescripcionService(repositorio, null, auditoriaService));
        assertThrows(NullPointerException.class,
                () -> new PrescripcionService(repositorio, usuariosService, null));
    }

    private SolicitudPruebaDTO solicitud(String id) {
        return new SolicitudPruebaDTO(id, PACIENTE, MEDICO, "TAC", Prioridad.PREFERENTE,
                "Control evolutivo", "Indicación clínica", LocalDateTime.of(2026, 12, 9, 9, 0),
                null, false, null);
    }

    private PacienteDTO paciente(boolean activo) {
        PacienteDTO paciente = new PacienteDTO();
        paciente.setActivo(activo);
        return paciente;
    }

    private void guardar(String id, EstadoSolicitud estado) {
        repositorio.guardar(Prescripcion.desdeDTO(new SolicitudPruebaDTO(id, PACIENTE, MEDICO, "TAC",
                Prioridad.ORDINARIO, "Control", "Seguimiento", LocalDateTime.of(2026, 1, 1, 0, 0),
                estado, true, 6)));
    }
}
