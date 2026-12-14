package es.uclm.esi.iso2.sescam.citas.dominio;

import es.uclm.esi.iso2.sescam.citas.persistencia.CitaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.citas.persistencia.ListaEsperaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.common.dto.AgendaMedicaDTO;
import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.dto.TurnoAgendaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoCita;
import es.uclm.esi.iso2.sescam.common.enums.EstadoEntradaEspera;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.EstadoTurno;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.enums.TipoRecurso;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Pruebas de caja negra del CU-23 (D-031): {@code ReasignacionHuecosServiceImpl.reasignarHuecoLiberado}.
 *
 * <p>Cada fila de {@code cu23-casos.csv} es un caso diseñado por clases de equivalencia, valores límite
 * y conjetura de errores, y combinado con pairwise (los valores no válidos van en casos propios).
 * Se usan los servicios reales del Módulo 1 (agendas CU-14, lista de espera CU-15 y citación CU-13)
 * sobre los repositorios en memoria, como en {@code CitacionFlujoTest}, y un reloj fijo.</p>
 *
 * <p>El turno empieza siempre el 01/01/2027 a las 10:00 (la ventana de 48 h cruza el cambio de año)
 * y el reloj se fija en {@code inicio del turno - antelacion}.</p>
 */
class Cu23ReasignacionParametrizadoTest {

    private static final LocalDateTime INICIO_TURNO = LocalDateTime.of(2027, 1, 1, 10, 0);
    private static final String ID_FRANJA = "F1";
    private static final String ID_TURNO = "F1#10:00";
    private static final String ID_CANCELADA = "SC";
    private static final String PREFIJO_CITA = "CITA:";

    /** Posición de la solicitud cancelada en la lista de espera ordenada por RN-01. */
    enum PosicionCancelada { PRIMERA, ULTIMA, AUSENTE }

    /** Entrada URGENTE prescrita el 02/12, que solo adelanta a la cancelada cuando esta es PRIMERA. */
    enum EntradaUrgenteAdicional { NINGUNA, OTRA_PRUEBA, RETIRADA }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/cu23-casos.csv", numLinesToSkip = 1, nullValues = "NULO")
    void reasignarHuecoLiberado(String caso, String idTurno, String idSolicitudCancelada,
                                PosicionCancelada posicionCancelada, EstadoTurno estadoTurno, String antelacion,
                                String pruebaFranja, int otrosCandidatos, EntradaUrgenteAdicional entradaAdicional,
                                String resultadoEsperado) {
        Clock reloj = Clock.fixed(INICIO_TURNO.minus(Duration.parse(antelacion)).toInstant(ZoneOffset.UTC),
                ZoneOffset.UTC);
        AgendaServiceImpl agendas = new AgendaServiceImpl();
        ListaEsperaServiceImpl listaEspera =
                new ListaEsperaServiceImpl(new ListaEsperaRepositoryInMemory(), agendas, agendas, reloj);
        CitaRepositoryInMemory citas = new CitaRepositoryInMemory();
        CitacionServiceImpl citacion = new CitacionServiceImpl(citas, agendas, agendas, listaEspera, reloj,
                CitacionServiceImpl.generadorSecuencial());
        ReasignacionHuecosServiceImpl servicio =
                new ReasignacionHuecosServiceImpl(agendas, listaEspera, citacion, reloj);

        prepararTurno(agendas, pruebaFranja, estadoTurno);
        prepararListaEspera(listaEspera, posicionCancelada, otrosCandidatos, entradaAdicional);
        Map<String, EstadoEntradaEspera> estadosAntes = estados(listaEspera);

        if (resultadoEsperado.startsWith(PREFIJO_CITA)) {
            String solicitudEsperada = resultadoEsperado.substring(PREFIJO_CITA.length());
            Optional<CitaDTO> resultado = servicio.reasignarHuecoLiberado(idTurno, idSolicitudCancelada);

            assertTrue(resultado.isPresent(), caso + ": se esperaba una cita para " + solicitudEsperada);
            CitaDTO cita = resultado.get();
            assertEquals(solicitudEsperada, cita.getSolicitudId(), caso + ": solicitud de la cita");
            assertEquals(INICIO_TURNO, cita.getFechaHora(), caso + ": fecha y hora de la cita");
            assertEquals(EstadoCita.PROGRAMADA, cita.getEstado(), caso + ": estado de la cita");
            TurnoAgendaDTO turno = agendas.obtenerTurno(ID_TURNO);
            assertEquals(EstadoTurno.OCUPADO, turno.estado(), caso + ": el turno queda ocupado");
            assertEquals(cita.getId(), turno.idCita(), caso + ": el turno referencia la cita");
            Map<String, EstadoEntradaEspera> esperados = new LinkedHashMap<>(estadosAntes);
            esperados.put(solicitudEsperada, EstadoEntradaEspera.CITADA);
            assertEquals(esperados, estados(listaEspera),
                    caso + ": solo pasa a CITADA la solicitud elegida (la cancelada sigue en espera)");
        } else if ("VACIO".equals(resultadoEsperado)) {
            assertEquals(Optional.empty(), servicio.reasignarHuecoLiberado(idTurno, idSolicitudCancelada),
                    caso + ": no debe reasignarse el hueco");
            comprobarSinCambios(caso, agendas, listaEspera, citas, estadoTurno, estadosAntes);
        } else {
            assertThrows(excepcion(resultadoEsperado),
                    () -> servicio.reasignarHuecoLiberado(idTurno, idSolicitudCancelada), caso);
            comprobarSinCambios(caso, agendas, listaEspera, citas, estadoTurno, estadosAntes);
        }
    }

