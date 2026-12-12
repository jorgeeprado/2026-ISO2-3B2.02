package es.uclm.esi.iso2.sescam.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import es.uclm.esi.iso2.sescam.common.dto.FiltroNotificacionDTO;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.ICanalNotificacion;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionDeliveryException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionDispatchException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.NotificacionRepositoryInMemory;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de calidad ISO/IEC 25010 del Módulo 4 aplicadas a CU-02 y CU-24 (D-043). */
class NotificacionesAlertasCalidadIso25010Test {

    private final NotificacionRepositoryInMemory repositorio = new NotificacionRepositoryInMemory();
    private final List<String> entregadas = new ArrayList<>();
    private final ICanalNotificacion correcto = notificacion -> entregadas.add(notificacion.getId());

    @Test
    @DisplayName("RNF-01: 200 recordatorios y su consulta terminan dentro de 1,5 s")
    void eficienciaDeEmisionYConsulta() {
        NotificacionesCalidadService servicio = servicio(correcto);

        assertTimeout(Duration.ofMillis(1500), () -> {
            IntStream.range(0, 200).forEach(i -> servicio.enviarRecordatorioCita("cita-" + i, "paciente-1"));
            assertEquals(200, servicio.consultarNotificacionesPorUsuario(
                    new FiltroNotificacionDTO("paciente-1", null, null, null)).size());
        });
    }

    @Test
    @DisplayName("RNF-07: la alerta crítica llega por el canal sano aunque otro falle")
    void toleranciaAFallosDeUnCanal() {
        ICanalNotificacion averiado = notificacion -> {
            throw new IllegalStateException("Canal averiado");
        };
        NotificacionesCalidadService servicio = servicio(averiado, correcto);

        assertThrows(NotificacionDispatchException.class,
                () -> servicio.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"));

        assertEquals(1, entregadas.size());
        assertEquals(1, servicio.consultarNotificaciones("medico-7").size());
    }

    @Test
    @DisplayName("RNF-07: una alerta que no se entrega queda registrada")
    void noSePierdeLaAlertaSinEntrega() {
        NotificacionesCalidadService servicio = servicio(notificacion -> {
            throw new NotificacionDeliveryException("Sin conexión");
        });

        assertThrows(NotificacionDispatchException.class,
                () -> servicio.emitirAlertaHallazgoCritico("medico-7", "informe-3", "Hemorragia"));

        assertEquals(1, servicio.consultarNotificaciones("medico-7").size());
    }

    private NotificacionesCalidadService servicio(ICanalNotificacion... canales) {
        return new NotificacionesCalidadService(repositorio, List.of(canales), Clock.systemUTC());
    }
}
