package es.uclm.esi.iso2.sescam.informes.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoInforme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias :: InformeRadiologicoRepositoryInMemory (CU-09)")
class InformeRadiologicoRepositoryInMemoryTest {

    private InformeRadiologicoRepositoryInMemory repository;

    @BeforeEach
    void setUp() {
        repository = new InformeRadiologicoRepositoryInMemory();
    }

    private InformeRadiologicoDTO crearDto(String id, String pacienteId, String citaId) {
        return new InformeRadiologicoDTO(
                id,
                citaId,
                pacienteId,
                "MED-PRES-1",
                "RAD-1",
                "1.2.840.10008.1",
                LocalDateTime.of(2026, 11, 30, 10, 0),
                null,
                "Hallazgos normales",
                "Sin patologia aguda",
                false,
                EstadoInforme.BORRADOR,
                null
        );
    }

    @Test
    @DisplayName("Debe guardar, buscar por id y aislar copias defensivas")
    void testGuardarYBuscarPorIdConCopiaDefensiva() {
        InformeRadiologicoDTO original = crearDto("INF-001", "PAC-1", "CITA-1");
        InformeRadiologicoDTO guardado = repository.guardar(original);

        // Mutar el original o el devuelto no debe alterar lo almacenado
        original.setHallazgos("MUTADO");
        guardado.setHallazgos("MUTADO_2");

        Optional<InformeRadiologicoDTO> recuperado = repository.buscarPorId("INF-001");
        assertTrue(recuperado.isPresent());
        assertEquals("Hallazgos normales", recuperado.get().getHallazgos());
    }

    @Test
    @DisplayName("Debe filtrar por pacienteId, citaId, listarTodos y limpiar")
    void testConsultasYLimpieza() {
        repository.guardar(crearDto("INF-1", "PAC-1", "CITA-1"));
        repository.guardar(crearDto("INF-2", "PAC-1", "CITA-2"));
        repository.guardar(crearDto("INF-3", "PAC-2", "CITA-3"));

        List<InformeRadiologicoDTO> dePac1 = repository.buscarPorPacienteId("PAC-1");
        assertEquals(2, dePac1.size());
        assertEquals(1, repository.buscarPorCitaId("CITA-2").size());
        assertEquals(3, repository.listarTodos().size());

        assertTrue(repository.buscarPorId(null).isEmpty());
        assertTrue(repository.buscarPorId(" ").isEmpty());
        assertTrue(repository.buscarPorPacienteId(null).isEmpty());
        assertTrue(repository.buscarPorCitaId("").isEmpty());

        repository.limpiar();
        assertTrue(repository.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("Debe rechazar informes nulos o sin identificador")
    void testGuardarInvalido() {
        assertThrows(IllegalArgumentException.class, () -> repository.guardar(null));
        InformeRadiologicoDTO sinId = crearDto(" ", "PAC-1", "CITA-1");
        assertThrows(IllegalArgumentException.class, () -> repository.guardar(sinId));
        InformeRadiologicoDTO idNulo = crearDto(null, "PAC-1", "CITA-1");
        assertThrows(IllegalArgumentException.class, () -> repository.guardar(idNulo));
    }
}
