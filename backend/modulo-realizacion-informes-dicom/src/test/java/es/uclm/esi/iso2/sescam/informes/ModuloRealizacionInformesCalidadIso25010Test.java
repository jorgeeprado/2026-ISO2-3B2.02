package es.uclm.esi.iso2.sescam.informes;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.informes.dominio.ConsentimientoService;
import es.uclm.esi.iso2.sescam.informes.dominio.EstudioDicomNoValidoException;
import es.uclm.esi.iso2.sescam.informes.dominio.InformeClinicoServiceImpl;
import es.uclm.esi.iso2.sescam.informes.dominio.RealizacionInformesService;
import es.uclm.esi.iso2.sescam.informes.dominio.RealizacionPruebasServiceImpl;
import es.uclm.esi.iso2.sescam.informes.persistencia.ConsentimientoRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.persistencia.InformeRadiologicoRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.persistencia.RegistroRealizacionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.presentacion.InformesDicomController;
import es.uclm.esi.iso2.sescam.informes.presentacion.RealizacionPruebasController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Suite explícita de verificación de Requisitos No Funcionales ISO/IEC 25010 para el Módulo 3:
 * - Eficiencia de desempeño transaccional bajo concurrencia (RNF-01: 200 usuarios, P95 <= 1,5 s).
 * - Eficiencia de carga de series DICOM en visor clínico (RNF-02: <= 50 MB en <= 3,0 s).
 * - Seguridad, confidencialidad RBAC y no repudio/auditoría síncrona (RNF-05 / RNF-06 / RN-05 / RN-07).
 * - Fiabilidad y tolerancia a fallos de HCE/PACS mediante colas de reintento (RNF-07).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Calidad ISO/IEC 25010 :: Módulo 3 (RNF-01, RNF-02, RNF-05, RNF-06, RNF-07)")
class ModuloRealizacionInformesCalidadIso25010Test {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Europe/Madrid"));

    @Mock
    private IPacsClient pacsClientMock;

    @Mock
    private IHceClient hceClientMock;

    @Mock
    private INotificacionesCalidadService notificacionesMock;

    @Mock
    private IUsuariosSeguridadService usuariosSeguridadMock;

    private List<String> trazasInmutables;
    private IAuditoriaService auditoriaGrabadora;

    private ConsentimientoRepositoryInMemory consentimientoRepository;
    private RegistroRealizacionRepositoryInMemory registroRepository;
    private InformeRadiologicoRepositoryInMemory informeRepository;

    private ConsentimientoService consentimientoService;
    private RealizacionPruebasServiceImpl realizacionPruebasService;
    private InformeClinicoServiceImpl informeClinicoService;
    private IRealizacionInformesService fachadaServicio;
    private InformesDicomController informesController;
    private RealizacionPruebasController realizacionController;

    @BeforeEach
    void setUp() {
        trazasInmutables = new CopyOnWriteArrayList<>();
        auditoriaGrabadora = new IAuditoriaService() {
            @Override
            public void registrarAccesoClinico(String usuarioId, String pacienteIdAfectado,
                                               String accion, String recursoAccedido, String ipOrigen) {
                trazasInmutables.add(usuarioId + "|" + pacienteIdAfectado + "|" + accion + "|" + recursoAccedido);
            }

            @Override
            public List<es.uclm.esi.iso2.sescam.common.dto.AuditoriaAccesoDTO> consultarAuditorias(
                    LocalDateTime desde, LocalDateTime hasta, String pacienteId) {
                return List.of();
            }
        };

        consentimientoRepository = new ConsentimientoRepositoryInMemory();
        registroRepository = new RegistroRealizacionRepositoryInMemory();
        informeRepository = new InformeRadiologicoRepositoryInMemory();

        consentimientoService = new ConsentimientoService(consentimientoRepository, auditoriaGrabadora);
        realizacionPruebasService = new RealizacionPruebasServiceImpl(
                registroRepository, consentimientoService, pacsClientMock, auditoriaGrabadora);
        informeClinicoService = new InformeClinicoServiceImpl(
                informeRepository, pacsClientMock, auditoriaGrabadora,
                notificacionesMock, hceClientMock, usuariosSeguridadMock, FIXED_CLOCK);
        fachadaServicio = new RealizacionInformesService(
                consentimientoService, realizacionPruebasService, informeClinicoService);
        informesController = new InformesDicomController(fachadaServicio);
        realizacionController = new RealizacionPruebasController(fachadaServicio);
    }

