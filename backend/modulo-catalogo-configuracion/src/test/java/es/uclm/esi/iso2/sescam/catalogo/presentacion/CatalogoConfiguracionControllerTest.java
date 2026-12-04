package es.uclm.esi.iso2.sescam.catalogo.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Pruebas del controlador de presentación del CU-17 con el servicio simulado.
 */
@ExtendWith(MockitoExtension.class)
class CatalogoConfiguracionControllerTest {

    @Mock
    private ICatalogoConfiguracionService catalogo;

    private CatalogoConfiguracionController controller;
    private PruebaCatalogoDTO prueba;

    @BeforeEach
    void setUp() {
        controller = new CatalogoConfiguracionController(catalogo);
        prueba = new PruebaCatalogoDTO("tp-tac", "TAC-CRA", "TAC craneal", ModalidadPrueba.TAC, 20,
                false, false, null, false, true);
    }

    @Test
    void rechazaServicioNulo() {
        assertThrows(NullPointerException.class, () -> new CatalogoConfiguracionController(null));
    }

    @Test
    void delegaLasConsultas() {
        when(catalogo.obtenerTipoPrueba("TAC-CRA")).thenReturn(prueba);
        when(catalogo.listarCatalogoActivo()).thenReturn(List.of(prueba));

        assertSame(prueba, controller.obtenerTipoPrueba("TAC-CRA"));
        assertEquals(List.of(prueba), controller.listarCatalogoActivo());
    }

    @Test
    void delegaGuardarYDesactivar() {
        when(catalogo.guardarTipoPrueba(prueba)).thenReturn(prueba);
        when(catalogo.desactivarTipoPrueba("tp-tac")).thenReturn(true);
        when(catalogo.desactivarTipoPrueba("tp-rx")).thenReturn(false);

        assertSame(prueba, controller.guardarTipoPrueba(prueba));
        assertTrue(controller.desactivarTipoPrueba("tp-tac"));
        assertFalse(controller.desactivarTipoPrueba("tp-rx"));
    }

    @Test
    void propagaLasExcepcionesDelDominio() {
        when(catalogo.guardarTipoPrueba(prueba)).thenThrow(new IllegalStateException("Código duplicado"));
        when(catalogo.desactivarTipoPrueba("nada")).thenThrow(new IllegalArgumentException("No existe"));

        assertThrows(IllegalStateException.class, () -> controller.guardarTipoPrueba(prueba));
        assertThrows(IllegalArgumentException.class, () -> controller.desactivarTipoPrueba("nada"));
    }
}
