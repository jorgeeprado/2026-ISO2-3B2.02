package es.uclm.esi.iso2.sescam.notificaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaCitasService;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.GestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.ServicioNoDisponibleException;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IIncidenciaRepository;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IncidenciaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.notificaciones.presentacion.NotificacionController;
import es.uclm.esi.iso2.sescam.notificaciones.presentacion.NotificacionExceptionHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Pruebas de calidad ISO/IEC 25010 del Módulo 4 aplicadas a CU-04.
 *
 * <p>La matriz RBAC real pertenece al Módulo 5 y no puede importarse (RNF-09), por lo que aquí se simula
 * con un mock que reproduce los permisos de incidencias y encuestas por rol.</p>
 */
@ExtendWith(MockitoExtension.class)
class ModuloNotificacionesCalidadIso25010Test {

    private static final Duration LIMITE_TRANSACCIONAL = Duration.ofMillis(1500);
    private static final String RUTA = "/api/notificaciones/incidencias";

    private static final Set<String> PERMISOS_PACIENTE = Set.of("COMUNICAR_INCIDENCIA", "REALIZAR_ENCUESTA");

    private static final Map<String, RolUsuario> USUARIOS = Map.of(
            "paciente-1", RolUsuario.PACIENTE,
            "paciente-2", RolUsuario.PACIENTE,
            "medico-1", RolUsuario.MEDICO,
            "admision-1", RolUsuario.ADMINISTRATIVO_ADMISION);

    @Mock
    private IUsuariosSeguridadService seguridad;

    @Mock
    private ConsultaCitasService citas;

    @Mock
    private IAuditoriaService auditoria;

    @Mock
    private INotificacionesCalidadService notificaciones;

