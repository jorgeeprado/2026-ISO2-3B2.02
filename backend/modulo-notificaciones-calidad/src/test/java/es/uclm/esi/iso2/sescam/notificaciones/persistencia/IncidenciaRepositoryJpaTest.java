package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncidenciaRepositoryJpaTest {

    @Mock
    private IncidenciaJpaRepository jpa;

    @InjectMocks
    private IncidenciaRepositoryJpa repository;

    @Test
    void guardarConvierteEntreDominioYEntidadSinPerderDatos() {
        when(jpa.save(any(IncidenciaEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Incidencia encuesta = new Incidencia(new IncidenciaDTO("i-1", "paciente-1", "cita-1", null,
                "Bien", 4, LocalDateTime.parse("2026-12-01T10:00:00")), "paciente-1");

        Incidencia guardada = repository.guardar(encuesta);

        assertEquals("paciente-1", guardada.getRegistradaPor());
        assertEquals("cita-1", guardada.getDto().getCitaId());
        assertEquals(4, guardada.getDto().getPuntuacionSatisfaccion());
        assertEquals(encuesta.getDto().getFechaRegistro(), guardada.getDto().getFechaRegistro());
    }

    @Test
    void rechazaDatosInvalidosSinAccederALaBaseDeDatos() {
        assertThrows(NullPointerException.class, () -> repository.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> repository.buscarPorPaciente(null));
        assertThrows(IllegalArgumentException.class, () -> repository.buscarPorPaciente(" "));
        assertThrows(NullPointerException.class, () -> new IncidenciaRepositoryJpa(null));
        verifyNoInteractions(jpa);
    }

    @Test
    void limpiarBorraTodo() {
        repository.limpiar();

        verify(jpa).deleteAll();
    }
}
