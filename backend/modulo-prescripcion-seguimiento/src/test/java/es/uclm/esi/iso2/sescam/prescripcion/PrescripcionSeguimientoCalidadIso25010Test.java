package es.uclm.esi.iso2.sescam.prescripcion;

import es.uclm.esi.iso2.sescam.common.dto.AuditoriaAccesoDTO;
import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.Prescripcion;
import es.uclm.esi.iso2.sescam.prescripcion.dominio.PrescripcionService;
import es.uclm.esi.iso2.sescam.prescripcion.persistencia.PrescripcionRepositoryInMemory;
import es.uclm.esi.iso2.sescam.prescripcion.presentacion.PrescripcionController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Suite explícita de verificación de Requisitos No Funcionales ISO/IEC 25010 para el Módulo 2
 * (CU-05, CU-06 y CU-07):
 * <ul>
 *   <li>Eficiencia de desempeño (RNF-01): operaciones críticas muy por debajo de 1,5 s y P95 &lt;= 1,5 s
 *       con 200 usuarios concurrentes. RNF-02 (visor DICOM) no aplica a este módulo.</li>
 *   <li>Seguridad (RNF-05 / RNF-06 / RN-05 / RN-07): matriz RBAC por rol y auditoría síncrona obligatoria.</li>
 *   <li>Fiabilidad (RNF-07): caídas simuladas de los puertos de usuarios y auditoría sin estados a medias.</li>
 *   <li>Mantenibilidad (RNF-09): solo se depende de {@code modulo-common-interfaces} y del JDK.</li>
 * </ul>
 * Fase PUD: Transición · Iteraciones 5, 6 y 19 · Versión v0.5.0 · Autora: Inés Ballesteros (@Neesii).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Calidad ISO/IEC 25010 :: Módulo 2 Prescripción y Seguimiento (RNF-01, RNF-05, RNF-06, RNF-07, RNF-09)")
class PrescripcionSeguimientoCalidadIso25010Test {

    private static final Duration UMBRAL_RNF01 = Duration.ofMillis(1500);
    private static final Duration OBJETIVO_OPERACION = Duration.ofMillis(300);

    /** Matriz RBAC de referencia del Módulo 5 (CU-18) para los permisos de este módulo, con herencia RN-05. */
    private static final Map<RolUsuario, Set<String>> MATRIZ_RBAC = Map.of(
            RolUsuario.PACIENTE, Set.of("CONSULTAR_HISTORIAL"),
            RolUsuario.MEDICO, Set.of("PRESCRIBIR_PRUEBA", "PRESCRIBIR_SEGUIMIENTO",
                    "CONSULTAR_HISTORIAL_CLINICO", "CONSULTAR_HISTORIAL"),
            RolUsuario.ADMINISTRATIVO_ADMISION, Set.of(),
            RolUsuario.ADMIN_SISTEMA, Set.of());

    @Mock
    private IUsuariosSeguridadService usuariosMock;

    @Mock
    private IAuditoriaService auditoriaMock;

    private List<String> trazasInmutables;
    private IAuditoriaService auditoriaGrabadora;
    private PrescripcionRepositoryInMemory repositorio;
    private PrescripcionService service;
    private PrescripcionController controller;

    @BeforeEach
    void setUp() {
        trazasInmutables = new CopyOnWriteArrayList<>();
        auditoriaGrabadora = new IAuditoriaService() {
            @Override
            public void registrarAccesoClinico(String usuarioId, String pacienteIdAfectado, String accion,
                                               String recursoAccedido, String ipOrigen) {
                trazasInmutables.add(usuarioId + "|" + pacienteIdAfectado + "|" + accion + "|" + recursoAccedido);
            }

            @Override
            public List<AuditoriaAccesoDTO> consultarAuditorias(LocalDateTime desde, LocalDateTime hasta,
                                                               String pacienteId) {
                return List.of();
            }
        };
        repositorio = new PrescripcionRepositoryInMemory();
        service = new PrescripcionService(repositorio, usuariosMock, auditoriaGrabadora);
        controller = new PrescripcionController(service);

        when(usuariosMock.obtenerPaciente(anyString())).thenAnswer(inv -> pacienteActivo(inv.getArgument(0)));
        // Los usuarios "MED-*" son médicos, "PAC-*" pacientes, "ADM-*" administrativos y "SYS-*" administradores.
        when(usuariosMock.verificarPermiso(anyString(), anyString())).thenAnswer(inv ->
                MATRIZ_RBAC.get(rolDe(inv.getArgument(0))).contains((String) inv.getArgument(1)));
    }

