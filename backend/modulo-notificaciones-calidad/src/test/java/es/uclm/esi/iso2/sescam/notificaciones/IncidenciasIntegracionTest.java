package es.uclm.esi.iso2.sescam.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.interfaces.INotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.GestionIncidenciasService;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionesCalidadService;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IIncidenciaRepository;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IncidenciaRepositoryJpa;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.NotificacionRepositoryJpa;
import es.uclm.esi.iso2.sescam.notificaciones.presentacion.NotificacionController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

/**
 * Ensambla las tres capas con Spring y H2, sin ningún puerto de otros módulos: comprueba la inyección
 * de dependencias y la persistencia real de CU-04.
 */
@DataJpaTest
@ContextConfiguration(classes = IncidenciasIntegracionTest.ModuloCompleto.class)
class IncidenciasIntegracionTest {

    @Autowired
    private INotificacionesCalidadService service;

    @Autowired
    private NotificacionController controller;

    @Autowired
    private IIncidenciaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void unaIncidenciaRegistradaPorElContratoSePersisteYSeRecupera() {
        assertNotNull(controller);
        IncidenciaDTO registrada = service.registrarIncidenciaOEncuesta(new IncidenciaDTO(
                null, "paciente-1", null, TipoIncidencia.RECLAMACION_PACIENTE,
                "x".repeat(GestionIncidenciasService.LONGITUD_MAXIMA_DESCRIPCION), null, null));
        entityManager.flush();
        entityManager.clear();

        List<Incidencia> recuperadas = repository.buscarPorPaciente("paciente-1");

        assertEquals(1, recuperadas.size());
        IncidenciaDTO recuperada = recuperadas.get(0).getDto();
        assertEquals(registrada.getId(), recuperada.getId());
        assertEquals(TipoIncidencia.RECLAMACION_PACIENTE, recuperada.getTipo());
        assertEquals(registrada.getDescripcion(), recuperada.getDescripcion());
    }

    @Configuration
    @EnableAutoConfiguration
    @Import({
        NotificacionesConfiguration.class,
        NotificacionRepositoryJpa.class,
        IncidenciaRepositoryJpa.class,
        GestionIncidenciasService.class,
        NotificacionesCalidadService.class,
        NotificacionController.class
    })
    static class ModuloCompleto {}
}