    @Test
    @DisplayName("RNF-01 (Eficiencia): 200 transacciones concurrentes responden con P95 <= 1500 ms y sin condiciones de carrera")
    void testEficienciaConcurrencia200Usuarios_RNF01() throws Exception {
        final int numUsuarios = 200;
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);
        when(hceClientMock.consultarAntecedentesAlergiasHce(anyString())).thenReturn("Sin alergias");
        when(usuariosSeguridadMock.verificarPermiso(anyString(), eq("CONSULTAR_HISTORIAL"))).thenReturn(true);
        when(usuariosSeguridadMock.verificarPermiso(anyString(), eq("CONSULTAR_HISTORIAL_CLINICO"))).thenReturn(true);

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch barreraInicio = new CountDownLatch(1);
        List<Future<Long>> futuros = new ArrayList<>(numUsuarios);

        try {
            for (int i = 0; i < numUsuarios; i++) {
                final int idx = i;
                futuros.add(pool.submit(() -> {
                    barreraInicio.await(5, TimeUnit.SECONDS);
                    long t0 = System.nanoTime();

                    String pacId = "PAC-" + idx;
                    String uid = "1.2.840.25010." + idx;

                    ConsentimientoDTO cons = new ConsentimientoDTO();
                    cons.setPacienteId(pacId);
                    cons.setTipoPruebaId("PRU-TAC");
                    cons.setChecklistSeguridadCompletado(true);
                    cons.setValorFiltradoGlomerular(90.0);
                    fachadaServicio.firmarConsentimientoInformado(cons);

                    RegistroRealizacionDTO reg = new RegistroRealizacionDTO();
                    reg.setCitaId("CITA-" + idx);
                    reg.setPacienteId(pacId);
                    reg.setTipoPruebaId("PRU-TAC");
                    reg.setMedicoRadiologoId("RAD-" + (idx % 10));
                    reg.setStudyInstanceUID(uid);
                    reg.setContrasteAdministrado(true);
                    reg.setDosisRadiacionMgy(12.5);
                    realizacionController.registrarEjecucionPrueba(reg, pacId, "PRU-TAC", false);

                    InformeRadiologicoDTO inf = new InformeRadiologicoDTO();
                    inf.setCitaId("CITA-" + idx);
                    inf.setPacienteId(pacId);
                    inf.setMedicoPrescriptorId("MED-" + (idx % 10));
                    inf.setMedicoRadiologoId("RAD-" + (idx % 10));
                    inf.setStudyInstanceUID(uid);
                    inf.setHallazgos("Estudio sin alteraciones agudas");
                    inf.setConclusionDiagnostica("Normal");
                    InformeRadiologicoDTO creado = informesController.crearBorradorInforme(inf);
                    informesController.firmarInforme(creado.getId(), "RAD-" + (idx % 10), "SHA-" + idx);

                    List<InformeRadiologicoDTO> historial = informesController.consultarHistorialPacientePorUsuario(
                            pacId, "MED-" + (idx % 10));
                    assertEquals(1, historial.size());

                    return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
                }));
            }

            barreraInicio.countDown();
            List<Long> latenciasMs = new ArrayList<>(numUsuarios);
            for (Future<Long> f : futuros) {
                latenciasMs.add(f.get(15, TimeUnit.SECONDS));
            }

            Collections.sort(latenciasMs);
            int indiceP95 = (int) Math.ceil(0.95 * latenciasMs.size()) - 1;
            long p95Ms = latenciasMs.get(indiceP95);

            assertTrue(p95Ms <= 1500L, "RNF-01 exige P95 <= 1500 ms; obtenido: " + p95Ms + " ms");
            assertEquals(numUsuarios, registroRepository.listarTodos().size());
            assertEquals(numUsuarios, informeRepository.listarTodos().size());
            assertTrue(trazasInmutables.size() >= numUsuarios * 5);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("RNF-02 (Eficiencia Visor DICOM): Carga de serie de 50 MB en <= 3,0 s con auditoría síncrona")
    void testEficienciaVisorDicom50MB_RNF02() {
        final int cincuentaMb = 50 * 1024 * 1024;
        byte[] serieDicom50Mb = new byte[cincuentaMb];
        serieDicom50Mb[0] = 'D';
        serieDicom50Mb[cincuentaMb - 1] = 'M';

        when(pacsClientMock.validarEstudioDicom("1.2.840.50MB")).thenReturn(true);
        when(pacsClientMock.recuperarSerieDicom("1.2.840.50MB")).thenReturn(serieDicom50Mb);

        long inicioNs = System.nanoTime();
        byte[] cargada = informesController.cargarEstudioEnVisorDicom("1.2.840.50MB", "RAD-1", "PAC-50");
        long duracionMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicioNs);

        assertEquals(cincuentaMb, cargada.length);
        assertEquals('D', cargada[0]);
        assertEquals('M', cargada[cincuentaMb - 1]);
        assertTrue(duracionMs <= 3000L, "RNF-02 exige carga DICOM <= 50 MB en <= 3000 ms; obtenido: " + duracionMs + " ms");
        assertTrue(trazasInmutables.contains("RAD-1|PAC-50|LECTURA|SERIE_IMAGENES:1.2.840.50MB"));
    }

