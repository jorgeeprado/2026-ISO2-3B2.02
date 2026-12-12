package es.uclm.esi.iso2.sescam.catalogo.dominio;

import es.uclm.esi.iso2.sescam.catalogo.persistencia.TipoPruebaRepositoryInMemory;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de flujo del CU-17 sobre el repositorio en memoria.
 */
class CatalogoConfiguracionFlujoTest {

    private CatalogoConfiguracionServiceImpl catalogo;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoConfiguracionServiceImpl(new TipoPruebaRepositoryInMemory());
        catalogo.guardarTipoPrueba(prueba("tp-tac", "TAC-CRA", ModalidadPrueba.TAC, 20, false, false));
        catalogo.guardarTipoPrueba(prueba("tp-rm", "RM-LUM", ModalidadPrueba.RM, 45, false, true));
        catalogo.guardarTipoPrueba(prueba("tp-rx", "RX-TOR", ModalidadPrueba.RX, 10, false, false));
    }

    @Test
    void flujoCompletoDelCatalogo() {
        assertEquals(List.of("RM-LUM", "RX-TOR", "TAC-CRA"), codigos(catalogo.listarCatalogoActivo()));

        // Actualización del TAC: pasa a llevar contraste, así que necesita consentimiento (RN-04)
        PruebaCatalogoDTO tac = catalogo.obtenerTipoPrueba("TAC-CRA");
        tac.setRequiereContraste(true);
        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarTipoPrueba(tac));
        tac.setRequiereConsentimientoInformado(true);
        tac.setDuracionEstimadaMinutos(30);
        catalogo.guardarTipoPrueba(tac);
        assertEquals(30, catalogo.obtenerTipoPrueba("tp-tac").getDuracionEstimadaMinutos());
        assertEquals(3, catalogo.listarCatalogoActivo().size());

        assertTrue(catalogo.desactivarTipoPrueba("tp-rx"));
        assertFalse(catalogo.desactivarTipoPrueba("tp-rx"));
        assertEquals(List.of("RM-LUM", "TAC-CRA"), codigos(catalogo.listarCatalogoActivo()));

        // La analítica sigue resolviendo la modalidad de una prueba dada de baja
        PruebaCatalogoDTO rx = catalogo.obtenerTipoPrueba("RX-TOR");
        assertFalse(rx.isActiva());
        assertEquals(ModalidadPrueba.RX, rx.getModalidad());

        rx.setActiva(true);
        catalogo.guardarTipoPrueba(rx);
        assertEquals(3, catalogo.listarCatalogoActivo().size());
    }

    @Test
    void noSePuedeReutilizarElCodigoDeOtraPrueba() {
        PruebaCatalogoDTO copia = prueba("tp-tac-2", "TAC-CRA", ModalidadPrueba.TAC, 20, false, false);

        assertThrows(IllegalStateException.class, () -> catalogo.guardarTipoPrueba(copia));
        assertNull(catalogo.obtenerTipoPrueba("tp-tac-2"));
    }

    @Test
    void cambiarElCodigoDeUnaPruebaLiberaElAnterior() {
        PruebaCatalogoDTO tac = catalogo.obtenerTipoPrueba("tp-tac");
        tac.setCodigo("TAC-CRA-2");
        catalogo.guardarTipoPrueba(tac);

        assertNull(catalogo.obtenerTipoPrueba("TAC-CRA"));
        assertEquals("tp-tac", catalogo.obtenerTipoPrueba("TAC-CRA-2").getId());
    }

    @Test
    void losDtoDevueltosNoModificanElCatalogo() {
        PruebaCatalogoDTO guardada = catalogo.guardarTipoPrueba(
                prueba("tp-us", "US-ABD", ModalidadPrueba.US, 15, false, false));
        guardada.setNombre("Cambiado");
        catalogo.listarCatalogoActivo().get(0).setActiva(false);
        catalogo.obtenerTipoPrueba("tp-tac").setModalidad(ModalidadPrueba.RM);

        assertEquals("Prueba US-ABD", catalogo.obtenerTipoPrueba("tp-us").getNombre());
        assertEquals(4, catalogo.listarCatalogoActivo().size());
        assertEquals(ModalidadPrueba.TAC, catalogo.obtenerTipoPrueba("tp-tac").getModalidad());
    }

    @Test
    void desactivarUnaPruebaInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> catalogo.desactivarTipoPrueba("tp-nada"));
    }

    private static PruebaCatalogoDTO prueba(String id, String codigo, ModalidadPrueba modalidad, int duracion,
                                            boolean contraste, boolean consentimiento) {
        return new PruebaCatalogoDTO(id, codigo, "Prueba " + codigo, modalidad, duracion, contraste,
                consentimiento, null, false, true);
    }

    private static List<String> codigos(List<PruebaCatalogoDTO> pruebas) {
        return pruebas.stream().map(PruebaCatalogoDTO::getCodigo).toList();
    }
}
