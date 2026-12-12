package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.informes.persistencia.InformeRadiologicoRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: InformeClinicoServiceImpl (CU-09 + D-033 + RN-07)")
class InformeClinicoServiceImplTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-11-30T12:00:00Z"), ZoneId.of("Europe/Madrid"));

    @Mock
    private IPacsClient pacsClientMock;

    @Mock
    private IAuditoriaService auditoriaServiceMock;

    @Mock
    private INotificacionesCalidadService notificacionesServiceMock;

    @Mock
    private IHceClient hceClientMock;

    private InformeRadiologicoRepositoryInMemory repository;
    private InformeClinicoServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = new InformeRadiologicoRepositoryInMemory();
        service = new InformeClinicoServiceImpl(
                repository,
                pacsClientMock,
                auditoriaServiceMock,
                notificacionesServiceMock,
                hceClientMock,
                FIXED_CLOCK
        );
    }

    private InformeRadiologicoDTO borradorValido(boolean hallazgoCritico) {
        InformeRadiologicoDTO dto = new InformeRadiologicoDTO();
        dto.setCitaId("CITA-100");
        dto.setPacienteId("PAC-10");
        dto.setMedicoPrescriptorId("MED-PRES-1");
        dto.setMedicoRadiologoId("RAD-22");
        dto.setStudyInstanceUID("1.2.840.113619.2.55.3.604688119");
        dto.setHallazgos("Lesion nodular en lobulo superior derecho");
        dto.setConclusionDiagnostica("Requiere valoracion preferente");
        dto.setHallazgoCritico(hallazgoCritico);
        return dto;
    }

    @Test
    @DisplayName("Debe crear borrador validando DICOM en PACS y registrando auditoria CREACION")
    void testCrearInformeExitoso() {
        when(pacsClientMock.validarEstudioDicom("1.2.840.113619.2.55.3.604688119")).thenReturn(true);

        InformeRadiologicoDTO entrada = borradorValido(false);
        entrada.setEstado(EstadoInforme.FIRMADO); // No debe entrar firmado
        entrada.setFirmaDigitalHash("HASH-PREMATURO");

        InformeRadiologicoDTO creado = service.crearInforme(entrada);

        assertNotNull(creado.getId());
        assertTrue(creado.getId().startsWith("INF-"));
        assertEquals(EstadoInforme.BORRADOR, creado.getEstado());
        assertEquals(LocalDateTime.now(FIXED_CLOCK), creado.getFechaCreacion());
        assertNull(creado.getFechaFirma());
        assertNull(creado.getFirmaDigitalHash());

        verify(pacsClientMock).validarEstudioDicom("1.2.840.113619.2.55.3.604688119");
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "CREACION", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
    }

    @Test
    @DisplayName("Debe respetar estado PENDIENTE_FIRMA en creacion y rechazar estudio DICOM invalido")
    void testCrearPendienteYRechazarDicomInvalido() {
        when(pacsClientMock.validarEstudioDicom("1.2.840.113619.2.55.3.604688119")).thenReturn(true);
        InformeRadiologicoDTO pendiente = borradorValido(false);
        pendiente.setId("INF-PEND-1");
        pendiente.setEstado(EstadoInforme.PENDIENTE_FIRMA);

        InformeRadiologicoDTO guardado = service.crearInforme(pendiente);
        assertEquals("INF-PEND-1", guardado.getId());
        assertEquals(EstadoInforme.PENDIENTE_FIRMA, guardado.getEstado());

        when(pacsClientMock.validarEstudioDicom("UID-INEXISTENTE")).thenReturn(false);
        InformeRadiologicoDTO invalido = borradorValido(false);
        invalido.setStudyInstanceUID("UID-INEXISTENTE");
        assertThrows(EstudioDicomNoValidoException.class, () -> service.crearInforme(invalido));
    }

    @Test
    @DisplayName("Un estudio DICOM no válido es un error de entrada (IllegalArgumentException) que el cliente traduce a 400")
    void testEstudioDicomNoValidoEsErrorDeEntrada() {
        when(pacsClientMock.validarEstudioDicom("UID-INEXISTENTE")).thenReturn(false);
        InformeRadiologicoDTO invalido = borradorValido(false);
        invalido.setStudyInstanceUID("UID-INEXISTENTE");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.crearInforme(invalido));
        assertInstanceOf(EstudioDicomNoValidoException.class, ex);
        assertTrue(ex.getMessage().contains("UID-INEXISTENTE"));
    }

    @Test
    @DisplayName("Debe validar campos obligatorios al crear un informe")
    void testCrearInformeValidaciones() {
        assertThrows(IllegalArgumentException.class, () -> service.crearInforme(null));

        InformeRadiologicoDTO sinPac = borradorValido(false);
        sinPac.setPacienteId(" ");
        assertThrows(IllegalArgumentException.class, () -> service.crearInforme(sinPac));

        InformeRadiologicoDTO sinRad = borradorValido(false);
        sinRad.setMedicoRadiologoId(null);
        assertThrows(IllegalArgumentException.class, () -> service.crearInforme(sinRad));

        InformeRadiologicoDTO sinUid = borradorValido(false);
        sinUid.setStudyInstanceUID("");
        assertThrows(IllegalArgumentException.class, () -> service.crearInforme(sinUid));
    }

    @Test
    @DisplayName("Debe consultar informe y auditar lectura síncrona")
    void testConsultarInformeYAuditoria() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(false));

        InformeRadiologicoDTO consultado = service.consultarInforme(creado.getId());
        assertEquals(creado.getId(), consultado.getId());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "LECTURA", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");

        assertThrows(IllegalArgumentException.class, () -> service.consultarInforme(" "));
        assertThrows(InformeNoEncontradoException.class, () -> service.consultarInforme("INF-NO-EXISTE"));
    }

    @Test
    @DisplayName("Debe firmar informe normal, publicar en HCE y notificar disponibilidad sin alerta critica")
    void testFirmarInformeNormal() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);

        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(false));
        InformeRadiologicoDTO firmado = service.firmarInformeDigitalmente(creado.getId(), "RAD-99", "SHA256-OK");

        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertEquals("RAD-99", firmado.getMedicoRadiologoId());
        assertEquals("SHA256-OK", firmado.getFirmaDigitalHash());
        assertEquals(LocalDateTime.now(FIXED_CLOCK), firmado.getFechaFirma());

        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-99", "PAC-10", "FIRMA", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
        verify(hceClientMock).publicarInformeEnHce(any(InformeRadiologicoDTO.class));
        verify(notificacionesServiceMock).notificarInformeDisponible("PAC-10", creado.getId());
        verify(notificacionesServiceMock, never()).emitirAlertaHallazgoCritico(any(), any(), any());
    }

    @Test
    @DisplayName("D-033 / RN-06: Debe disparar alerta prioritaria en CU-24 al firmar informe con hallazgo critico")
    void testFirmarInformeHallazgoCriticoDisparaCU24() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(notificacionesServiceMock.emitirAlertaHallazgoCritico(anyString(), anyString(), anyString()))
                .thenReturn(new NotificacionDTO());

        InformeRadiologicoDTO critico = borradorValido(true);
        InformeRadiologicoDTO creado = service.crearInforme(critico);

        InformeRadiologicoDTO firmado = service.firmarInformeDigitalmente(creado.getId(), "RAD-22", "SHA256-CRIT");

        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        verify(notificacionesServiceMock).emitirAlertaHallazgoCritico(
                "MED-PRES-1",
                creado.getId(),
                "Lesion nodular en lobulo superior derecho"
        );
    }

    @Test
    @DisplayName("Debe validar precondiciones al firmar digitalmente un informe")
    void testFirmarValidacionesYErrores() {
        assertThrows(IllegalArgumentException.class, () -> service.firmarInformeDigitalmente("", "RAD-1", "H1"));
        assertThrows(IllegalArgumentException.class, () -> service.firmarInformeDigitalmente("INF-1", " ", "H1"));
        assertThrows(IllegalArgumentException.class, () -> service.firmarInformeDigitalmente("INF-1", "RAD-1", null));
        assertThrows(InformeNoEncontradoException.class, () -> service.firmarInformeDigitalmente("INF-X", "RAD-1", "H1"));

        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);

        // Sin contenido diagnostico
        InformeRadiologicoDTO vacio = borradorValido(false);
        vacio.setHallazgos(" ");
        vacio.setConclusionDiagnostica(null);
        InformeRadiologicoDTO creadoVacio = service.crearInforme(vacio);
        assertThrows(IllegalStateException.class,
                () -> service.firmarInformeDigitalmente(creadoVacio.getId(), "RAD-22", "H1"));

        // Critico sin medico prescriptor
        InformeRadiologicoDTO sinPres = borradorValido(true);
        sinPres.setMedicoPrescriptorId(" ");
        InformeRadiologicoDTO creadoSinPres = service.crearInforme(sinPres);
        assertThrows(IllegalArgumentException.class,
                () -> service.firmarInformeDigitalmente(creadoSinPres.getId(), "RAD-22", "H1"));

        // Ya firmado + fallback conclusionDiagnostica
        InformeRadiologicoDTO soloConclusion = borradorValido(true);
        soloConclusion.setHallazgos(" ");
        soloConclusion.setConclusionDiagnostica("Neumotorax a tension");
        InformeRadiologicoDTO creadoConcl = service.crearInforme(soloConclusion);
        service.firmarInformeDigitalmente(creadoConcl.getId(), "RAD-22", "H-OK");

        verify(notificacionesServiceMock).emitirAlertaHallazgoCritico(
                "MED-PRES-1", creadoConcl.getId(), "Neumotorax a tension");
        assertThrows(IllegalStateException.class,
                () -> service.firmarInformeDigitalmente(creadoConcl.getId(), "RAD-22", "H-2"));
    }

    @Test
    @DisplayName("RN-06 / D-053: la alerta critica sale antes que la publicacion en HCE y que el aviso al paciente")
    void testAlertaCriticaSeEmiteAntesQueHceYAviso() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(true));

        service.firmarInformeDigitalmente(creado.getId(), "RAD-22", "SHA256-ORDEN");

        InOrder orden = inOrder(notificacionesServiceMock, hceClientMock);
        orden.verify(notificacionesServiceMock).emitirAlertaHallazgoCritico(
                "MED-PRES-1", creado.getId(), "Lesion nodular en lobulo superior derecho");
        orden.verify(hceClientMock).publicarInformeEnHce(any(InformeRadiologicoDTO.class));
        orden.verify(notificacionesServiceMock).notificarInformeDisponible("PAC-10", creado.getId());
    }

    @Test
    @DisplayName("RN-06 / D-053: si falla el aviso al paciente la alerta critica ya ha salido y el fallo se audita y se propaga")
    void testFalloDelAvisoNoImpideLaAlertaCritica() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);
        RuntimeException falloAviso = new IllegalStateException("No hay canales de notificación configurados");
        when(notificacionesServiceMock.notificarInformeDisponible(anyString(), anyString())).thenThrow(falloAviso);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(true));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.firmarInformeDigitalmente(creado.getId(), "RAD-22", "SHA256-AVISO"));

        assertSame(falloAviso, error);
        verify(notificacionesServiceMock).emitirAlertaHallazgoCritico(
                "MED-PRES-1", creado.getId(), "Lesion nodular en lobulo superior derecho");
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "AVISO_CU02_FALLIDO", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
        assertEquals(EstadoInforme.FIRMADO, repository.buscarPorId(creado.getId()).orElseThrow().getEstado());
    }

    @Test
    @DisplayName("D-033 / D-053: si falla la alerta critica se publica en HCE y se avisa al paciente, y se propaga el fallo de la alerta")
    void testFalloDeLaAlertaCriticaNoImpideHceNiAviso() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);
        RuntimeException falloAlerta = new RuntimeException("Canal de alerta caido");
        when(notificacionesServiceMock.emitirAlertaHallazgoCritico(anyString(), anyString(), anyString()))
                .thenThrow(falloAlerta);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(true));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.firmarInformeDigitalmente(creado.getId(), "RAD-22", "SHA256-ALERTA"));

        assertSame(falloAlerta, error);
        assertEquals(0, error.getSuppressed().length);
        verify(hceClientMock).publicarInformeEnHce(any(InformeRadiologicoDTO.class));
        verify(notificacionesServiceMock).notificarInformeDisponible("PAC-10", creado.getId());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "ALERTA_CU24_FALLIDA", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
        verify(auditoriaServiceMock, never()).registrarAccesoClinico(
                anyString(), anyString(), eq("AVISO_CU02_FALLIDO"), anyString(), anyString());
    }

    @Test
    @DisplayName("D-033 / D-053: si fallan la alerta y el aviso se propaga el de la alerta con el del aviso como suprimido")
    void testFallanAlertaYAvisoSePropagaElDeLaAlerta() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        when(hceClientMock.publicarInformeEnHce(any())).thenReturn(true);
        RuntimeException falloAlerta = new RuntimeException("Alerta no entregada");
        RuntimeException falloAviso = new RuntimeException("Aviso no entregado");
        when(notificacionesServiceMock.emitirAlertaHallazgoCritico(anyString(), anyString(), anyString()))
                .thenThrow(falloAlerta);
        when(notificacionesServiceMock.notificarInformeDisponible(anyString(), anyString())).thenThrow(falloAviso);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(true));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.firmarInformeDigitalmente(creado.getId(), "RAD-22", "SHA256-AMBOS"));

        assertSame(falloAlerta, error);
        assertArrayEquals(new Throwable[]{falloAviso}, error.getSuppressed());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "ALERTA_CU24_FALLIDA", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "AVISO_CU02_FALLIDO", "INFORME_DICOM:" + creado.getId(), "MODULO-3-INFORMES");
    }

    @Test
    @DisplayName("Visor DICOM: debe recuperar serie del PACS y auditar acceso; rechazar estudios invalidos o vacios")
    void testCargarSerieDicomVisor() {
        byte[] dicomBytes = new byte[]{1, 2, 3, 4};
        when(pacsClientMock.validarEstudioDicom("1.2.840.OK")).thenReturn(true);
        when(pacsClientMock.recuperarSerieDicom("1.2.840.OK")).thenReturn(dicomBytes);

        byte[] result = service.cargarSerieDicomVisor("1.2.840.OK", "RAD-22", "PAC-10");
        assertArrayEquals(dicomBytes, result);
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "RAD-22", "PAC-10", "LECTURA", "SERIE_IMAGENES:1.2.840.OK", "MODULO-3-INFORMES");

        assertThrows(IllegalArgumentException.class, () -> service.cargarSerieDicomVisor(" ", "RAD-22", "PAC-10"));
        assertThrows(IllegalArgumentException.class, () -> service.cargarSerieDicomVisor("1.2.840.OK", "", "PAC-10"));

        when(pacsClientMock.validarEstudioDicom("1.2.840.BAD")).thenReturn(false);
        assertThrows(EstudioDicomNoValidoException.class,
                () -> service.cargarSerieDicomVisor("1.2.840.BAD", "RAD-22", "PAC-10"));

        when(pacsClientMock.validarEstudioDicom("1.2.840.EMPTY")).thenReturn(true);
        when(pacsClientMock.recuperarSerieDicom("1.2.840.EMPTY")).thenReturn(new byte[0]);
        assertThrows(EstudioDicomNoValidoException.class,
                () -> service.cargarSerieDicomVisor("1.2.840.EMPTY", "RAD-22", "PAC-10"));
    }

    @Test
    @DisplayName("Debe funcionar en modo standalone sin puertos opcionales (auditoria/notificaciones/HCE)")
    void testModoStandaloneSinPuertosOpcionales() {
        InformeClinicoServiceImpl standalone = new InformeClinicoServiceImpl(repository, pacsClientMock);
        when(pacsClientMock.validarEstudioDicom("UID-1")).thenReturn(true);
        when(pacsClientMock.recuperarSerieDicom("UID-1")).thenReturn(new byte[]{9});

        InformeRadiologicoDTO dto = borradorValido(false);
        dto.setStudyInstanceUID("UID-1");
        InformeRadiologicoDTO creado = standalone.crearInforme(dto);
        assertNotNull(standalone.consultarInforme(creado.getId()));
        assertEquals(EstadoInforme.FIRMADO,
                standalone.firmarInformeDigitalmente(creado.getId(), "RAD-1", "H-1").getEstado());
        assertEquals(1, standalone.cargarSerieDicomVisor("UID-1", "RAD-1", "PAC-10").length);
    }

    @Test
    @DisplayName("CU-03: Debe consultar historial filtrado a FIRMADO/ENMENDADO, ordenado cronologicamente y auditado")
    void testConsultarHistorialPruebasFiltradoOrdenYAuditoria() {
        repository.guardar(new InformeRadiologicoDTO(
                "INF-BOR", "C1", "PAC-10", "M1", "R1", "UID-1",
                LocalDateTime.of(2026, 11, 20, 9, 0), null,
                "Borrador", "Borrador", false, EstadoInforme.BORRADOR, null));
        repository.guardar(new InformeRadiologicoDTO(
                "INF-PEN", "C2", "PAC-10", "M1", "R1", "UID-2",
                LocalDateTime.of(2026, 11, 21, 9, 0), null,
                "Pendiente", "Pendiente", false, EstadoInforme.PENDIENTE_FIRMA, null));
        repository.guardar(new InformeRadiologicoDTO(
                "INF-ANT", "C3", "PAC-10", "M1", "R1", "UID-3",
                LocalDateTime.of(2026, 11, 10, 9, 0), LocalDateTime.of(2026, 11, 10, 12, 0),
                "Antiguo", "Normal", false, EstadoInforme.FIRMADO, "H1"));
        repository.guardar(new InformeRadiologicoDTO(
                "INF-REC", "C4", "PAC-10", "M1", "R1", "UID-4",
                LocalDateTime.of(2026, 11, 25, 9, 0), LocalDateTime.of(2026, 11, 26, 10, 0),
                "Enmendado", "Actualizado", false, EstadoInforme.ENMENDADO, "H2"));
        repository.guardar(new InformeRadiologicoDTO(
                "INF-OTRO", "C5", "PAC-99", "M1", "R1", "UID-5",
                LocalDateTime.of(2026, 11, 27, 9, 0), LocalDateTime.of(2026, 11, 27, 10, 0),
                "Otro paciente", "Normal", false, EstadoInforme.FIRMADO, "H3"));

        List<InformeRadiologicoDTO> historial = service.consultarHistorialPruebas("PAC-10");

        assertEquals(2, historial.size());
        assertEquals("INF-REC", historial.get(0).getId());
        assertEquals("INF-ANT", historial.get(1).getId());
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "PAC-10", "PAC-10", "LECTURA", "HISTORIA_CLINICA:PAC-10", "MODULO-3-INFORMES");

        assertThrows(IllegalArgumentException.class, () -> service.consultarHistorialPruebas(" "));
        assertThrows(IllegalArgumentException.class, () -> service.consultarHistorialPruebas("PAC-10", " "));
    }

    @Test
    @DisplayName("CU-03 / RN-05 / RNF-05 / IHceClient: RBAC, aislamiento entre pacientes, desacople PAC-USU y consulta HCE resiliente")
    void testConsultarHistorialValidacionRBAC() {
        IUsuariosSeguridadService rbacMock = mock(IUsuariosSeguridadService.class);
        InformeClinicoServiceImpl conRbac = new InformeClinicoServiceImpl(
                repository, pacsClientMock, auditoriaServiceMock, null, hceClientMock, rbacMock, FIXED_CLOCK);

        repository.guardar(new InformeRadiologicoDTO(
                "INF-OK", "C1", "PAC-10", "M1", "R1", "UID-1",
                LocalDateTime.of(2026, 11, 20, 9, 0), LocalDateTime.of(2026, 11, 20, 11, 0),
                "Hallazgo", "Conclusion", false, EstadoInforme.FIRMADO, "H1"));

        // Médico hereda CONSULTAR_HISTORIAL (RN-05) y además tiene CONSULTAR_HISTORIAL_CLINICO
        when(rbacMock.verificarPermiso("MED-1", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(rbacMock.verificarPermiso("MED-1", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(true);
        // Administrativo carece de CONSULTAR_HISTORIAL
        when(rbacMock.verificarPermiso("ADM-1", "CONSULTAR_HISTORIAL")).thenReturn(false);
        // Otro paciente tiene CONSULTAR_HISTORIAL pero NO CONSULTAR_HISTORIAL_CLINICO
        when(rbacMock.verificarPermiso("PAC-99", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(rbacMock.verificarPermiso("PAC-99", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(false);

        PacienteDTO pac10 = new PacienteDTO();
        pac10.setId("PAC-10");
        pac10.setCip("CIP-10");
        when(rbacMock.obtenerPaciente("PAC-10")).thenReturn(pac10);
        when(hceClientMock.consultarAntecedentesAlergiasHce("CIP-10")).thenReturn("Alergia a penicilina");

        List<InformeRadiologicoDTO> res = conRbac.consultarHistorialPruebas("PAC-10", "MED-1");
        assertEquals(1, res.size());
        assertEquals("Alergia a penicilina", conRbac.consultarAntecedentesHcePaciente("PAC-10").orElse(null));
        verify(hceClientMock).consultarAntecedentesAlergiasHce("CIP-10");
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "MED-1", "PAC-10", "LECTURA_HCE", "HCE_ANTECEDENTES:CIP-10", "MODULO-3-INFORMES");
        verify(auditoriaServiceMock).registrarAccesoClinico(
                "MED-1", "PAC-10", "LECTURA", "HISTORIA_CLINICA:PAC-10", "MODULO-3-INFORMES");

        // Bloqueo RBAC administrativo
        assertThrows(SecurityException.class, () -> conRbac.consultarHistorialPruebas("PAC-10", "ADM-1"));
        // Bloqueo RNF-05: un paciente no puede consultar historial ajeno
        assertThrows(SecurityException.class, () -> conRbac.consultarHistorialPruebas("PAC-10", "PAC-99"));

        // Desacople de identidad PAC-10 <-> USU-10 en llamada de 1 argumento + HCE resiliente ante caída
        conRbac.registrarVinculoPacienteUsuario("PAC-10", "USU-10");
        when(rbacMock.verificarPermiso("USU-10", "CONSULTAR_HISTORIAL")).thenReturn(true);
        when(rbacMock.verificarPermiso("USU-10", "CONSULTAR_HISTORIAL_CLINICO")).thenReturn(false);
        when(hceClientMock.consultarAntecedentesAlergiasHce("CIP-10")).thenThrow(new IllegalStateException("HCE caída"));

        List<InformeRadiologicoDTO> propio = conRbac.consultarHistorialPruebas("PAC-10");
        assertEquals(1, propio.size());
        assertEquals("HCE_NO_DISPONIBLE", conRbac.consultarAntecedentesHcePaciente("PAC-10").orElse(null));
    }

    @Test
    @DisplayName("CU-09 / RNF-07: Debe encolar informes si HCE falla o rechaza publicación y sincronizar al reintentar")
    void testColaReintentosHceEnFirma() {
        when(pacsClientMock.validarEstudioDicom(anyString())).thenReturn(true);
        InformeRadiologicoDTO creado = service.crearInforme(borradorValido(false));

        // 1. HCE lanza excepción al firmar: el informe queda firmado igualmente y entra en cola de reintentos
        when(hceClientMock.publicarInformeEnHce(any())).thenThrow(new IllegalStateException("Timeout HCE"));
        InformeRadiologicoDTO firmado = service.firmarInformeDigitalmente(creado.getId(), "RAD-1", "SHA-HCE");
        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertTrue(service.estaPendienteSincronizacionHce(firmado.getId()));
        assertEquals(1, service.obtenerInformesPendientesHce().size());

        // 2. Primer reintento devuelve false: sigue pendiente
        doReturn(false).when(hceClientMock).publicarInformeEnHce(any());
        assertEquals(0, service.reintentarPublicacionesHcePendientes());
        assertTrue(service.estaPendienteSincronizacionHce(firmado.getId()));

        // 3. Segundo reintento HCE recuperada devuelve true: sale de cola
        doReturn(true).when(hceClientMock).publicarInformeEnHce(any());
        assertEquals(1, service.reintentarPublicacionesHcePendientes());
        assertFalse(service.estaPendienteSincronizacionHce(firmado.getId()));
        assertTrue(service.obtenerInformesPendientesHce().isEmpty());
    }
}
