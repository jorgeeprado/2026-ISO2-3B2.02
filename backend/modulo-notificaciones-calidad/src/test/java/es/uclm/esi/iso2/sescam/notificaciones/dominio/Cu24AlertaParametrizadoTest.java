package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import es.uclm.esi.iso2.sescam.common.dto.NotificacionDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoNotificacion;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.INotificacionRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

/**
 * CU-24 / RN-06 (D-033): pruebas de caja negra de
 * {@link NotificacionesCalidadService#emitirAlertaHallazgoCritico(String, String, String)}.
 *
 * <p>Los casos de {@code cu24-casos.csv} salen de las clases de equivalencia, los valores límite y la
 * conjetura de errores de las cuatro variables (médico prescriptor, informe, detalle y canales). Los valores
 * válidos se combinan por pares (pairwise) y cada valor inválido va en un caso aparte con el resto válido.</p>
 *
 * <p>Codificación de los valores del CSV: {@code NULO} es {@code null}, {@code VACIA} es la cadena vacía,
 * {@code BLANCOS} es espacio, tabulador y espacio, {@code x*N} repite {@code x} N veces y {@code +} concatena.
 * El resultado esperado es {@code ESTADO/DETALLE} si la alerta se persiste, {@code RECHAZADA/campo} si se
 * rechaza el dato o {@code SIN_CANALES} si no hay canales configurados.</p>
 */
@ExtendWith(MockitoExtension.class)
class Cu24AlertaParametrizadoTest {

    private static final Instant AHORA = Instant.parse("2026-12-14T09:30:00Z");
    private static final Pattern REPETICION = Pattern.compile("(.+)\\*(\\d+)");

    @Mock
    private INotificacionRepository repository;

    @Mock
    private ICanalNotificacion correo;

    @Mock
    private ICanalNotificacion sms;