    // =========================================================================
    // EFICIENCIA DE DESEMPEÑO (RNF-01)
    // =========================================================================

    @Nested
    @DisplayName("Eficiencia de desempeño (RNF-01)")
    class Eficiencia {

        @Test
        @DisplayName("CU-06, CU-07 y CU-05 responden muy por debajo de 1,5 s")
        void operacionesCriticasDentroDelUmbral() {
            SolicitudPruebaDTO puntual = assertTimeout(OBJETIVO_OPERACION,
                    () -> controller.prescribirPrueba("MED-1", solicitud("PAC-1", "MED-1")));
            SolicitudPruebaDTO seguimiento = assertTimeout(OBJETIVO_OPERACION,
                    () -> controller.prescribirSeguimientoPeriodico("MED-1", solicitud("PAC-1", "MED-1"), 6));
            List<SolicitudPruebaDTO> consulta = assertTimeout(OBJETIVO_OPERACION,
                    () -> controller.consultarSeguimientoPaciente("MED-1", "PAC-1"));

            assertNotNull(puntual.getId());
            assertTrue(seguimiento.isEsSeguimientoPeriodico());
            assertEquals(2, consulta.size());
        }

        @Test
        @DisplayName("La consulta de CU-05 sobre 5.000 prescripciones se mantiene por debajo de 1,5 s")
        void consultaConVolumenDentroDelUmbral() {
            for (int i = 0; i < 5_000; i++) {
                EstadoSolicitud estado = i % 2 == 0 ? EstadoSolicitud.PENDIENTE_CITACION : EstadoSolicitud.COMPLETADA;
                repositorio.guardar(Prescripcion.desdeDTO(new SolicitudPruebaDTO("PRES-" + i, "PAC-VOL", "MED-1",
                        "TAC", Prioridad.values()[i % 3], "Control", "Seguimiento",
                        LocalDateTime.of(2026, 1, 1, 0, 0).plusMinutes(i), estado, true, 6)));
            }

            List<SolicitudPruebaDTO> resultado = assertTimeout(UMBRAL_RNF01,
                    () -> service.consultarSeguimientoPaciente("MED-1", "PAC-VOL"));

            assertEquals(2_500, resultado.size());
        }

        @Test
        @DisplayName("200 prescripciones concurrentes: P95 <= 1,5 s, sin pérdidas ni carreras")
        void concurrencia200Usuarios() throws Exception {
            final int usuarios = 200;
            ExecutorService pool = Executors.newFixedThreadPool(32);
            CountDownLatch salida = new CountDownLatch(1);
            List<Future<Long>> futuros = new ArrayList<>(usuarios);
            try {
                for (int i = 0; i < usuarios; i++) {
                    final int idx = i;
                    futuros.add(pool.submit(() -> {
                        salida.await(5, TimeUnit.SECONDS);
                        long t0 = System.nanoTime();
                        String medico = "MED-" + idx;
                        if (idx % 2 == 0) {
                            service.prescribirPrueba(medico, solicitud("PAC-" + idx, medico));
                        } else {
                            service.prescribirSeguimientoPeriodico(medico, solicitud("PAC-" + idx, medico), 3);
                        }
                        service.consultarSeguimientoPaciente(medico, "PAC-" + idx);
                        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
                    }));
                }
                salida.countDown();
                List<Long> latencias = new ArrayList<>();
                for (Future<Long> futuro : futuros) {
                    latencias.add(futuro.get(10, TimeUnit.SECONDS));
                }
                Collections.sort(latencias);
                long p95 = latencias.get((int) Math.ceil(usuarios * 0.95) - 1);

                assertTrue(p95 <= UMBRAL_RNF01.toMillis(), "P95 = " + p95 + " ms supera 1500 ms");
                assertEquals(usuarios, repositorio.listarTodos().size());
                assertEquals(usuarios * 2, trazasInmutables.size(), "Cada prescripción y cada consulta se audita");
            } finally {
                pool.shutdownNow();
            }
        }
    }

    // =========================================================================
    // SEGURIDAD (RNF-05 / RNF-06 / RN-07)
    // =========================================================================

