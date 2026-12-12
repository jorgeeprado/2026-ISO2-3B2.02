package es.uclm.esi.iso2.sescam.informes.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias :: InformesDicomController (CU-09 / CU-03 desacoplado RNF-09)")
class InformesDicomControllerTest {

    @Mock
    private IRealizacionInformesService realizacionInformesServiceMock;

    private InformesDicomController controller;

    @BeforeEach
    void setUp() {
        controller = new InformesDicomController(realizacionInformesServiceMock);
    }

    @Test
    @DisplayName("Debe delegar creacion, consulta, firma, visor DICOM e historial exclusivamente en IRealizacionInformesService")
    void testOperacionesController() {
        InformeRadiologicoDTO dto = new InformeRadiologicoDTO();
        dto.setId("INF-10");
        byte[] bytes = new byte[]{10, 20};

        when(realizacionInformesServiceMock.crearInforme(dto)).thenReturn(dto);
        when(realizacionInformesServiceMock.consultarInforme("INF-10")).thenReturn(dto);
        when(realizacionInformesServiceMock.firmarInformeDigitalmente("INF-10", "RAD-1", "HASH-1")).thenReturn(dto);
        when(realizacionInformesServiceMock.cargarSerieDicomVisor("UID-1", "RAD-1", "PAC-1")).thenReturn(bytes);
        when(realizacionInformesServiceMock.consultarHistorialPruebas("PAC-1")).thenReturn(List.of(dto));
        when(realizacionInformesServiceMock.consultarHistorialPruebas("PAC-1", "MED-1")).thenReturn(List.of(dto));

        assertSame(dto, controller.crearBorradorInforme(dto));
        assertSame(dto, controller.consultarInforme("INF-10"));
        assertSame(dto, controller.firmarInforme("INF-10", "RAD-1", "HASH-1"));
        assertArrayEquals(bytes, controller.cargarEstudioEnVisorDicom("UID-1", "RAD-1", "PAC-1"));
        assertEquals(1, controller.consultarHistorialPaciente("PAC-1").size());
        assertEquals(1, controller.consultarHistorialPacientePorUsuario("PAC-1", "MED-1").size());

        verify(realizacionInformesServiceMock).crearInforme(dto);
        verify(realizacionInformesServiceMock).consultarInforme("INF-10");
        verify(realizacionInformesServiceMock).firmarInformeDigitalmente("INF-10", "RAD-1", "HASH-1");
        verify(realizacionInformesServiceMock).cargarSerieDicomVisor("UID-1", "RAD-1", "PAC-1");
        verify(realizacionInformesServiceMock).consultarHistorialPruebas("PAC-1");
        verify(realizacionInformesServiceMock).consultarHistorialPruebas("PAC-1", "MED-1");
    }

    @Test
    @DisplayName("Debe rechazar dependencia nula en constructor")
    void testConstructorNulo() {
        assertThrows(NullPointerException.class, () -> new InformesDicomController(null));
    }
}