    private IIncidenciaRepository repository;
    private GestionIncidenciasService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        lenient().when(seguridad.verificarPermiso(anyString(), anyString())).thenAnswer(invocation ->
                autoriza(invocation.getArgument(0), invocation.getArgument(1)));
        lenient().when(citas.obtenerCita(anyString())).thenAnswer(invocation -> {
            CitaDTO cita = new CitaDTO();
            cita.setId(invocation.getArgument(0));
            cita.setPacienteId(cita.getId().startsWith("cita-medico") ? "medico-1" : "paciente-1");
            return cita;
        });
        repository = new IncidenciaRepositoryInMemory();
        service = new GestionIncidenciasService(repository, seguridad, citas, auditoria, Clock.systemUTC());
        mockMvc = mockMvc(service);
    }

    /**
     * Eficiencia de desempeño. RNF-01 fija 1,5 s por transacción con 200 usuarios. RNF-02 (3 s) es propio
     * del visor DICOM y no aplica a este módulo; se exige también aquí el límite más estricto.
     */
    @Nested
    class Eficiencia {

        @Test
        void doscientosRegistrosConcurrentesTerminanDentroDelLimite() {
            ExecutorService usuarios = Executors.newFixedThreadPool(20);
            try {
                assertTimeout(LIMITE_TRANSACCIONAL, () -> {
                    List<Future<IncidenciaDTO>> resultados = new ArrayList<>();
                    for (int i = 0; i < 200; i++) {
                        String citaId = "cita-" + i;
                        resultados.add(usuarios.submit(
                                () -> service.registrar(encuesta(citaId), "paciente-1", "ip")));
                    }
                    for (Future<IncidenciaDTO> resultado : resultados) {
                        resultado.get();
                    }
                });
            } finally {
                usuarios.shutdownNow();
            }
            assertEquals(200, repository.buscarPorPaciente("paciente-1").size());
        }

        @Test
        void consultarUnHistorialVoluminosoRespondeDentroDelLimite() {
            for (int i = 0; i < 2000; i++) {
                service.registrar(encuesta("cita-" + i));
            }

            List<IncidenciaDTO> resultado = assertTimeout(LIMITE_TRANSACCIONAL,
                    () -> service.consultarPorPaciente("paciente-1", "paciente-1", "ip"));

            assertEquals(2000, resultado.size());
        }

        @Test
        void elEndpointRegistraYConsultaDentroDelLimite() throws Exception {
            // Calentamiento: la inicialización de Jackson y MockMvc no forma parte de la transacción.
            assertEquals(201, estado(registro("paciente-1", jsonEncuesta(4))));

            assertTimeout(LIMITE_TRANSACCIONAL, () -> {
                assertEquals(201, estado(registro("paciente-1", jsonEncuesta(5).replace("cita-1", "cita-2"))));
                assertEquals(200, estado(consulta("paciente-1", "paciente-1")));
            });
        }
    }

    @Nested
    class Seguridad {

        @ParameterizedTest
        @ValueSource(strings = {
            "{\"pacienteId\":\"paciente-1\",\"citaId\":\"c\",\"puntuacionSatisfaccion\":0}",
            "{\"pacienteId\":\"paciente-1\",\"citaId\":\"c\",\"puntuacionSatisfaccion\":6}",
            "{\"pacienteId\":\"paciente-1\",\"citaId\":\"c\",\"puntuacionSatisfaccion\":\"cinco\"}",
            "{\"pacienteId\":\"paciente-1\",\"tipo\":\"INVENTADA\",\"descripcion\":\"d\"}",
            "{\"pacienteId\":\"paciente-1\",\"tipo\":\"TECNICA\"}",
            "{\"pacienteId\":\"\",\"tipo\":\"TECNICA\",\"descripcion\":\"d\"}",
            "{\"pacienteId\":\"paciente-1\"}",
            "{no-es-json"
        })
        void rechazaEntradasInvalidasSinPersistir(String cuerpo) throws Exception {
            assertEquals(400, estado(registro("paciente-1", cuerpo)));

            assertTrue(repository.buscarPorPaciente("paciente-1").isEmpty());
        }

        @ParameterizedTest
        @CsvSource({
            "paciente-2,   403",
            "admision-1,   403",
            "desconocido,  403",
            "medico-1,     201",
            "paciente-1,   201"
        })
        void aplicaRbacAlRegistrarUnaIncidenciaDePaciente1(String usuario, int esperado) throws Exception {
            assertEquals(esperado, estado(registro(usuario, jsonIncidencia(TipoIncidencia.TECNICA))));

            assertEquals(esperado == 201 ? 1 : 0, repository.buscarPorPaciente("paciente-1").size());
        }

        @Test
        void sinIdentificarseNoSePuedeRegistrarNiConsultar() throws Exception {
            assertEquals(401, estado(post(RUTA)
                    .contentType(MediaType.APPLICATION_JSON).content(jsonEncuesta(4))));
            assertEquals(401, estado(get(RUTA).param("pacienteId", "paciente-1")));
            verifyNoInteractions(seguridad);
        }

        @Test
        void unPacienteNoLeeLasIncidenciasDeOtro() throws Exception {
            assertEquals(403, estado(consulta("paciente-2", "paciente-1")));
        }

        @Test
        void elMedicoHeredaLaEncuestaDelPacienteSoloParaSiMismo() throws Exception {
            String propia = "{\"pacienteId\":\"medico-1\",\"citaId\":\"cita-medico\","
                    + "\"puntuacionSatisfaccion\":4}";

            assertEquals(201, estado(registro("medico-1", propia)));
            assertEquals(403, estado(registro("medico-1", jsonEncuesta(4))));
        }

        @Test
        void lasIncidenciasClinicasSeAuditanAlCrearseYAlLeerse() throws Exception {
            assertEquals(201, estado(registro(
                    "medico-1", jsonIncidencia(TipoIncidencia.CLINICA))));
            assertEquals(200, estado(consulta("medico-1", "paciente-1")));

            InOrder orden = inOrder(auditoria);
            orden.verify(auditoria).registrarAccesoClinico(
                    org.mockito.ArgumentMatchers.eq("medico-1"),
                    org.mockito.ArgumentMatchers.eq("paciente-1"),
                    org.mockito.ArgumentMatchers.eq("CREACION"), anyString(), anyString());
            orden.verify(auditoria).registrarAccesoClinico(
                    org.mockito.ArgumentMatchers.eq("medico-1"),
                    org.mockito.ArgumentMatchers.eq("paciente-1"),
                    org.mockito.ArgumentMatchers.eq("LECTURA"), anyString(), anyString());
        }
    }

    @Nested
    class Fiabilidad {

        @Mock
        private IIncidenciaRepository repositorioCaido;

        @Test
        void laCaidaDelRepositorioSeTraduceEnUnErrorControladoSinDetallesInternos() throws Exception {
            when(repositorioCaido.guardar(any()))
                    .thenThrow(new RuntimeException("jdbc:h2 password=secreto"));
            when(repositorioCaido.buscarPorPaciente("paciente-1"))
                    .thenThrow(new RuntimeException("jdbc:h2 password=secreto"));
            MockMvc conCaida = mockMvc(new GestionIncidenciasService(
                    repositorioCaido, seguridad, citas, auditoria, Clock.systemUTC()));

            for (MockHttpServletRequestBuilder peticion : List.of(
                    registro("paciente-1", jsonEncuesta(4)),
                    registro("paciente-1", jsonIncidencia(TipoIncidencia.TECNICA)),
                    consulta("paciente-1", "paciente-1"))) {
                var respuesta = conCaida.perform(peticion).andReturn().getResponse();
                assertEquals(503, respuesta.getStatus());
                assertFalse(respuesta.getContentAsString(StandardCharsets.UTF_8).contains("secreto"));
            }
        }

        @Test
        void siFallaElRbacNoSeAutorizaNiSePersiste() throws Exception {
            when(seguridad.verificarPermiso(anyString(), anyString()))
                    .thenThrow(new RuntimeException("caído"));

            assertEquals(503, estado(registro("paciente-1", jsonEncuesta(4))));
            assertTrue(repository.buscarPorPaciente("paciente-1").isEmpty());
        }

        @Test
        void siFallaLaConsultaDeCitasNoSePersiste() throws Exception {
            when(citas.obtenerCita(anyString())).thenThrow(new RuntimeException("caído"));

            assertEquals(503, estado(registro("paciente-1", jsonEncuesta(4))));
            assertTrue(repository.buscarPorPaciente("paciente-1").isEmpty());
        }

        @Test
        void siFallaLaAuditoriaNoQuedaNingunDatoClinicoSinTraza() {
            doThrow(new RuntimeException("caído")).when(auditoria)
                    .registrarAccesoClinico(any(), any(), any(), any(), any());

            assertThrows(ServicioNoDisponibleException.class,
                    () -> service.registrar(incidencia(TipoIncidencia.CLINICA)));

            assertTrue(repository.buscarPorPaciente("paciente-1").isEmpty());
        }

        @Test
        void elServicioSeRecuperaCuandoVuelveLaDependencia() {
            when(citas.obtenerCita("cita-1"))
                    .thenThrow(new RuntimeException("caído"))
                    .thenReturn(new CitaDTO("cita-1", null, "paciente-1", null, null, 0,
                            null, null, null, null));

            assertThrows(ServicioNoDisponibleException.class, () -> service.registrar(encuesta()));
            assertDoesNotThrow(() -> service.registrar(encuesta()));
            verify(citas, org.mockito.Mockito.times(2)).obtenerCita("cita-1");
        }
    }

    @Nested
    class Usabilidad {

        @ParameterizedTest
        @CsvSource(delimiter = '|', value = {
            "paciente-1 | {\"pacienteId\":\"paciente-1\",\"citaId\":\"c\",\"puntuacionSatisfaccion\":9} "
                    + "| 400 | entre 1 y 5",
            "paciente-1 | {\"pacienteId\":\"paciente-1\",\"tipo\":\"TECNICA\"} "
                    + "| 400 | descripcion es obligatoria",
            "paciente-1 | {\"pacienteId\":\"paciente-1\",\"tipo\":\"X\"} | 400 | Valores válidos",
            "paciente-2 | {\"pacienteId\":\"paciente-1\",\"tipo\":\"TECNICA\",\"descripcion\":\"d\"} "
                    + "| 403 | No tiene permiso"
        })
        void cadaErrorTieneCodigoCoherenteYMensajeComprensible(
                String usuario, String cuerpo, int codigo, String fragmento) throws Exception {
            var respuesta = mockMvc.perform(registro(usuario, cuerpo)).andReturn().getResponse();

            assertEquals(codigo, respuesta.getStatus());
            String texto = respuesta.getContentAsString(StandardCharsets.UTF_8);
            assertTrue(texto.startsWith("{\"error\":"), texto);
            assertTrue(texto.contains(fragmento), texto);
            assertFalse(texto.contains("Exception"), texto);
        }
    }

    @Nested
    class Mantenibilidad {

        @Test
        void elPomSoloDependeDelModuloComunDentroDelProyecto() throws Exception {
            NodeList dependencias = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(Path.of("pom.xml").toFile())
                    .getElementsByTagName("dependency");

            List<String> delProyecto = new ArrayList<>();
            for (int i = 0; i < dependencias.getLength(); i++) {
                Element dependencia = (Element) dependencias.item(i);
                if (texto(dependencia, "groupId").equals("es.uclm.esi.iso2")) {
                    delProyecto.add(texto(dependencia, "artifactId"));
                }
            }

            assertEquals(List.of("modulo-common-interfaces"), delProyecto);
        }

        @Test
        void elCodigoNoImportaPaquetesDeOtrosModulos() throws IOException {
            Pattern referencia = Pattern.compile("es\\.uclm\\.esi\\.iso2\\.sescam\\.(\\w+)");
            List<Path> fuentes;
            try (Stream<Path> rutas = Files.walk(Path.of("src", "main", "java"))) {
                fuentes = rutas.filter(ruta -> ruta.toString().endsWith(".java")).toList();
            }
            assertFalse(fuentes.isEmpty());

            for (Path fuente : fuentes) {
                Matcher matcher = referencia.matcher(Files.readString(fuente));
                while (matcher.find()) {
                    assertTrue(Set.of("common", "notificaciones").contains(matcher.group(1)),
                            fuente + " referencia " + matcher.group());
                }
            }
        }

        private String texto(Element elemento, String etiqueta) {
            return elemento.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
        }
    }

    private static boolean autoriza(String usuarioId, String permiso) {
        RolUsuario rol = USUARIOS.get(usuarioId);
        if (rol == RolUsuario.PACIENTE) {
            return PERMISOS_PACIENTE.contains(permiso);
        }
        // RN-05: el médico hereda los permisos del paciente y añade los propios.
        return rol == RolUsuario.MEDICO
                && (PERMISOS_PACIENTE.contains(permiso) || permiso.equals("REGISTRAR_INCIDENCIA"));
    }

    private MockMvc mockMvc(GestionIncidenciasService incidencias) {
        return MockMvcBuilders.standaloneSetup(new NotificacionController(notificaciones, incidencias))
                .setControllerAdvice(new NotificacionExceptionHandler())
                .build();
    }

    private int estado(MockHttpServletRequestBuilder peticion) throws Exception {
        return mockMvc.perform(peticion).andReturn().getResponse().getStatus();
    }

    private static MockHttpServletRequestBuilder registro(String usuarioId, String cuerpo) {
        return post(RUTA)
                .header("X-Usuario-Id", usuarioId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo);
    }

    private static MockHttpServletRequestBuilder consulta(String usuarioId, String pacienteId) {
        return get(RUTA).header("X-Usuario-Id", usuarioId).param("pacienteId", pacienteId);
    }

    private static IncidenciaDTO encuesta() {
        return encuesta("cita-1");
    }

    private static IncidenciaDTO encuesta(String citaId) {
        return new IncidenciaDTO(null, "paciente-1", citaId, null, null, 4, null);
    }

    private static IncidenciaDTO incidencia(TipoIncidencia tipo) {
        return new IncidenciaDTO(null, "paciente-1", null, tipo, "Descripción", null, null);
    }

    private static String jsonEncuesta(int puntuacion) {
        return "{\"pacienteId\":\"paciente-1\",\"citaId\":\"cita-1\",\"puntuacionSatisfaccion\":"
                + puntuacion + "}";
    }

    private static String jsonIncidencia(TipoIncidencia tipo) {
        return "{\"pacienteId\":\"paciente-1\",\"tipo\":\"" + tipo + "\",\"descripcion\":\"Descripción\"}";
    }
}