    @Nested
    @DisplayName("Seguridad: RBAC y no repudio (RNF-05 / RNF-06 / RN-07)")
    class Seguridad {

        @ParameterizedTest(name = "El rol {0} no puede prescribir (CU-06 / CU-07)")
        @EnumSource(value = RolUsuario.class, names = {"PACIENTE", "ADMINISTRATIVO_ADMISION", "ADMIN_SISTEMA"})
        void rolesNoClinicosNoPuedenPrescribir(RolUsuario rol) {
            String usuario = prefijo(rol) + "-1";

            assertThrows(SecurityException.class,
                    () -> controller.prescribirPrueba(usuario, solicitud("PAC-9", usuario)));
            assertThrows(SecurityException.class,
                    () -> controller.prescribirSeguimientoPeriodico(usuario, solicitud("PAC-9", usuario), 12));

            assertTrue(repositorio.listarTodos().isEmpty(), "0 accesos indebidos: nada se persiste");
            assertEquals(2, trazasInmutables.size());
            assertTrue(trazasInmutables.stream().allMatch(t -> t.contains("|ACCESO_DENEGADO_")),
                    "Los intentos denegados también quedan trazados");
        }

        @ParameterizedTest(name = "El rol {0} no puede consultar el seguimiento de un paciente ajeno (CU-05)")
        @EnumSource(value = RolUsuario.class, names = {"PACIENTE", "ADMINISTRATIVO_ADMISION", "ADMIN_SISTEMA"})
        void rolesNoClinicosNoConsultanSeguimientoAjeno(RolUsuario rol) {
            String usuario = prefijo(rol) + "-1";

            assertThrows(SecurityException.class, () -> controller.consultarSeguimientoPaciente(usuario, "PAC-9"));
            assertEquals(List.of(usuario + "|PAC-9|ACCESO_DENEGADO_CONSULTAR_SEGUIMIENTO|PACIENTE:PAC-9"),
                    trazasInmutables);
        }

        @Test
        @DisplayName("RN-05: el paciente consulta su propio seguimiento y la lectura se audita")
        void pacienteConsultaSuPropioSeguimiento() {
            assertTrue(controller.consultarSeguimientoPaciente("PAC-9", "PAC-9").isEmpty());
            assertEquals(List.of("PAC-9|PAC-9|CONSULTAR_SEGUIMIENTO|PACIENTE:PAC-9"), trazasInmutables);
        }

        @Test
        @DisplayName("RNF-06: un médico no puede firmar una prescripción en nombre de otro")
        void noRepudioDelPrescriptor() {
            assertThrows(SecurityException.class,
                    () -> controller.prescribirPrueba("MED-2", solicitud("PAC-1", "MED-1")));
            assertTrue(repositorio.listarTodos().isEmpty());
        }

        @Test
        @DisplayName("RN-07: toda prescripción y consulta autorizada invoca IAuditoriaService")
        void auditoriaObligatoriaEnCadaOperacion() {
            PrescripcionService conMock = new PrescripcionService(repositorio, usuariosMock, auditoriaMock);

            SolicitudPruebaDTO puntual = conMock.prescribirPrueba("MED-1", solicitud("PAC-1", "MED-1"));
            SolicitudPruebaDTO periodica = conMock.prescribirSeguimientoPeriodico("MED-1",
                    solicitud("PAC-1", "MED-1"), 6);
            conMock.consultarSeguimientoPaciente("MED-1", "PAC-1");

            verify(auditoriaMock).registrarAccesoClinico("MED-1", "PAC-1", "PRESCRIBIR_PRUEBA",
                    "SOLICITUD_PRUEBA:" + puntual.getId(), "modulo-prescripcion-seguimiento");
            verify(auditoriaMock).registrarAccesoClinico("MED-1", "PAC-1", "PRESCRIBIR_SEGUIMIENTO",
                    "SOLICITUD_PRUEBA:" + periodica.getId(), "modulo-prescripcion-seguimiento");
            verify(auditoriaMock).registrarAccesoClinico("MED-1", "PAC-1", "CONSULTAR_SEGUIMIENTO",
                    "PACIENTE:PAC-1", "modulo-prescripcion-seguimiento");
            verifyNoMoreInteractions(auditoriaMock);
        }
    }

    // =========================================================================
    // FIABILIDAD (RNF-07)
    // =========================================================================

