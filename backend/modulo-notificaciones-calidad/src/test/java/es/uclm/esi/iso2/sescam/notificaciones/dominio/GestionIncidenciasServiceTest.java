package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaCitasService;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IIncidenciaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

@ExtendWith(MockitoExtension.class)
class GestionIncidenciasServiceTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
    private static final String IP = "10.0.0.7";

    @Mock
    private IIncidenciaRepository repository;

    @Mock
    private IUsuariosSeguridadService seguridad;

    @Mock
    private ConsultaCitasService citas;

    @Mock
    private IAuditoriaService auditoria;

    private GestionIncidenciasService service;

    @BeforeEach
    void setUp() {
        lenient().when(repository.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(citas.obtenerCita("cita-1")).thenReturn(cita("cita-1", "paciente-1"));
        service = new GestionIncidenciasService(repository, seguridad, citas, auditoria, RELOJ);
    }

    // --- Registro y normalización ---

    @Test
    void registraEncuestaAsignandoIdYFechaSinModificarLaEntrada() {
        IncidenciaDTO entrada = encuesta(5);
        entrada.setId("id-del-cliente");
        entrada.setPacienteId("  paciente-1 ");
        entrada.setDescripcion("  Muy buena atención ");
        entrada.setFechaRegistro(LocalDateTime.of(2000, 1, 1, 0, 0));

        IncidenciaDTO registrada = service.registrar(entrada);

        assertNotNull(registrada.getId());
        assertNotEquals("id-del-cliente", registrada.getId());
        assertEquals("paciente-1", registrada.getPacienteId());
        assertEquals("Muy buena atención", registrada.getDescripcion());
        assertEquals(LocalDateTime.of(2026, 12, 1, 10, 0), registrada.getFechaRegistro());
        assertEquals(5, registrada.getPuntuacionSatisfaccion());
        assertEquals("id-del-cliente", entrada.getId());
        assertEquals("  paciente-1 ", entrada.getPacienteId());
        verifyNoInteractions(seguridad, auditoria);
    }

    @Test
    void registraIncidenciaNoClinicaSinCitaNiAuditoria() {
        IncidenciaDTO entrada = incidencia(TipoIncidencia.RECLAMACION_PACIENTE, "  ");

        IncidenciaDTO registrada = service.registrar(entrada);

        assertNull(registrada.getCitaId());
        verifyNoInteractions(citas, auditoria);
        ArgumentCaptor<Incidencia> guardada = ArgumentCaptor.forClass(Incidencia.class);
        verify(repository).guardar(guardada.capture());
        assertNull(guardada.getValue().getRegistradaPor());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void aceptaLosLimitesDePuntuacion(int puntuacion) {
        assertEquals(puntuacion, service.registrar(encuesta(puntuacion)).getPuntuacionSatisfaccion());
    }

    @Test
    void aceptaUnaDescripcionDeLongitudMaxima() {
        IncidenciaDTO entrada = incidencia(TipoIncidencia.TECNICA, null);
        entrada.setDescripcion("x".repeat(GestionIncidenciasService.LONGITUD_MAXIMA_DESCRIPCION));

        assertEquals(2000, service.registrar(entrada).getDescripcion().length());
    }

    // --- Validación de puntuaciones y categorías ---

    static Stream<Arguments> entradasInvalidas() {
        IncidenciaDTO sinPaciente = encuesta(3);
        sinPaciente.setPacienteId(" ");
        IncidenciaDTO pacienteLargo = encuesta(3);
        pacienteLargo.setPacienteId("p".repeat(256));
        IncidenciaDTO sinTipoNiPuntuacion = incidencia(null, "cita-1");
        IncidenciaDTO ambos = encuesta(3);
        ambos.setTipo(TipoIncidencia.CLINICA);
        IncidenciaDTO encuestaSinCita = encuesta(3);
        encuestaSinCita.setCitaId(null);
        IncidenciaDTO sinDescripcion = incidencia(TipoIncidencia.TECNICA, null);
        sinDescripcion.setDescripcion(null);
        IncidenciaDTO descripcionLarga = incidencia(TipoIncidencia.TECNICA, null);
        descripcionLarga.setDescripcion("x".repeat(2001));

        return Stream.of(
                Arguments.of(null, "obligatoria"),
                Arguments.of(sinPaciente, "pacienteId es obligatorio"),
                Arguments.of(pacienteLargo, "pacienteId no puede superar"),
                Arguments.of(sinTipoNiPuntuacion, "Indique 'tipo'"),
                Arguments.of(ambos, "no ambos"),
                Arguments.of(encuesta(0), "entre 1 y 5"),
                Arguments.of(encuesta(6), "entre 1 y 5"),
                Arguments.of(encuestaSinCita, "citaId es obligatorio en una encuesta"),
                Arguments.of(sinDescripcion, "descripcion es obligatoria"),
                Arguments.of(descripcionLarga, "descripcion no puede superar"),
                Arguments.of(incidencia(TipoIncidencia.REACCION_ADVERSA_CONTRASTE, null), "citaId es obligatorio"),
                Arguments.of(incidencia(TipoIncidencia.PACIENTE_NO_PRESENTADO, null), "citaId es obligatorio"));
    }

    @ParameterizedTest
    @MethodSource("entradasInvalidas")
    void rechazaEntradasInvalidasSinPersistir(IncidenciaDTO entrada, String mensajeEsperado) {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> service.registrar(entrada));

        assertTrue(error.getMessage().contains(mensajeEsperado), error.getMessage());
        verifyNoInteractions(repository, citas, auditoria);
    }

    // --- Trazabilidad con citas ---

    @Test
    void rechazaUnaSegundaEncuestaDeLaMismaCita() {
        IncidenciaDTO primera = service.registrar(encuesta(5));
        when(repository.buscarPorPaciente(primera.getPacienteId()))
                .thenReturn(List.of(new Incidencia(primera, null)));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.registrar(encuesta(2)));

        assertTrue(error.getMessage().contains("Ya existe una encuesta"));
        verify(repository, times(1)).guardar(any());
    }

    @Test
    void rechazaUnaCitaInexistente() {
        IncidenciaDTO entrada = incidencia(TipoIncidencia.TECNICA, "cita-x");

        assertThrows(IllegalArgumentException.class, () -> service.registrar(entrada));

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaUnaCitaDeOtroPacienteSinAuditarNiPersistir() {
        when(citas.obtenerCita("cita-ajena")).thenReturn(cita("cita-ajena", "paciente-2"));

        assertThrows(IllegalArgumentException.class,
                () -> service.registrar(incidencia(TipoIncidencia.CLINICA, "cita-ajena")));

        verifyNoInteractions(repository, auditoria);
    }

    // --- Auditoría (RN-07 / RNF-06) ---

    @ParameterizedTest
    @EnumSource(value = TipoIncidencia.class, names = {"CLINICA", "REACCION_ADVERSA_CONTRASTE"})
    void auditaLasIncidenciasClinicasAntesDePersistir(TipoIncidencia tipo) {
        when(seguridad.verificarPermiso("paciente-1", "COMUNICAR_INCIDENCIA")).thenReturn(true);

        IncidenciaDTO registrada = service.registrar(incidencia(tipo, "cita-1"), "paciente-1", IP);

        InOrder orden = inOrder(auditoria, repository);
        orden.verify(auditoria).registrarAccesoClinico(
                "paciente-1", "paciente-1", "CREACION", "INCIDENCIA_CLINICA:" + registrada.getId(), IP);
        orden.verify(repository).guardar(any());
    }

    @Test
    void porElContratoComunAuditaSinAtribuirElAccesoAlPaciente() {
        service.registrar(incidencia(TipoIncidencia.CLINICA, null));

        verify(auditoria).registrarAccesoClinico(
                eq("NO_IDENTIFICADO"), eq("paciente-1"), eq("CREACION"), any(),
                eq("modulo-notificaciones-calidad"));
    }

    // --- RBAC (RNF-05 / RN-05) ---

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void exigeIdentificarAlSolicitante(String solicitante) {
        assertThrows(UsuarioNoIdentificadoException.class,
                () -> service.registrar(encuesta(4), solicitante, IP));
        assertThrows(UsuarioNoIdentificadoException.class,
                () -> service.consultarPorPaciente("paciente-1", solicitante, IP));
        verifyNoInteractions(repository, seguridad);
    }

    @Test
    void elPacienteCumplimentaSuPropiaEncuesta() {
        when(seguridad.verificarPermiso("paciente-1", "REALIZAR_ENCUESTA")).thenReturn(true);

        service.registrar(encuesta(4), " paciente-1 ", IP);

        ArgumentCaptor<Incidencia> guardada = ArgumentCaptor.forClass(Incidencia.class);
        verify(repository).guardar(guardada.capture());
        assertEquals("paciente-1", guardada.getValue().getRegistradaPor());
    }

    @Test
    void nadiePuedeCumplimentarLaEncuestaDeOtroPaciente() {
        assertThrows(AccesoDenegadoException.class,
                () -> service.registrar(encuesta(4), "admin-1", IP));

        verifyNoInteractions(repository, seguridad);
    }

    @Test
    void rechazaAlUsuarioSinPermiso() {
        when(seguridad.verificarPermiso("paciente-1", "REALIZAR_ENCUESTA")).thenReturn(false);

        assertThrows(AccesoDenegadoException.class,
                () -> service.registrar(encuesta(4), "paciente-1", IP));

        verifyNoInteractions(repository);
    }

    @Test
    void registrarSobreOtroPacienteExigePermisoDeRegistro() {
        when(seguridad.verificarPermiso("medico-1", "REGISTRAR_INCIDENCIA")).thenReturn(true);

        service.registrar(incidencia(TipoIncidencia.TECNICA, null), "medico-1", IP);

        verify(seguridad).verificarPermiso("medico-1", "REGISTRAR_INCIDENCIA");
        verify(repository).guardar(any());
    }

    @Test
    void elPacienteNoPuedeDeclararseNoPresentado() {
        when(seguridad.verificarPermiso("paciente-1", "REGISTRAR_INCIDENCIA")).thenReturn(false);

        assertThrows(AccesoDenegadoException.class, () -> service.registrar(
                incidencia(TipoIncidencia.PACIENTE_NO_PRESENTADO, "cita-1"), "paciente-1", IP));

        verifyNoInteractions(repository);
    }

    // --- Consulta ---

    @Test
    void consultaPropiaSinDatosClinicosNoGeneraAuditoria() {
        when(seguridad.verificarPermiso("paciente-1", "COMUNICAR_INCIDENCIA")).thenReturn(true);
        when(repository.buscarPorPaciente("paciente-1"))
                .thenReturn(List.of(almacenada("i-1", TipoIncidencia.TECNICA)));

        List<IncidenciaDTO> resultado = service.consultarPorPaciente(" paciente-1 ", "paciente-1", IP);

        assertEquals("i-1", resultado.get(0).getId());
        verifyNoInteractions(auditoria);
    }

    @Test
    void consultaAjenaConDatosClinicosExigePermisoYAudita() {
        when(seguridad.verificarPermiso("medico-1", "REGISTRAR_INCIDENCIA")).thenReturn(true);
        when(repository.buscarPorPaciente("paciente-1"))
                .thenReturn(List.of(almacenada("i-1", TipoIncidencia.CLINICA)));

        service.consultarPorPaciente("paciente-1", "medico-1", IP);

        verify(auditoria).registrarAccesoClinico(
                "medico-1", "paciente-1", "LECTURA", "INCIDENCIA_CLINICA:PACIENTE:paciente-1", IP);
    }

    @Test
    void consultaSinPermisoNoLeeElRepositorio() {
        assertThrows(AccesoDenegadoException.class,
                () -> service.consultarPorPaciente("paciente-1", "paciente-2", IP));

        verifyNoInteractions(repository, auditoria);
    }

    @Test
    void consultaSinPacienteEsInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> service.consultarPorPaciente(null, "medico-1", IP));
        verifyNoInteractions(repository, seguridad);
    }

    // --- Puertos no desplegados (fallo cerrado) ---

    @Test
    void sinPuertoDeSeguridadNoAutorizaNada() {
        GestionIncidenciasService sinPuertos = sinPuertos();

        assertThrows(ServicioNoDisponibleException.class,
                () -> sinPuertos.registrar(encuesta(4), "paciente-1", IP));

        verifyNoInteractions(repository);
    }

    @Test
    void sinPuertosDeCitasOAuditoriaNoPersisteLoQueLosNecesita() {
        GestionIncidenciasService sinPuertos = sinPuertos();

        assertThrows(ServicioNoDisponibleException.class, () -> sinPuertos.registrar(encuesta(4)));
        assertThrows(ServicioNoDisponibleException.class,
                () -> sinPuertos.registrar(incidencia(TipoIncidencia.CLINICA, null)));

        verifyNoInteractions(repository);
    }

    @Test
    void sinPuertosAdmiteLoQueNoLosNecesita() {
        sinPuertos().registrar(incidencia(TipoIncidencia.TECNICA, null));

        verify(repository).guardar(any());
    }

    @Test
    void elConstructorDeSpringTomaLosPuertosDisponibles() {
        StaticListableBeanFactory contexto = new StaticListableBeanFactory();
        contexto.addBean("seguridad", seguridad);
        contexto.addBean("citas", citas);
        contexto.addBean("auditoria", auditoria);
        when(seguridad.verificarPermiso("paciente-1", "REALIZAR_ENCUESTA")).thenReturn(true);

        new GestionIncidenciasService(
                repository,
                contexto.getBeanProvider(IUsuariosSeguridadService.class),
                contexto.getBeanProvider(ConsultaCitasService.class),
                contexto.getBeanProvider(IAuditoriaService.class),
                RELOJ)
                .registrar(encuesta(4), "paciente-1", IP);

        verify(citas).obtenerCita("cita-1");
        verify(repository).guardar(any());
    }

    private GestionIncidenciasService sinPuertos() {
        return new GestionIncidenciasService(
                repository,
                (IUsuariosSeguridadService) null,
                (ConsultaCitasService) null,
                (IAuditoriaService) null,
                RELOJ);
    }

    private static IncidenciaDTO encuesta(int puntuacion) {
        return new IncidenciaDTO(null, "paciente-1", "cita-1", null, null, puntuacion, null);
    }

    private static IncidenciaDTO incidencia(TipoIncidencia tipo, String citaId) {
        return new IncidenciaDTO(null, "paciente-1", citaId, tipo, "Descripción", null, null);
    }

    private static Incidencia almacenada(String id, TipoIncidencia tipo) {
        IncidenciaDTO dto = incidencia(tipo, null);
        dto.setId(id);
        return new Incidencia(dto, "paciente-1");
    }

    private static CitaDTO cita(String id, String pacienteId) {
        CitaDTO cita = new CitaDTO();
        cita.setId(id);
        cita.setPacienteId(pacienteId);
        return cita;
    }
}
