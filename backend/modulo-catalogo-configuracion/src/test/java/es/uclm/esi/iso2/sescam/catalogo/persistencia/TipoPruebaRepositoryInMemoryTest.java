package es.uclm.esi.iso2.sescam.catalogo.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del DAO simulado en memoria del catálogo y de la conversión entre DTO y registro.
 */
class TipoPruebaRepositoryInMemoryTest {

    @Test
    void guardaYBuscaPorIdYPorCodigo() {
        TipoPruebaRepositoryInMemory repo = new TipoPruebaRepositoryInMemory();
        TipoPruebaRegistro tac = registro("tp-tac", "TAC-CRA");
        repo.guardar(tac);
        repo.guardar(registro("tp-rm", "RM-LUM"));

        assertEquals(tac, repo.buscarPorId("tp-tac").orElseThrow());
        assertEquals(tac, repo.buscarPorCodigo("TAC-CRA").orElseThrow());
        assertTrue(repo.buscarPorId("TAC-CRA").isEmpty());
        assertTrue(repo.buscarPorCodigo("tp-tac").isEmpty());
        assertTrue(repo.buscarPorId(null).isEmpty());
        assertTrue(repo.buscarPorCodigo(null).isEmpty());
        assertEquals(2, repo.listarTodos().size());
    }

    @Test
    void guardarReemplazaElMismoIdYRechazaNulos() {
        TipoPruebaRepositoryInMemory repo = new TipoPruebaRepositoryInMemory();
        repo.guardar(registro("tp-tac", "TAC-CRA"));
        TipoPruebaRegistro baja = registro("tp-tac", "TAC-CRA").desactivado();

        assertEquals(baja, repo.guardar(baja));
        assertEquals(List.of(baja), repo.listarTodos());
        assertThrows(IllegalArgumentException.class, () -> repo.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> repo.guardar(registro(null, "X")));
    }

    @Test
    void listarTodosDevuelveUnaListaNoModificable() {
        TipoPruebaRepositoryInMemory repo = new TipoPruebaRepositoryInMemory();
        repo.guardar(registro("tp-tac", "TAC-CRA"));

        List<TipoPruebaRegistro> todos = repo.listarTodos();

        assertThrows(UnsupportedOperationException.class, todos::clear);
        assertEquals(1, repo.listarTodos().size());
    }

    @Test
    void elRegistroCopiaElDtoEnAmbosSentidos() {
        PruebaCatalogoDTO dto = new PruebaCatalogoDTO("tp-rm", "RM-LUM", "RM lumbar", ModalidadPrueba.RM, 45,
                true, true, "Ayunas 6 h", true, true);

        TipoPruebaRegistro registro = TipoPruebaRegistro.desde(dto);
        dto.setNombre("Cambiado");
        PruebaCatalogoDTO vuelta = registro.aDto();
        vuelta.setDuracionEstimadaMinutos(1);

        assertEquals("RM lumbar", registro.nombre());
        assertEquals(45, registro.duracionEstimadaMinutos());
        assertNotSame(vuelta, registro.aDto());
        PruebaCatalogoDTO otra = registro.aDto();
        assertEquals("tp-rm", otra.getId());
        assertEquals("RM-LUM", otra.getCodigo());
        assertEquals(ModalidadPrueba.RM, otra.getModalidad());
        assertTrue(otra.isRequiereContraste());
        assertTrue(otra.isRequiereConsentimientoInformado());
        assertEquals("Ayunas 6 h", otra.getInstruccionesPreparacion());
        assertTrue(otra.isAdmiteSeguimientoPeriodico());
        assertTrue(otra.isActiva());
    }

    @Test
    void desactivadoSoloCambiaLaMarcaDeActiva() {
        TipoPruebaRegistro activo = registro("tp-tac", "TAC-CRA");

        TipoPruebaRegistro baja = activo.desactivado();

        assertFalse(baja.activa());
        assertTrue(activo.activa());
        assertEquals(new TipoPruebaRegistro("tp-tac", "TAC-CRA", "TAC craneal", ModalidadPrueba.TAC, 20,
                false, false, null, false, false), baja);
    }

    @Test
    void desdeRechazaDtoNulo() {
        assertThrows(IllegalArgumentException.class, () -> TipoPruebaRegistro.desde(null));
    }

    private static TipoPruebaRegistro registro(String id, String codigo) {
        return new TipoPruebaRegistro(id, codigo, "TAC craneal", ModalidadPrueba.TAC, 20,
                false, false, null, false, true);
    }
}