    // ------------------------------------------------------------------ Precondiciones

    /** Franja de 30 minutos con un único turno, F1#10:00, en el estado pedido. */
    private static void prepararTurno(AgendaServiceImpl agendas, String pruebaFranja, EstadoTurno estado) {
        String prueba = "SIN_PRUEBA".equals(pruebaFranja) ? null : pruebaFranja;
        agendas.crearFranja(new AgendaMedicaDTO(ID_FRANJA, "sala-1", prueba, INICIO_TURNO.toLocalDate(),
                INICIO_TURNO.toLocalTime(), INICIO_TURNO.toLocalTime().plusMinutes(30), 30), TipoRecurso.SALA);
        if (estado == EstadoTurno.OCUPADO) {
            agendas.ocuparTurno(ID_TURNO, "CITA-PREVIA");
        } else if (estado == EstadoTurno.BLOQUEADO) {
            agendas.bloquearTurno(ID_TURNO, "Mantenimiento del equipo");
        }
    }

    /**
     * La solicitud cancelada queda EN_ESPERA, como la deja CU-13 al cancelar su cita.
     * Las demás solicitudes son de TAC; con 3, la elegida debe ser PREF-08 (la prioridad va antes que
     * la antigüedad y, a igual prioridad, gana la prescripción más antigua).
     */
    private static void prepararListaEspera(ListaEsperaServiceImpl listaEspera, PosicionCancelada posicion,
                                            int otrosCandidatos, EntradaUrgenteAdicional adicional) {
        switch (posicion) {
            case PRIMERA -> inscribir(listaEspera, ID_CANCELADA, "TAC", Prioridad.URGENTE, 1);
            case ULTIMA -> inscribir(listaEspera, ID_CANCELADA, "TAC", Prioridad.ORDINARIO, 28);
            case AUSENTE -> { }
        }
        switch (otrosCandidatos) {
            case 0 -> { }
            case 1 -> inscribir(listaEspera, "PREF-12", "TAC", Prioridad.PREFERENTE, 12);
            case 3 -> {
                inscribir(listaEspera, "ORD-03", "TAC", Prioridad.ORDINARIO, 3);
                inscribir(listaEspera, "PREF-12", "TAC", Prioridad.PREFERENTE, 12);
                inscribir(listaEspera, "PREF-08", "TAC", Prioridad.PREFERENTE, 8);
            }
            default -> fail("Número de otros candidatos no previsto en el diseño: " + otrosCandidatos);
        }
        switch (adicional) {
            case NINGUNA -> { }
            case OTRA_PRUEBA -> inscribir(listaEspera, "RM-URG", "RM", Prioridad.URGENTE, 2);
            case RETIRADA -> {
                inscribir(listaEspera, "TAC-RET", "TAC", Prioridad.URGENTE, 2);
                listaEspera.retirar("TAC-RET", "El paciente renuncia a la prueba");
            }
        }
    }

    private static void inscribir(ListaEsperaServiceImpl listaEspera, String id, String prueba,
                                  Prioridad prioridad, int diaDiciembre) {
        listaEspera.inscribir(new SolicitudPruebaDTO(id, "pac-" + id, "med-1", prueba, prioridad, "Indicación",
                "Justificación", LocalDateTime.of(LocalDate.of(2026, 12, diaDiciembre), LocalTime.of(9, 0)),
                EstadoSolicitud.PENDIENTE_CITACION, false, null));
    }

    // ------------------------------------------------------------------ Comprobaciones

    private static final String[] SOLICITUDES = {ID_CANCELADA, "ORD-03", "PREF-08", "PREF-12", "RM-URG", "TAC-RET"};

    /** Estado de cada solicitud inscrita en la lista de espera del caso. */
    private static Map<String, EstadoEntradaEspera> estados(ListaEsperaServiceImpl listaEspera) {
        Map<String, EstadoEntradaEspera> estados = new LinkedHashMap<>();
        for (String id : SOLICITUDES) {
            var entrada = listaEspera.obtenerEntrada(id);
            if (entrada != null) {
                estados.put(id, entrada.estado());
            }
        }
        return estados;
    }

    /** Sin reasignación: el turno conserva su estado y no se crea ninguna cita ni cambia la lista. */
    private static void comprobarSinCambios(String caso, AgendaServiceImpl agendas,
                                            ListaEsperaServiceImpl listaEspera, CitaRepositoryInMemory citas,
                                            EstadoTurno estadoInicial,
                                            Map<String, EstadoEntradaEspera> estadosAntes) {
        assertEquals(estadoInicial, agendas.obtenerTurno(ID_TURNO).estado(), caso + ": estado del turno");
        assertEquals(estadosAntes, estados(listaEspera), caso + ": la lista de espera no cambia");
        for (String id : SOLICITUDES) {
            assertTrue(citas.buscarPorSolicitud(id).isEmpty(), caso + ": no se crea cita para " + id);
        }
    }

    private static Class<? extends RuntimeException> excepcion(String nombre) {
        return switch (nombre) {
            case "IllegalArgumentException" -> IllegalArgumentException.class;
            case "IllegalStateException" -> IllegalStateException.class;
            default -> throw new IllegalArgumentException("Resultado esperado no reconocido: " + nombre);
        };
    }
}