    @Nested
    @DisplayName("Fiabilidad y tolerancia a fallos (RNF-07)")
    class Fiabilidad {

        @Test
        @DisplayName("Caída del servicio de auditoría: la prescripción no se persiste sin traza (fallo cerrado)")
        void caidaAuditoriaNoDejaPrescripcionSinTraza() {
            doThrow(new IllegalStateException("Auditoría no disponible"))
                    .when(auditoriaMock).registrarAccesoClinico(anyString(), anyString(), anyString(), anyString(),
                            anyString());
            PrescripcionService conAuditoriaCaida = new PrescripcionService(repositorio, usuariosMock, auditoriaMock);

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> conAuditoriaCaida.prescribirPrueba("MED-1", solicitud("PAC-1", "MED-1")));
            assertThrows(IllegalStateException.class,
                    () -> conAuditoriaCaida.prescribirSeguimientoPeriodico("MED-1", solicitud("PAC-1", "MED-1"), 6));
            assertThrows(IllegalStateException.class,
                    () -> conAuditoriaCaida.consultarSeguimientoPaciente("MED-1", "PAC-1"));

            assertEquals("Auditoría no disponible", error.getMessage(), "El fallo no se silencia (D-033)");
            assertTrue(repositorio.listarTodos().isEmpty());
        }

        @Test
        @DisplayName("Caída del Módulo 5 (RBAC/pacientes): error controlado, sin datos a medias y el servicio se recupera")
        void caidaServicioUsuariosEsControladaYRecuperable() {
            when(usuariosMock.verificarPermiso(anyString(), anyString()))
                    .thenThrow(new IllegalStateException("Módulo 5 no disponible"));

            assertThrows(IllegalStateException.class,
                    () -> service.prescribirPrueba("MED-1", solicitud("PAC-1", "MED-1")));
            assertTrue(repositorio.listarTodos().isEmpty());
            assertTrue(trazasInmutables.isEmpty());

            reset(usuariosMock);
            when(usuariosMock.verificarPermiso(anyString(), anyString())).thenReturn(true);
            when(usuariosMock.obtenerPaciente("PAC-1")).thenThrow(new IllegalStateException("Censo no disponible"));
            assertThrows(IllegalStateException.class,
                    () -> service.prescribirSeguimientoPeriodico("MED-1", solicitud("PAC-1", "MED-1"), 6));
            assertTrue(repositorio.listarTodos().isEmpty());

            reset(usuariosMock);
            when(usuariosMock.verificarPermiso(anyString(), anyString())).thenReturn(true);
            when(usuariosMock.obtenerPaciente("PAC-1")).thenReturn(pacienteActivo("PAC-1"));
            assertNotNull(service.prescribirPrueba("MED-1", solicitud("PAC-1", "MED-1")).getId(),
                    "Tras la recuperación del puerto el servicio vuelve a operar");
            assertEquals(1, repositorio.listarTodos().size());
        }

