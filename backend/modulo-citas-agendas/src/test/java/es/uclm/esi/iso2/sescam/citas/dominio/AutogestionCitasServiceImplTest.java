package es.uclm.esi.iso2.sescam.citas.dominio;

import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoCita;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaCitasService;
import es.uclm.esi.iso2.sescam.common.interfaces.IPrescripcionService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutogestionCitasServiceImplTest {

    @Mock
    private IUsuariosSeguridadService usuariosSeguridadService;
    @Mock
    private ConsultaCitasService consultaCitasService;
    @Mock
    private IPrescripcionService prescripcionService;

    private AutogestionCitasServiceImpl service;

    @Test
    void listarCitasPorPacienteRecopilaCitasDeSusSolicitudesYFiltraLasAjena() {
        service = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, consultaCitasService, prescripcionService);
        when(usuariosSeguridadService.obtenerPaciente("PAC-1")).thenReturn(new PacienteDTO());
        SolicitudPruebaDTO primeraSolicitud = solicitud("SOL-1");
        SolicitudPruebaDTO solicitudSinId = solicitud(" ");
        SolicitudPruebaDTO segundaSolicitud = solicitud("SOL-2");
        when(prescripcionService.listarSolicitudesPorPaciente("PAC-1"))
                .thenReturn(Arrays.asList(primeraSolicitud, null, solicitudSinId,
                        primeraSolicitud, segundaSolicitud));

        CitaDTO citaPaciente = cita("CITA-1", "PAC-1");
        CitaDTO citaAjena = cita("CITA-2", "PAC-2");
        when(consultaCitasService.listarCitasPorSolicitud("SOL-1"))
                .thenReturn(Arrays.asList(citaPaciente, null, citaAjena));
        when(consultaCitasService.listarCitasPorSolicitud("SOL-2")).thenReturn(null);

        assertEquals(List.of(citaPaciente), service.listarCitasPorPaciente("PAC-1"));

        verify(usuariosSeguridadService).obtenerPaciente("PAC-1");
        verify(prescripcionService).listarSolicitudesPorPaciente("PAC-1");
        verify(consultaCitasService).listarCitasPorSolicitud("SOL-1");
        verify(consultaCitasService).listarCitasPorSolicitud("SOL-2");
    }

    @Test
    void listarCitasPorPacienteSinSolicitudesDevuelveListaVacia() {
        service = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, consultaCitasService, prescripcionService);
        when(usuariosSeguridadService.obtenerPaciente("PAC-1")).thenReturn(new PacienteDTO());
        when(prescripcionService.listarSolicitudesPorPaciente("PAC-1")).thenReturn(null);

        assertEquals(List.of(), service.listarCitasPorPaciente("PAC-1"));

        verifyNoInteractions(consultaCitasService);
    }

    @Test
    void listarCitasPorPacienteConListaDeSolicitudesVaciaDevuelveListaVacia() {
        service = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, consultaCitasService, prescripcionService);
        when(usuariosSeguridadService.obtenerPaciente("PAC-1")).thenReturn(new PacienteDTO());
        when(prescripcionService.listarSolicitudesPorPaciente("PAC-1")).thenReturn(List.of());

        assertEquals(List.of(), service.listarCitasPorPaciente("PAC-1"));

        verifyNoInteractions(consultaCitasService);
    }

    @Test
    void listarCitasPorPacienteRechazaPacienteNoIdentificado() {
        service = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, consultaCitasService, prescripcionService);

        assertThrows(IllegalArgumentException.class, () -> service.listarCitasPorPaciente(" "));

        verifyNoInteractions(usuariosSeguridadService, prescripcionService, consultaCitasService);
    }

    @Test
    void listarCitasPorPacienteRechazaPacienteInexistente() {
        service = new AutogestionCitasServiceImpl(
                usuariosSeguridadService, consultaCitasService, prescripcionService);
        when(usuariosSeguridadService.obtenerPaciente("PAC-X")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.listarCitasPorPaciente("PAC-X"));

        verifyNoInteractions(prescripcionService, consultaCitasService);
    }

    @Test
    void constructorDeCompatibilidadNoPermiteListarSinServicioDePrescripcion() {
        AutogestionCitasServiceImpl servicioCompatible =
                new AutogestionCitasServiceImpl(usuariosSeguridadService, consultaCitasService);
        when(usuariosSeguridadService.obtenerPaciente("PAC-1")).thenReturn(new PacienteDTO());

        assertThrows(IllegalStateException.class,
                () -> servicioCompatible.listarCitasPorPaciente("PAC-1"));

        verifyNoInteractions(prescripcionService, consultaCitasService);
    }

    private SolicitudPruebaDTO solicitud(String id) {
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        solicitud.setId(id);
        return solicitud;
    }

    private CitaDTO cita(String id, String pacienteId) {
        return new CitaDTO(
                id, "SOL-1", pacienteId, "TAC", LocalDateTime.of(2026, 12, 1, 10, 0),
                30, "SALA-1", "MED-1", EstadoCita.PROGRAMADA, null);
    }
}
