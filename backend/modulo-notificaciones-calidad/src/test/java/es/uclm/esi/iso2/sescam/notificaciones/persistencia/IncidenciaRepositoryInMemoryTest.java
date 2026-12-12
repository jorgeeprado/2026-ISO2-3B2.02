package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class IncidenciaRepositoryInMemoryTest {

    private final IncidenciaRepositoryInMemory repository = new IncidenciaRepositoryInMemory();

    @Test
    void devuelveSoloLasDelPacienteOrdenadasPorFecha() {
        repository.guardar(crear("i-2", "paciente-1", "2026-12-01T11:00:00"));
        repository.guardar(crear("i-1", "paciente-1", "2026-12-01T10:00:00"));
        repository.guardar(crear("i-3", "paciente-2", "2026-12-01T09:00:00"));

        List<Incidencia> resultado = repository.buscarPorPaciente("paciente-1");

        assertEquals(List.of("i-1", "i-2"), resultado.stream().map(Incidencia::getId).toList());
    }

    @Test
    void noPermiteAlterarLoAlmacenadoDesdeFuera() {
        IncidenciaDTO original = crear("i-1", "paciente-1", "2026-12-01T10:00:00").getDto();
        repository.guardar(new Incidencia(original, null));

        original.setDescripcion("alterada");
        repository.buscarPorPaciente("paciente-1").get(0).getDto().setPacienteId("otro");

        IncidenciaDTO almacenada = repository.buscarPorPaciente("paciente-1").get(0).getDto();
        assertEquals("Descripción", almacenada.getDescripcion());
        assertEquals("paciente-1", almacenada.getPacienteId());
    }

    @Test
    void rechazaDatosInvalidosYPermiteLimpiar() {
        assertThrows(NullPointerException.class, () -> repository.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> repository.buscarPorPaciente(null));
        assertThrows(IllegalArgumentException.class, () -> repository.buscarPorPaciente(" "));

        repository.guardar(crear("i-1", "paciente-1", "2026-12-01T10:00:00"));
        repository.limpiar();

        assertTrue(repository.buscarPorPaciente("paciente-1").isEmpty());
    }

    private static Incidencia crear(String id, String pacienteId, String fecha) {
        return new Incidencia(new IncidenciaDTO(id, pacienteId, null, TipoIncidencia.TECNICA,
                "Descripción", null, LocalDateTime.parse(fecha)), pacienteId);
    }
}