    @BeforeEach
    void setUp() {
        lenient().when(repository.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/cu24-casos.csv", numLinesToSkip = 1)
    void emitirAlertaHallazgoCritico(
            String id, String medico, String informe, String detalle, String canales, String esperado)
            throws Exception {
        String medicoPrescriptorId = valor(medico);
        String informeId = valor(informe);
        String detalleAlerta = valor(detalle);
        List<ICanalNotificacion> configurados = configurar(canales);
        NotificacionesCalidadService service = crearServicio(configurados);
        String[] resultado = esperado.split("/");

        switch (resultado[0]) {
            case "RECHAZADA" -> {
                IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                        () -> service.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta));
                assertEquals(resultado[1] + " es obligatorio", error.getMessage());
                verifyNoInteractions(repository, correo, sms);
            }
            case "SIN_CANALES" -> {
                IllegalStateException error = assertThrows(IllegalStateException.class,
                        () -> service.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta));
                assertEquals("No hay canales de notificación configurados", error.getMessage());
                verifyNoInteractions(repository);
            }
            case "ENVIADA", "PARCIAL", "FALLIDA" -> comprobarEmision(
                    service, configurados, EstadoEnvio.valueOf(resultado[0]), "RECORTADO".equals(resultado[1]),
                    medicoPrescriptorId, informeId, detalleAlerta);
            default -> fail(id + ": resultado esperado desconocido en el CSV: " + esperado);
        }
    }

    private void comprobarEmision(
            NotificacionesCalidadService service,
            List<ICanalNotificacion> configurados,
            EstadoEnvio estado,
            boolean recortado,
            String medicoPrescriptorId,
            String informeId,
            String detalleAlerta) throws Exception {
        String detalleEsperado = detalleAlerta.strip();
        if (recortado) {
            detalleEsperado = detalleEsperado.substring(
                    0, NotificacionesCalidadService.LONGITUD_MAXIMA_DETALLE - 1) + "…";
        }

        String idDevuelto;
        if (estado == EstadoEnvio.ENVIADA) {
            NotificacionDTO alerta = service.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta);
            comprobarAlerta(alerta, medicoPrescriptorId, informeId, detalleEsperado);
            idDevuelto = alerta.getId();
        } else {
            NotificacionDispatchException error = assertThrows(NotificacionDispatchException.class,
                    () -> service.emitirAlertaHallazgoCritico(medicoPrescriptorId, informeId, detalleAlerta));
            assertEquals(estado, error.getEstadoEnvio());
            idDevuelto = error.getNotificacionId();
        }

        // Se persiste como PENDIENTE antes del despacho y después con el estado final y los contadores.
        ArgumentCaptor<Notificacion> registros = ArgumentCaptor.forClass(Notificacion.class);
        verify(repository, times(2)).guardar(registros.capture());
        Notificacion pendiente = registros.getAllValues().get(0);
        Notificacion finalizada = registros.getAllValues().get(1);
        assertEquals(EstadoEnvio.PENDIENTE, pendiente.getEstadoEnvio());
        assertEquals(estado, finalizada.getEstadoEnvio());
        int fallidos = switch (estado) {
            case ENVIADA -> 0;
            case PARCIAL -> 1;
            default -> configurados.size();
        };
        assertEquals(configurados.size() - fallidos, finalizada.getCanalesEnviados());
        assertEquals(fallidos, finalizada.getCanalesFallidos());
        comprobarAlerta(finalizada.getDto(), medicoPrescriptorId, informeId, detalleEsperado);
        assertEquals(idDevuelto, finalizada.getDto().getId());

        // Se intenta la entrega por todos los canales, aunque alguno falle (D-043).
        for (ICanalNotificacion canal : configurados) {
            verify(canal).enviar(argThat(enviada -> idDevuelto.equals(enviada.getId())
                    && enviada.getTipo() == TipoNotificacion.ALERTA_HALLAZGO_CRITICO));
        }
    }

    private static void comprobarAlerta(
            NotificacionDTO alerta, String medicoPrescriptorId, String informeId, String detalleEsperado) {
        assertEquals(medicoPrescriptorId, alerta.getDestinatarioId());
        assertEquals(TipoNotificacion.ALERTA_HALLAZGO_CRITICO, alerta.getTipo());
        assertEquals(informeId, alerta.getReferenciaEntidadId());
        assertTrue(alerta.getTitulo().startsWith("ALERTA PRIORITARIA"));
        assertTrue(alerta.getMensaje().contains("informe radiológico " + informeId + " de un paciente"));
        assertTrue(alerta.getMensaje().contains("Detalle: " + detalleEsperado + ". Revise"),
                "El detalle del mensaje no es el esperado");
        assertEquals(LocalDateTime.ofInstant(AHORA, ZoneOffset.UTC), alerta.getFechaEmision());
        assertFalse(alerta.isLeida());
    }

    private List<ICanalNotificacion> configurar(String canales) throws Exception {
        switch (canales) {
            case "DOS_ENTREGAN":
                return List.of(correo, sms);
            case "UNO_ENTREGA":
                return List.of(correo);
            case "UNO_FALLA":
                lenient().doThrow(new NotificacionDeliveryException("SMS caído")).when(sms).enviar(any());
                return List.of(correo, sms);
            case "ERROR_INESPERADO":
                lenient().doThrow(new IllegalStateException("Fallo no previsto")).when(correo).enviar(any());
                return List.of(correo, sms);
            case "TODOS_FALLAN":
                lenient().doThrow(new NotificacionDeliveryException("Correo caído")).when(correo).enviar(any());
                lenient().doThrow(new NotificacionDeliveryException("SMS caído")).when(sms).enviar(any());
                return List.of(correo, sms);
            case "NINGUNO":
                return List.of();
            default:
                throw new IllegalArgumentException("Configuración de canales desconocida en el CSV: " + canales);
        }
    }

    private NotificacionesCalidadService crearServicio(List<ICanalNotificacion> canales) {
        Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);
        if (canales.isEmpty()) {
            // Sin canales solo se puede construir con el proveedor de Spring, como en el arranque real.
            return new NotificacionesCalidadService(
                    repository, new StaticListableBeanFactory().getBeanProvider(ICanalNotificacion.class), reloj);
        }
        return new NotificacionesCalidadService(repository, canales, reloj);
    }

    /** Traduce la codificación del CSV al valor real del parámetro. */
    private static String valor(String codigo) {
        switch (codigo) {
            case "NULO":
                return null;
            case "VACIA":
                return "";
            default:
                StringBuilder valor = new StringBuilder();
                for (String parte : codigo.split("\\+")) {
                    Matcher repeticion = REPETICION.matcher(parte);
                    if ("BLANCOS".equals(parte)) {
                        valor.append(" \t ");
                    } else if (repeticion.matches()) {
                        valor.append(repeticion.group(1).repeat(Integer.parseInt(repeticion.group(2))));
                    } else {
                        valor.append(parte);
                    }
                }
                return valor.toString();
        }
    }
}
