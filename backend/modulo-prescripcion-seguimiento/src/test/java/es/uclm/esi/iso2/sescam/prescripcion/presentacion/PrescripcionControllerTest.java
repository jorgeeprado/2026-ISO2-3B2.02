package es.uclm.esi.iso2.sescam.prescripcion.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IPrescripcionService;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.IPrescripcionAutorizadaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrescripcionControllerTest {

    @Mock
    private IPrescripcionService service;

    @Mock
    private IPrescripcionAutorizadaService autorizada;

    private PrescripcionController controller;

    @BeforeEach
    void setUp() {
        controller = new PrescripcionController(service);
    }

    @Test
    void rechazaServicioNulo() {
        assertThrows(NullPointerException.class, () -> new PrescripcionController((IPrescripcionService) null));
    }

    @Test
    void exponeLaConsultaPorIdentificador() {
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        when(service.consultarSolicitud("PRES-1")).thenReturn(solicitud);

        assertSame(solicitud, controller.consultarSolicitud("PRES-1"));
        verify(service).consultarSolicitud("PRES-1");
    }

    @Test
    void exponeLosListadosPorPacienteYMedico() {
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        when(service.listarSolicitudesPorPaciente("PAC-1")).thenReturn(List.of(solicitud));
        when(service.listarSolicitudesPorMedico("MED-1")).thenReturn(List.of(solicitud));

        assertEquals(List.of(solicitud), controller.listarSolicitudesPorPaciente("PAC-1"));
        assertEquals(List.of(solicitud), controller.listarSolicitudesPorMedico("MED-1"));
        verify(service).listarSolicitudesPorPaciente("PAC-1");
        verify(service).listarSolicitudesPorMedico("MED-1");
    }

    @Test
    void exponeLasOperacionesDePrescripcionSinAlterarElContrato() {
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        when(service.prescribirPrueba(solicitud)).thenReturn(solicitud);
        when(service.prescribirSeguimientoPeriodico(solicitud, 6)).thenReturn(solicitud);

        assertSame(solicitud, controller.prescribirPrueba(solicitud));
        assertSame(solicitud, controller.prescribirSeguimientoPeriodico(solicitud, 6));
        verify(service).prescribirPrueba(solicitud);
        verify(service).prescribirSeguimientoPeriodico(solicitud, 6);
    }

    @Test
    void rechazaServicioAutorizadoNulo() {
        assertThrows(NullPointerException.class,
                () -> new PrescripcionController((IPrescripcionAutorizadaService) null));
    }

    @Test
    void sinServicioAutorizadoLasOperacionesConUsuarioFallanCerradas() {
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();

        assertThrows(IllegalStateException.class, () -> controller.prescribirPrueba("MED-1", solicitud));
        assertThrows(IllegalStateException.class,
                () -> controller.prescribirSeguimientoPeriodico("MED-1", solicitud, 6));
        assertThrows(IllegalStateException.class,
                () -> controller.consultarSeguimientoPaciente("MED-1", "PAC-1"));
        verifyNoInteractions(service);
    }

    @Test
    void delegaLasOperacionesAutorizadasConElUsuario() {
        PrescripcionController seguro = new PrescripcionController(autorizada);
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        when(autorizada.prescribirPrueba("MED-1", solicitud)).thenReturn(solicitud);
        when(autorizada.prescribirSeguimientoPeriodico("MED-1", solicitud, 6)).thenReturn(solicitud);
        when(autorizada.consultarSeguimientoPaciente("MED-1", "PAC-1")).thenReturn(List.of(solicitud));
        when(autorizada.consultarSolicitud("PRES-1")).thenReturn(solicitud);

        assertSame(solicitud, seguro.prescribirPrueba("MED-1", solicitud));
        assertSame(solicitud, seguro.prescribirSeguimientoPeriodico("MED-1", solicitud, 6));
        assertEquals(List.of(solicitud), seguro.consultarSeguimientoPaciente("MED-1", "PAC-1"));
        assertSame(solicitud, seguro.consultarSolicitud("PRES-1"));
    }

    @Test
    void propagaElRechazoRbacDelDominio() {
        PrescripcionController seguro = new PrescripcionController(autorizada);
        when(autorizada.prescribirPrueba(eq("PAC-1"), any())).thenThrow(new SecurityException("denegado"));

        assertThrows(SecurityException.class, () -> seguro.prescribirPrueba("PAC-1", new SolicitudPruebaDTO()));
    }

    @Test
    void delegaAutogeneracionDelSiguienteCiclo() {
        SolicitudPruebaDTO siguiente = new SolicitudPruebaDTO();
        when(service.autogenerarSiguienteCicloSeguimiento("PRES-1")).thenReturn(siguiente);

        assertSame(siguiente,
                controller.autogenerarSiguienteCicloSeguimiento("PRES-1"));
        verify(service).autogenerarSiguienteCicloSeguimiento("PRES-1");
    }
}