        @Test
        @DisplayName("Entradas inválidas y ciclos duplicados se rechazan con excepciones de dominio, sin efectos")
        void entradasInvalidasSeRechazanSinEfectos() {
            assertThrows(IllegalArgumentException.class, () -> service.prescribirPrueba("MED-1", null));
            assertThrows(IllegalArgumentException.class,
                    () -> service.prescribirSeguimientoPeriodico("MED-1", solicitud("PAC-1", "MED-1"), 0));
            assertThrows(IllegalArgumentException.class, () -> service.consultarSolicitud(null));
            assertTrue(repositorio.listarTodos().isEmpty());

            repositorio.guardar(Prescripcion.desdeDTO(new SolicitudPruebaDTO("SEG-1", "PAC-1", "MED-1", "TAC",
                    Prioridad.PREFERENTE, "Control", "Seguimiento", LocalDateTime.of(2026, 1, 1, 0, 0),
                    EstadoSolicitud.COMPLETADA, true, 6)));
            service.autogenerarSiguienteCicloSeguimiento("SEG-1");
            assertThrows(IllegalStateException.class, () -> service.autogenerarSiguienteCicloSeguimiento("SEG-1"));
            assertEquals(2, repositorio.listarTodos().size(), "RN-03 no genera ciclos duplicados");
        }
    }

    // =========================================================================
    // MANTENIBILIDAD (RNF-09)
    // =========================================================================

    @Nested
    @DisplayName("Mantenibilidad y modularidad (RNF-09)")
    class Mantenibilidad {

        private final Pattern importSescam = Pattern.compile("^import\\s+(?:static\\s+)?(es\\.uclm\\.esi\\.iso2\\.sescam\\.[\\w.]+);",
                Pattern.MULTILINE);

        @Test
        @DisplayName("El código de producción solo importa el módulo común y el propio módulo")
        void sinImportsDeOtrosModulosDeNegocio() throws IOException {
            Path fuentes = Paths.get("src", "main", "java");
            assertTrue(Files.isDirectory(fuentes), "Ejecutar desde la raíz del módulo (surefire lo garantiza)");

            List<String> ilegales;
            try (Stream<Path> ficheros = Files.walk(fuentes)) {
                ilegales = ficheros.filter(p -> p.toString().endsWith(".java"))
                        .flatMap(this::importsSescam)
                        .filter(imp -> !imp.startsWith("es.uclm.esi.iso2.sescam.common.")
                                && !imp.startsWith("es.uclm.esi.iso2.sescam.prescripcion."))
                        .collect(Collectors.toList());
            }
            assertEquals(List.of(), ilegales, "Dependencias prohibidas entre módulos de negocio (RNF-09)");
        }

        @Test
        @DisplayName("El pom.xml solo declara modulo-common-interfaces como dependencia de compilación")
        void pomSinDependenciasDeOtrosModulos() throws IOException {
            String pom = Files.readString(Paths.get("pom.xml"));
            String dependencias = pom.substring(pom.indexOf("<dependencies>"), pom.indexOf("</dependencies>"));
            Matcher artefactos = Pattern.compile("<artifactId>([^<]+)</artifactId>").matcher(dependencias);
            List<String> encontrados = new ArrayList<>();
            while (artefactos.find()) {
                encontrados.add(artefactos.group(1));
            }

            assertEquals(List.of("modulo-common-interfaces", "junit-jupiter", "mockito-junit-jupiter"), encontrados);
        }

        @Test
        @DisplayName("Servicio y controlador dependen de abstracciones (DIP), en campos privados e inmutables")
        void colaboradoresSonInterfaces() {
            for (Class<?> clase : List.of(PrescripcionService.class, PrescripcionController.class)) {
                for (Field campo : clase.getDeclaredFields()) {
                    if (Modifier.isStatic(campo.getModifiers())) {
                        continue;
                    }
                    assertTrue(campo.getType().isInterface(),
                            clase.getSimpleName() + "." + campo.getName() + " debe tiparse con una interfaz");
                    assertTrue(Modifier.isPrivate(campo.getModifiers()) && Modifier.isFinal(campo.getModifiers()),
                            clase.getSimpleName() + "." + campo.getName() + " debe ser private final");
                }
            }
        }

        private Stream<String> importsSescam(Path fichero) {
            try {
                Matcher matcher = importSescam.matcher(Files.readString(fichero));
                List<String> imports = new ArrayList<>();
                while (matcher.find()) {
                    imports.add(matcher.group(1));
                }
                return imports.stream();
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer " + fichero, e);
            }
        }
    }

    // =========================================================================
    // Utilidades
    // =========================================================================

    private static RolUsuario rolDe(String usuarioId) {
        if (usuarioId.startsWith("MED-")) {
            return RolUsuario.MEDICO;
        }
        if (usuarioId.startsWith("PAC-")) {
            return RolUsuario.PACIENTE;
        }
        if (usuarioId.startsWith("ADM-")) {
            return RolUsuario.ADMINISTRATIVO_ADMISION;
        }
        return RolUsuario.ADMIN_SISTEMA;
    }

    private static String prefijo(RolUsuario rol) {
        switch (rol) {
            case MEDICO:
                return "MED";
            case PACIENTE:
                return "PAC";
            case ADMINISTRATIVO_ADMISION:
                return "ADM";
            default:
                return "SYS";
        }
    }

    private static SolicitudPruebaDTO solicitud(String pacienteId, String medicoId) {
        return new SolicitudPruebaDTO(null, pacienteId, medicoId, "TAC", Prioridad.PREFERENTE,
                "Control evolutivo", "Indicación clínica", null, null, false, null);
    }

    private static PacienteDTO pacienteActivo(String pacienteId) {
        PacienteDTO paciente = new PacienteDTO();
        paciente.setActivo(true);
        return paciente;
    }
}
