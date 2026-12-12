package es.uclm.esi.iso2.sescam.notificaciones.presentacion;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.uclm.esi.iso2.sescam.common.dto.FiltroNotificacionDTO;
import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoNotificacion;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.IGestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.EstadoEnvio;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionDeliveryException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionDispatchException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class NotificacionRestControllerTest {

    @Mock
    private INotificacionesCalidadService service;

    @Mock
    private IGestionIncidenciasService incidencias;

    @Mock
    private IUsuariosSeguridadService seguridad;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificacionController(service, incidencias, seguridad))
                .setControllerAdvice(new NotificacionExceptionHandler())
                .build();
    }

    @Test
    void getFiltraNotificacionesYDevuelveJson() throws Exception {
        NotificacionDTO dto = crearDto();
        when(service.consultarNotificacionesPorUsuario(any(FiltroNotificacionDTO.class)))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/notificaciones")
                        .header("X-Usuario-Id", "paciente-1")
                        .param("usuarioId", "paciente-1")
                        .param("leida", "false")
                        .param("fechaDesde", "2026-11-01T00:00:00")
                        .param("fechaHasta", "2026-11-07T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("n-1"))
                .andExpect(jsonPath("$[0].notificacionId").value(12))
                .andExpect(jsonPath("$[0].leida").value(false));
    }

    @Test
    void putMarcaComoLeidaYDevuelve404CuandoNoExiste() throws Exception {
        NotificacionDTO dto = crearDto();
        dto.setLeida(true);
        when(service.marcarComoLeida(12L)).thenReturn(dto);

        when(service.consultarNotificaciones("paciente-1")).thenReturn(List.of(crearDto()));
        mockMvc.perform(put("/api/notificaciones/12/leida").header("X-Usuario-Id", "paciente-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true));

        mockMvc.perform(put("/api/notificaciones/99/leida").header("X-Usuario-Id", "paciente-1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe la notificación con id 99"));
    }

    @Test
    void getPaginaElResultadoYRechazaParametrosFueraDeRango() throws Exception {
        NotificacionDTO primera = crearDto();
        NotificacionDTO segunda = crearDto();
        segunda.setId("n-2");
        when(service.consultarNotificacionesPorUsuario(any(FiltroNotificacionDTO.class)))
                .thenReturn(List.of(primera, segunda));

        mockMvc.perform(consulta()
                        .param("pagina", "1").param("tamano", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("n-2"));
        mockMvc.perform(consulta().param("pagina", "0"))
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(consulta().param("tamano", "1"))
                .andExpect(jsonPath("$[0].id").value("n-1"));
        for (String[] invalido : new String[][] {{"pagina", "-1"}, {"tamano", "0"}, {"tamano", "101"}}) {
            mockMvc.perform(consulta()
                            .param(invalido[0], invalido[1]))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void fechaMalFormadaDevuelve400() throws Exception {
        mockMvc.perform(consulta().param("fechaDesde", "no-es-una-fecha"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinUsuarioIdentificadoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/notificaciones").param("usuarioId", "paciente-1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/notificaciones/12/leida").header("X-Usuario-Id", "  "))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/notificaciones/alertas-hallazgo-critico")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service, seguridad);
    }

    @Test
    void nadieConsultaElBuzonDeOtroUsuario() throws Exception {
        mockMvc.perform(get("/api/notificaciones").header("X-Usuario-Id", "paciente-2")
                        .param("usuarioId", "paciente-1"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void marcarUnaNotificacionAjenaDevuelve404SinModificarla() throws Exception {
        when(service.consultarNotificaciones("paciente-2")).thenReturn(List.of());

        mockMvc.perform(put("/api/notificaciones/12/leida").header("X-Usuario-Id", "paciente-2"))
                .andExpect(status().isNotFound());
        verify(service, never()).marcarComoLeida(any());
    }

    @Test
    void emitirAlertaSinPermisoDevuelve403() throws Exception {
        when(seguridad.verificarPermiso("medico-7", "EMITIR_ALERTA_CRITICA")).thenReturn(false);

        mockMvc.perform(postAlerta()).andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void emitirAlertaSinPoderComprobarElPermisoDevuelve503() throws Exception {
        when(seguridad.verificarPermiso("medico-7", "EMITIR_ALERTA_CRITICA"))
                .thenThrow(new UnsupportedOperationException("sin CU-18"));
        mockMvc.perform(postAlerta()).andExpect(status().isServiceUnavailable());

        MockMvc sinRbac = MockMvcBuilders.standaloneSetup(new NotificacionController(service, incidencias))
                .setControllerAdvice(new NotificacionExceptionHandler())
                .build();
        sinRbac.perform(postAlerta()).andExpect(status().isServiceUnavailable());
        verifyNoInteractions(service);
    }

    @Test
    void postEmiteAlertaDeHallazgoCriticoYDevuelve201() throws Exception {
        autorizarAlertas();
        NotificacionDTO dto = crearDto();
        dto.setTipo(TipoNotificacion.ALERTA_HALLAZGO_CRITICO);
        when(service.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"))
                .thenReturn(dto);

        mockMvc.perform(postAlerta())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("ALERTA_HALLAZGO_CRITICO"))
                .andExpect(jsonPath("$.id").value("n-1"));
    }

    @Test
    void postAlertaConDatosInvalidosDevuelve400() throws Exception {
        autorizarAlertas();
        when(service.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"))
                .thenThrow(new IllegalArgumentException("informeId es obligatorio"));

        mockMvc.perform(postAlerta())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("informeId es obligatorio"));
        mockMvc.perform(post("/api/notificaciones/alertas-hallazgo-critico").header("X-Usuario-Id", "medico-7"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postAlertaConFalloDeCanalDevuelve502ConElEstado() throws Exception {
        autorizarAlertas();
        when(service.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"))
                .thenThrow(new NotificacionDispatchException(
                        "n-9", EstadoEnvio.PARCIAL, new NotificacionDeliveryException("SMS caido")));

        mockMvc.perform(postAlerta())
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.notificacionId").value("n-9"))
                .andExpect(jsonPath("$.estadoEnvio").value("PARCIAL"));
    }

    @Test
    void postAlertaSinCanalesConfiguradosDevuelve503() throws Exception {
        autorizarAlertas();
        when(service.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"))
                .thenThrow(new IllegalStateException("No hay canales configurados"));

        mockMvc.perform(postAlerta())
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("No hay canales configurados"));
    }

    @Test
    void controladorRechazaPeticionDeAlertaNula() {
        autorizarAlertas();
        NotificacionController controller = new NotificacionController(service, incidencias, seguridad);

        assertThrows(IllegalArgumentException.class,
                () -> controller.emitirAlertaHallazgoCritico("medico-7", null));
        verifyNoInteractions(service);
    }

    private void autorizarAlertas() {
        when(seguridad.verificarPermiso("medico-7", "EMITIR_ALERTA_CRITICA")).thenReturn(true);
    }

    private static MockHttpServletRequestBuilder consulta() {
        return get("/api/notificaciones").header("X-Usuario-Id", "paciente-1").param("usuarioId", "paciente-1");
    }

    private static MockHttpServletRequestBuilder postAlerta() {
        return post("/api/notificaciones/alertas-hallazgo-critico")
                .header("X-Usuario-Id", "medico-7")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"medicoPrescriptorId\":\"medico-7\",\"informeId\":\"informe-3\","
                        + "\"detalleAlerta\":\"Hemorragia\"}");
    }

    private static NotificacionDTO crearDto() {
        return new NotificacionDTO(
                "n-1",
                12L,
                "paciente-1",
                TipoNotificacion.RECORDATORIO_CITA,
                "Recordatorio",
                "Mensaje",
                LocalDateTime.parse("2026-11-07T10:00:00"),
                false,
                "cita-1");
    }
}
