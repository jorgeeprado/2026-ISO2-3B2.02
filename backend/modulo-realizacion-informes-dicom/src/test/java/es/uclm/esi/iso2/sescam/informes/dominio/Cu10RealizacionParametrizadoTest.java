package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import es.uclm.esi.iso2.sescam.informes.persistencia.ConsentimientoRepositoryInMemory;
import es.uclm.esi.iso2.sescam.informes.persistencia.RegistroRealizacionRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Pruebas de caja negra de CU-10 (Registrar la realización de una prueba) diseñadas con clases de equivalencia,
 * valores límite y conjetura de errores, y combinadas con pairwise (más un caso por cada clase inválida).
 *
 * <p>Cada fila de {@code cu10-casos.csv} es un caso: se ejecuta
 * {@link RealizacionPruebasServiceImpl#registrarRealizacion(RegistroRealizacionDTO, String, String, boolean)}
 * con el {@link ConsentimientoService} y los repositorios en memoria reales, de modo que las comprobaciones de
 * RN-04 (consentimiento firmado, checklist, alergia al yodo, marcapasos/implante y eGFR) se evalúan de verdad.
 * Solo el PACS es un doble de Mockito: reconoce únicamente el estudio {@value #UID_EN_PACS}.</p>
 *
 * <p>Cuando el caso necesita un consentimiento, lo firma el paciente titular de la cita ({@value #PACIENTE_TITULAR})
 * para el tipo de prueba de la fila, con las respuestas del cuestionario de las columnas alergiaYodo, marcapasos y
 * eGFR.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CU-10 · Registrar la realización de una prueba: casos de caja negra (CSV)")
class Cu10RealizacionParametrizadoTest {

    static final String UID_EN_PACS = "1.2.840.113619.2.55.1";
    static final String PACIENTE_TITULAR = "PAC-1";
    private static final String OTRO_PACIENTE = "PAC-2";
    private static final String OTRA_PRUEBA = "ECO-ABDOMEN";
    private static final double EGFR_FIRMA_PREVIA_APTA = 88.5;

    /** Estado del consentimiento informado de CU-22 en el momento de registrar la realización. */
    enum EstadoConsentimiento {
        /** No hay ningún consentimiento del paciente para esa prueba. */
        AUSENTE,
        /** Firmado por el flujo normal de CU-22 con las respuestas del cuestionario de la fila. */
        FIRMADO,
        /** Una firma previa apta y, después, la firma de la fila, que es la que debe prevalecer (D-059). */
        REFIRMADO,
        /** Registro persistido sin firmar. */
        NO_FIRMADO,
        /** Registro persistido firmado pero con el cuestionario de seguridad sin completar. */
        CHECKLIST_INCOMPLETO,
        /** Registro persistido firmado y con cuestionario, pero sin hash de firma digital. */
        SIN_HASH,
        /** Firmado por el paciente, pero para otro tipo de prueba. */
        OTRA_PRUEBA,
        /** Firmado para el mismo tipo de prueba, pero por otro paciente. */
        OTRO_PACIENTE
    }

    /** Resultado observable de CU-10. */
    enum Resultado {
        /** Se registra sin exigir consentimiento: ni contraste ni RM. */
        REGISTRADA,
        /** Se registra tras validar el consentimiento (APTO según RN-04). */
        REGISTRADA_RN04,
        /** RN-04 bloquea el registro: ConsentimientoRequeridoException. */
        BLOQUEADA_RN04,
        /** El estudio no existe en el PACS: EstudioDicomNoValidoException. */
        ERROR_DICOM,
        /** Datos obligatorios ausentes o dosis negativa: IllegalArgumentException. */
        ERROR_DATOS
    }

    @Mock
    private IPacsClient pacsClient;

    private ConsentimientoRepositoryInMemory consentimientoRepository;
    private ConsentimientoService consentimientoService;
    private RegistroRealizacionRepositoryInMemory registroRepository;
    private RealizacionPruebasServiceImpl service;

    @BeforeEach
    void setUp() {
        consentimientoRepository = new ConsentimientoRepositoryInMemory();
        consentimientoService = new ConsentimientoService(consentimientoRepository);
        registroRepository = new RegistroRealizacionRepositoryInMemory();
        service = new RealizacionPruebasServiceImpl(registroRepository, consentimientoService, pacsClient);
        lenient().when(pacsClient.validarEstudioDicom(any()))
                .thenAnswer(invocacion -> UID_EN_PACS.equals(invocacion.getArgument(0)));
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/cu10-casos.csv", numLinesToSkip = 1, nullValues = "NULL")
    @DisplayName("Caso del diseño de pruebas de CU-10")
    void registrarRealizacion(String id, String citaId, String medicoRadiologoId, String studyInstanceUID,
                              double dosisMgy, String pacienteId, String tipoPruebaId, boolean contraste,
                              boolean esRM, EstadoConsentimiento consentimiento, boolean alergiaYodo,
                              boolean marcapasos, double eGFR, Resultado esperado) {
        prepararConsentimiento(consentimiento, tipoPruebaId, alergiaYodo, marcapasos, eGFR);

        RegistroRealizacionDTO registro = new RegistroRealizacionDTO();
        registro.setCitaId(citaId);
        registro.setMedicoRadiologoId(medicoRadiologoId);
        registro.setStudyInstanceUID(studyInstanceUID);
        registro.setDosisRadiacionMgy(dosisMgy);
        registro.setContrasteAdministrado(contraste);

        switch (esperado) {
            case REGISTRADA, REGISTRADA_RN04 -> {
                RegistroRealizacionDTO resultado = assertDoesNotThrow(
                        () -> service.registrarRealizacion(registro, pacienteId, tipoPruebaId, esRM), id);
                assertTrue(resultado.getId().startsWith("REG-"), id);
                assertEquals(esperado == Resultado.REGISTRADA_RN04, resultado.isConsentimientoPrevioValidado(),
                        id + ": consentimiento previo validado");
                assertEquals(1, registroRepository.listarTodos().size(), id);
                assertTrue(registroRepository.buscarPorCitaId(citaId).isPresent(), id);
            }
            case BLOQUEADA_RN04 -> {
                ConsentimientoRequeridoException error = assertThrows(ConsentimientoRequeridoException.class,
                        () -> service.registrarRealizacion(registro, pacienteId, tipoPruebaId, esRM), id);
                assertTrue(error.getMessage().contains("RN-04"), id);
                assertNadaPersistido(id);
            }
            case ERROR_DICOM -> {
                assertThrows(EstudioDicomNoValidoException.class,
                        () -> service.registrarRealizacion(registro, pacienteId, tipoPruebaId, esRM), id);
                verify(pacsClient).validarEstudioDicom(studyInstanceUID);
                assertNadaPersistido(id);
            }
            case ERROR_DATOS -> {
                assertThrowsExactly(IllegalArgumentException.class,
                        () -> service.registrarRealizacion(registro, pacienteId, tipoPruebaId, esRM), id);
                verifyNoInteractions(pacsClient);
                assertNadaPersistido(id);
            }
        }
    }

    private void prepararConsentimiento(EstadoConsentimiento estado, String tipoPruebaId,
                                        boolean alergiaYodo, boolean marcapasos, double eGFR) {
        if (estado == EstadoConsentimiento.AUSENTE) {
            return;
        }
        assertFalse(tipoPruebaId == null || tipoPruebaId.isBlank(),
                "Caso mal definido: no se puede firmar un consentimiento sin tipo de prueba");
        switch (estado) {
            case FIRMADO -> consentimientoService.firmarConsentimiento(
                    cuestionario(PACIENTE_TITULAR, tipoPruebaId, alergiaYodo, marcapasos, eGFR));
            case REFIRMADO -> {
                // Identificadores en orden alfabético inverso al cronológico, como en D-059.
                ConsentimientoDTO previa = cuestionario(PACIENTE_TITULAR, tipoPruebaId, false, false,
                        EGFR_FIRMA_PREVIA_APTA);
                previa.setId("CONS-ZZ-PREVIA");
                consentimientoService.firmarConsentimiento(previa);
                ConsentimientoDTO ultima = cuestionario(PACIENTE_TITULAR, tipoPruebaId, alergiaYodo, marcapasos, eGFR);
                ultima.setId("CONS-AA-ULTIMA");
                consentimientoService.firmarConsentimiento(ultima);
            }
            // Estados que el flujo de CU-22 no deja crear: se persisten directamente en el repositorio.
            case NO_FIRMADO -> consentimientoRepository.guardar(registroPersistido(
                    tipoPruebaId, false, true, alergiaYodo, marcapasos, eGFR, "HASH-CU10"));
            case CHECKLIST_INCOMPLETO -> consentimientoRepository.guardar(registroPersistido(
                    tipoPruebaId, true, false, alergiaYodo, marcapasos, eGFR, "HASH-CU10"));
            case SIN_HASH -> consentimientoRepository.guardar(registroPersistido(
                    tipoPruebaId, true, true, alergiaYodo, marcapasos, eGFR, null));
            case OTRA_PRUEBA -> consentimientoService.firmarConsentimiento(
                    cuestionario(PACIENTE_TITULAR, OTRA_PRUEBA, alergiaYodo, marcapasos, eGFR));
            case OTRO_PACIENTE -> consentimientoService.firmarConsentimiento(
                    cuestionario(OTRO_PACIENTE, tipoPruebaId, alergiaYodo, marcapasos, eGFR));
            default -> throw new IllegalStateException("Estado de consentimiento sin preparar: " + estado);
        }
    }

    private static ConsentimientoDTO cuestionario(String pacienteId, String tipoPruebaId,
                                                  boolean alergiaYodo, boolean marcapasos, double eGFR) {
        ConsentimientoDTO c = new ConsentimientoDTO();
        c.setPacienteId(pacienteId);
        c.setTipoPruebaId(tipoPruebaId);
        c.setChecklistSeguridadCompletado(true);
        c.setAlergiaContrasteYodado(alergiaYodo);
        c.setPortaMarcapasosOImplanteMetalico(marcapasos);
        c.setValorFiltradoGlomerular(eGFR);
        return c;
    }

    private static ConsentimientoDTO registroPersistido(String tipoPruebaId, boolean firmado, boolean checklist,
                                                        boolean alergiaYodo, boolean marcapasos, double eGFR,
                                                        String hash) {
        return new ConsentimientoDTO("CONS-CU10", PACIENTE_TITULAR, tipoPruebaId, LocalDateTime.now(),
                firmado, checklist, alergiaYodo, marcapasos, eGFR, hash);
    }

    private void assertNadaPersistido(String id) {
        assertTrue(registroRepository.listarTodos().isEmpty(), id + ": no debe persistirse ningún registro");
    }
}
