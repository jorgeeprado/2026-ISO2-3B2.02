package es.uclm.esi.iso2.sescam.notificaciones.presentacion;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.AccesoDenegadoException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.IGestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.ServicioNoDisponibleException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.UsuarioNoIdentificadoException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class IncidenciaRestControllerTest {

    private static final String RUTA = "/api/notificaciones/incidencias";
    private static final String JSON_VALIDO = """
            {"pacienteId":"paciente-1","tipo":"TECNICA","descripcion":"Sala sin climatizar"}
            """;

    @Mock
    private INotificacionesCalidadService service;

    @Mock
    private IGestionIncidenciasService incidencias;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificacionController(service, incidencias))
                .setControllerAdvice(new NotificacionExceptionHandler())
                .build();
    }

    @Test
    void postRegistraYDevuelve201ConElRecurso() throws Exception {
        when(incidencias.registrar(any(IncidenciaDTO.class), eq("paciente-1"), eq("127.0.0.1")))
                .thenReturn(registrada());

        mockMvc.perform(post(RUTA)
                        .header("X-Usuario-Id", "paciente-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("i-1"))
                .andExpect(jsonPath("$.tipo").value("TECNICA"))
                // El formato de la fecha lo fija el ObjectMapper de la aplicación integradora.
                .andExpect(jsonPath("$.fechaRegistro").exists());

        verifyNoInteractions(service);
    }

    @Test
    void getDevuelveLasIncidenciasDelPaciente() throws Exception {
        when(incidencias.consultarPorPaciente("paciente-1", "medico-1", "127.0.0.1"))
                .thenReturn(List.of(registrada()));

        mockMvc.perform(get(RUTA).param("pacienteId", "paciente-1").header("X-Usuario-Id", "medico-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("i-1"));
    }

    @Test
    void sinCabeceraDeUsuarioDevuelve401() throws Exception {
        when(incidencias.registrar(any(), eq(null), any())).thenThrow(new UsuarioNoIdentificadoException());

        mockMvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Debe identificarse para realizar esta operación"));
    }

    @Test
    void accesoDenegadoDevuelve403() throws Exception {
        when(incidencias.consultarPorPaciente(any(), any(), any()))
                .thenThrow(new AccesoDenegadoException("No tiene permiso"));

        mockMvc.perform(get(RUTA).param("pacienteId", "paciente-1").header("X-Usuario-Id", "paciente-2"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("No tiene permiso"));
    }

    @Test
    void datosInvalidosDevuelven400() throws Exception {
        when(incidencias.registrar(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("puntuacionSatisfaccion debe estar entre 1 y 5"));

        mockMvc.perform(post(RUTA)
                        .header("X-Usuario-Id", "paciente-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("puntuacionSatisfaccion debe estar entre 1 y 5"));
    }

    @Test
    void dependenciaCaidaDevuelve503() throws Exception {
        when(incidencias.registrar(any(), any(), any()))
                .thenThrow(new ServicioNoDisponibleException("Inténtelo más tarde", new RuntimeException()));

        mockMvc.perform(post(RUTA)
                        .header("X-Usuario-Id", "paciente-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("Inténtelo más tarde"));
    }

    @Test
    void categoriaDesconocidaDevuelve400ConLosValoresValidos() throws Exception {
        mockMvc.perform(post(RUTA)
                        .header("X-Usuario-Id", "paciente-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pacienteId\":\"paciente-1\",\"tipo\":\"OTRA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString(
                        "REACCION_ADVERSA_CONTRASTE")));

        verifyNoInteractions(incidencias);
    }

    @Test
    void jsonMalFormadoOCuerpoAusenteDevuelven400ConMensaje() throws Exception {
        for (String cuerpo : List.of("{mal", "")) {
            mockMvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").isNotEmpty());
        }
        verifyNoInteractions(incidencias);
    }

    @Test
    void consultaSinPacienteDevuelve400IndicandoElParametro() throws Exception {
        mockMvc.perform(get(RUTA).header("X-Usuario-Id", "paciente-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Falta el parámetro obligatorio 'pacienteId'"));
    }

    @Test
    void sinGestionConfiguradaFallaExplicitamente() {
        NotificacionController sinIncidencias = new NotificacionController(service);

        assertThrows(IllegalStateException.class, () -> sinIncidencias.consultarIncidencias(
                "paciente-1", "paciente-1", new MockHttpServletRequest()));
        assertThrows(NullPointerException.class, () -> new NotificacionController(service, null));
    }

    private static IncidenciaDTO registrada() {
        return new IncidenciaDTO("i-1", "paciente-1", null, TipoIncidencia.TECNICA,
                "Sala sin climatizar", null, LocalDateTime.parse("2026-12-01T10:00:00"));
    }
}
