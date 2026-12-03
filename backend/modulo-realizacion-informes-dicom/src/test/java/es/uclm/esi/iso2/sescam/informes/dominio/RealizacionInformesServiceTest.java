package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: RealizacionInformesService (Fachada PUD Módulo 3)")
class RealizacionInformesServiceTest {

    @Mock
    private ConsentimientoService consentimientoServiceMock;

    @Mock
    private RealizacionPruebasServiceImpl realizacionPruebasServiceMock;

    @Mock
    private InformeClinicoServiceImpl informeClinicoServiceMock;

    private RealizacionInformesService service;

    @BeforeEach
    void setUp() {
        service = new RealizacionInformesService(
                consentimientoServiceMock, realizacionPruebasServiceMock, informeClinicoServiceMock);
    }

    @Test
    @DisplayName("Debe delegar la firma de consentimiento en ConsentimientoService (CU-22)")
    void testFirmarConsentimientoInformadoDelega() {
        ConsentimientoDTO dto = new ConsentimientoDTO();
        when(consentimientoServiceMock.firmarConsentimiento(dto)).thenReturn(dto);

        ConsentimientoDTO result = service.firmarConsentimientoInformado(dto);

        assertSame(dto, result);
        verify(consentimientoServiceMock, times(1)).firmarConsentimiento(dto);
    }

    @Test
    @DisplayName("Debe delegar la validacion previa en ConsentimientoService (CU-22 / RN-04)")
    void testValidarConsentimientoPrevioDelega() {
        when(consentimientoServiceMock.validarConsentimientoPrevio("P1", "T1")).thenReturn(true);

        boolean result = service.validarConsentimientoPrevio("P1", "T1");

        assertTrue(result);
        verify(consentimientoServiceMock, times(1)).validarConsentimientoPrevio("P1", "T1");
    }

    @Test
    @DisplayName("Debe delegar el registro de realizacion de prueba en RealizacionPruebasServiceImpl (CU-10)")
    void testRegistrarRealizacionPruebaDelega() {
        RegistroRealizacionDTO dto = new RegistroRealizacionDTO();
        when(realizacionPruebasServiceMock.registrarRealizacionPrueba(dto)).thenReturn(dto);

        RegistroRealizacionDTO result = service.registrarRealizacionPrueba(dto);

        assertSame(dto, result);
        verify(realizacionPruebasServiceMock, times(1)).registrarRealizacionPrueba(dto);
    }

    @Test
    @DisplayName("Debe delegar creacion, consulta y firma digital en InformeClinicoServiceImpl (CU-09)")
    void testInformesClinicosDelegaCU09() {
        InformeRadiologicoDTO dto = new InformeRadiologicoDTO();
        when(informeClinicoServiceMock.crearInforme(dto)).thenReturn(dto);
        when(informeClinicoServiceMock.consultarInforme("INF-1")).thenReturn(dto);
        when(informeClinicoServiceMock.firmarInformeDigitalmente("INF-1", "MED-1", "H1")).thenReturn(dto);

        assertSame(dto, service.crearInforme(dto));
        assertSame(dto, service.consultarInforme("INF-1"));
        assertSame(dto, service.firmarInformeDigitalmente("INF-1", "MED-1", "H1"));

        verify(informeClinicoServiceMock).crearInforme(dto);
        verify(informeClinicoServiceMock).consultarInforme("INF-1");
        verify(informeClinicoServiceMock).firmarInformeDigitalmente("INF-1", "MED-1", "H1");
    }

    @Test
    @DisplayName("Debe lanzar excepcion si los servicios delegados no fueron inyectados")
    void testServiciosNoInyectados() {
        RealizacionInformesService soloConsentimiento = new RealizacionInformesService(consentimientoServiceMock);
        assertThrows(UnsupportedOperationException.class,
                () -> soloConsentimiento.registrarRealizacionPrueba(new RegistroRealizacionDTO()));
        assertThrows(UnsupportedOperationException.class,
                () -> soloConsentimiento.crearInforme(new InformeRadiologicoDTO()));
        assertThrows(UnsupportedOperationException.class,
                () -> soloConsentimiento.consultarInforme("INF-1"));
        assertThrows(UnsupportedOperationException.class, () -> soloConsentimiento.firmarInformeDigitalmente("INF-1", "MED-1", "H1"));
        assertThrows(UnsupportedOperationException.class, () -> soloConsentimiento.consultarHistorialPruebas("P1"));

        RealizacionInformesService sinInformes = new RealizacionInformesService(
                consentimientoServiceMock, realizacionPruebasServiceMock);
        assertThrows(UnsupportedOperationException.class, () -> sinInformes.consultarInforme("INF-1"));
        assertThrows(UnsupportedOperationException.class, () -> sinInformes.consultarHistorialPruebas("P1"));
    }

    @Test
    @DisplayName("Debe delegar la consulta del historial de pruebas en InformeClinicoServiceImpl (CU-03)")
    void testConsultarHistorialPruebasDelegaCU03() {
        InformeRadiologicoDTO dto = new InformeRadiologicoDTO();
        dto.setId("INF-1");
        when(informeClinicoServiceMock.consultarHistorialPruebas("P1")).thenReturn(List.of(dto));
        when(informeClinicoServiceMock.consultarHistorialPruebas("P1", "MED-1")).thenReturn(List.of(dto));

        List<InformeRadiologicoDTO> historial = service.consultarHistorialPruebas("P1");
        List<InformeRadiologicoDTO> historialPorUsuario = service.consultarHistorialPruebas("P1", "MED-1");

        assertEquals(1, historial.size());
        assertEquals("INF-1", historial.get(0).getId());
        assertEquals(1, historialPorUsuario.size());
        verify(informeClinicoServiceMock).consultarHistorialPruebas("P1");
        verify(informeClinicoServiceMock).consultarHistorialPruebas("P1", "MED-1");
    }

    @Test
    @DisplayName("Debe delegar visor DICOM y sobrecargas de realizacion de pruebas por interfaz comun")
    void testDelegacionVisorYConsultasRealizacion() {
        byte[] dicom = new byte[]{1, 2, 3};
        when(informeClinicoServiceMock.cargarSerieDicomVisor("UID-1", "RAD-1", "PAC-1")).thenReturn(dicom);
        assertArrayEquals(dicom, service.cargarSerieDicomVisor("UID-1", "RAD-1", "PAC-1"));

        RegistroRealizacionDTO reg = new RegistroRealizacionDTO();
        reg.setId("REG-1");
        when(realizacionPruebasServiceMock.registrarRealizacion(reg, "PAC-1", "PRU-RM", true)).thenReturn(reg);
        when(realizacionPruebasServiceMock.consultarPorCitaId("CITA-1")).thenReturn(Optional.of(reg));
        when(realizacionPruebasServiceMock.consultarPorStudyInstanceUID("UID-1")).thenReturn(Optional.of(reg));

        assertSame(reg, service.registrarRealizacionPrueba(reg, "PAC-1", "PRU-RM", true));
        assertTrue(service.consultarRegistroPorCita("CITA-1").isPresent());
        assertTrue(service.consultarRegistroPorStudyInstanceUID("UID-1").isPresent());
    }
}