    @Test
    @DisplayName("RNF-05 y RNF-06 (Seguridad / RBAC / Auditoría): Aislamiento entre pacientes, herencia RN-05 e inmutabilidad")
    void testSeguridadRbacAislamientoYNoRepudio_RNF05_RNF06() {
        informeRepository.guardar(new InformeRadiologicoDTO(
                "INF-SEC-1", "C-1", "PAC-1", "MED-1", "RAD-1", "UID-SEC",
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 9, 30),
                "Hallazgo", "Conclusion", false, EstadoInforme.FIRMADO, "HASH-SEC"));

        PacienteDTO pac1 = new PacienteDTO();
        pac1.setId("PAC-1");
        pac1.setCip("CIP-PAC-1");
        when(usuariosSeguridadMock.obtenerPaciente("PAC-1")).thenReturn(pac1);
        informeClinicoService.registrarVinculoPacienteUsuario("PAC-1", "USU-PAC-1");

        // Rol PACIENTE propio
        when(usuariosSeguridadMock.verificarPermiso("USU-PAC-1", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(usuariosSeguridadMock.verificarPermiso("USU-PAC-1", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(false);

        // Otro PACIENTE (PAC-2 / USU-PAC-2)
        when(usuariosSeguridadMock.verificarPermiso("USU-PAC-2", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(usuariosSeguridadMock.verificarPermiso("USU-PAC-2", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(false);

        // Rol MEDICO con herencia RN-05
        when(usuariosSeguridadMock.verificarPermiso("USU-MED-1", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(usuariosSeguridadMock.verificarPermiso("USU-MED-1", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(true);

        // Rol ADMINISTRATIVO sin permiso clínico
        when(usuariosSeguridadMock.verificarPermiso("USU-ADM-1", "CONSULTAR_HISTORIAL")).thenReturn(false);

        when(hceClientMock.consultarAntecedentesAlergiasHce("CIP-PAC-1")).thenReturn("Sin alergias");

        // 1. Paciente propio accediendo por contrato común IRealizacionInformesService (desacoplado PAC-1 <-> USU-PAC-1)
        List<InformeRadiologicoDTO> propio = fachadaServicio.consultarHistorialPruebas("PAC-1");
        assertEquals(1, propio.size());

        // 2. Paciente ajeno bloqueado (RNF-05: 0 accesos indebidos)
        assertThrows(SecurityException.class,
                () -> fachadaServicio.consultarHistorialPruebas("PAC-1", "USU-PAC-2"));

        // 3. Administrativo bloqueado
        assertThrows(SecurityException.class,
                () -> fachadaServicio.consultarHistorialPruebas("PAC-1", "USU-ADM-1"));

        // 4. Médico autorizado por RN-05 + rol clínico
        List<InformeRadiologicoDTO> porMedico = fachadaServicio.consultarHistorialPruebas("PAC-1", "USU-MED-1");
        assertEquals(1, porMedico.size());

        // 5. Auditoría síncrona registrada (RNF-06 / RN-07)
        assertTrue(trazasInmutables.stream().anyMatch(t -> t.startsWith("USU-PAC-1|PAC-1|LECTURA|HISTORIA_CLINICA:PAC-1")));
        assertTrue(trazasInmutables.stream().anyMatch(t -> t.startsWith("USU-MED-1|PAC-1|LECTURA|HISTORIA_CLINICA:PAC-1")));
    }

    @Test
    @DisplayName("RNF-07 (Fiabilidad / Tolerancia a Fallos): Cola de reintentos HCE, degradación en CU-03 y fallo seguro de PACS")
    void testFiabilidadToleranciaFallosHceYPacs_RNF07() {
        // 1. Si PACS falla al crear informe o realizar prueba, no persiste datos corruptos
        when(pacsClientMock.validarEstudioDicom("UID-CAIDO")).thenReturn(false);
        InformeRadiologicoDTO badInf = new InformeRadiologicoDTO();
        badInf.setPacienteId("PAC-F1");
        badInf.setMedicoRadiologoId("RAD-1");
        badInf.setStudyInstanceUID("UID-CAIDO");
        assertThrows(EstudioDicomNoValidoException.class, () -> informesController.crearBorradorInforme(badInf));
        assertTrue(informeRepository.listarTodos().isEmpty());

        // 2. Firma resiliente cuando HCE está caída y recuperación posterior mediante cola de reintentos
        when(pacsClientMock.validarEstudioDicom("UID-OK")).thenReturn(true);
        when(notificacionesMock.emitirAlertaHallazgoCritico(anyString(), anyString(), anyString()))
                .thenReturn(new NotificacionDTO());

        InformeRadiologicoDTO borrador = new InformeRadiologicoDTO();
        borrador.setCitaId("C-F1");
        borrador.setPacienteId("PAC-F1");
        borrador.setMedicoPrescriptorId("MED-F1");
        borrador.setMedicoRadiologoId("RAD-F1");
        borrador.setStudyInstanceUID("UID-OK");
        borrador.setHallazgos("Nódulo sospechoso");
        borrador.setConclusionDiagnostica("Prioritario");
        borrador.setHallazgoCritico(true);

        InformeRadiologicoDTO creado = informesController.crearBorradorInforme(borrador);
        when(hceClientMock.publicarInformeEnHce(any())).thenThrow(new IllegalStateException("HCE temporalmente caída"));

        InformeRadiologicoDTO firmado = informesController.firmarInforme(creado.getId(), "RAD-F1", "SHA-F1");
        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertTrue(informeClinicoService.estaPendienteSincronizacionHce(firmado.getId()));
        verify(notificacionesMock).emitirAlertaHallazgoCritico("MED-F1", firmado.getId(), "Nódulo sospechoso");

        // Recuperación de HCE y vaciado de cola
        doReturn(true).when(hceClientMock).publicarInformeEnHce(any());
        assertEquals(1, informeClinicoService.reintentarPublicacionesHcePendientes());
        assertFalse(informeClinicoService.estaPendienteSincronizacionHce(firmado.getId()));

        // 3. Degradación controlada en CU-03 si HCE falla al consultar antecedentes
        when(usuariosSeguridadMock.verificarPermiso("MED-F1", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(usuariosSeguridadMock.verificarPermiso("MED-F1", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(true);
        when(hceClientMock.consultarAntecedentesAlergiasHce(anyString())).thenThrow(new RuntimeException("Timeout HCE"));

        List<InformeRadiologicoDTO> historial = informesController.consultarHistorialPacientePorUsuario("PAC-F1", "MED-F1");
        assertEquals(1, historial.size());
        assertEquals("HCE_NO_DISPONIBLE", informeClinicoService.consultarAntecedentesHcePaciente("PAC-F1").orElse(null));
    }
}
