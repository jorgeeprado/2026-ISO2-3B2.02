package es.uclm.esi.iso2.sescam.catalogo.dominio;

import es.uclm.esi.iso2.sescam.catalogo.persistencia.ITipoPruebaRepository;
import es.uclm.esi.iso2.sescam.catalogo.persistencia.TipoPruebaRegistro;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del dominio del CU-17 con el repositorio simulado.
 */
@ExtendWith(MockitoExtension.class)
class CatalogoConfiguracionServiceImplTest {

    @Mock
    private ITipoPruebaRepository repositorio;
    @Captor
    private ArgumentCaptor<TipoPruebaRegistro> captor;

    private CatalogoConfiguracionServiceImpl servicio;

    @BeforeEach
    void setUp() {
        servicio = new CatalogoConfiguracionServiceImpl(repositorio);
    }

    @Test
    void constructorRechazaRepositorioNulo() {
        assertThrows(NullPointerException.class, () -> new CatalogoConfiguracionServiceImpl(null));
    }

    // obtenerTipoPrueba

    @Test
    void obtenerTipoPruebaRechazaIdNuloOVacio() {
        assertThrows(IllegalArgumentException.class, () -> servicio.obtenerTipoPrueba(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.obtenerTipoPrueba(""));
        assertThrows(IllegalArgumentException.class, () -> servicio.obtenerTipoPrueba("  "));
        verifyNoInteractions(repositorio);
    }

    @Test
    void obtenerTipoPruebaBuscaPrimeroPorId() {
        when(repositorio.buscarPorId("tp-tac")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", true)));

        PruebaCatalogoDTO prueba = servicio.obtenerTipoPrueba("tp-tac");

        assertEquals("TAC-CRA", prueba.getCodigo());
        assertEquals(ModalidadPrueba.TAC, prueba.getModalidad());
        verify(repositorio, never()).buscarPorCodigo(any());
    }

    @Test
    void obtenerTipoPruebaBuscaPorCodigoSiNoEncuentraElId() {
        when(repositorio.buscarPorId("TAC-CRA")).thenReturn(Optional.empty());
        when(repositorio.buscarPorCodigo("TAC-CRA")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", true)));

        assertEquals("tp-tac", servicio.obtenerTipoPrueba("TAC-CRA").getId());
    }

    @Test
    void obtenerTipoPruebaDevuelveTambienLasInactivas() {
        when(repositorio.buscarPorId("tp-tac")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", false)));

        PruebaCatalogoDTO prueba = servicio.obtenerTipoPrueba("tp-tac");

        assertFalse(prueba.isActiva());
        assertEquals(ModalidadPrueba.TAC, prueba.getModalidad());
    }

    @Test
    void obtenerTipoPruebaDevuelveNullSiNoExiste() {
        when(repositorio.buscarPorId("nada")).thenReturn(Optional.empty());
        when(repositorio.buscarPorCodigo("nada")).thenReturn(Optional.empty());

        assertNull(servicio.obtenerTipoPrueba("nada"));
    }

    @Test
    void obtenerTipoPruebaDevuelveUnaCopiaNueva() {
        when(repositorio.buscarPorId("tp-tac")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", true)));

        PruebaCatalogoDTO primera = servicio.obtenerTipoPrueba("tp-tac");
        primera.setNombre("Cambiado");
        PruebaCatalogoDTO segunda = servicio.obtenerTipoPrueba("tp-tac");

        assertNotSame(primera, segunda);
        assertEquals("TAC craneal", segunda.getNombre());
    }

    // listarCatalogoActivo

    @Test
    void listarCatalogoActivoDevuelveSoloActivasOrdenadasPorCodigo() {
        when(repositorio.listarTodos()).thenReturn(List.of(
                registro("tp-3", "US-ABD", true),
                registro("tp-1", "RX-TOR", false),
                registro("tp-2", "MAM-01", true)));

        List<PruebaCatalogoDTO> activas = servicio.listarCatalogoActivo();

        assertEquals(List.of("MAM-01", "US-ABD"), activas.stream().map(PruebaCatalogoDTO::getCodigo).toList());
        assertTrue(activas.stream().allMatch(PruebaCatalogoDTO::isActiva));
    }

    @Test
    void listarCatalogoActivoDevuelveListaVaciaSinPruebas() {
        when(repositorio.listarTodos()).thenReturn(List.of());

        assertTrue(servicio.listarCatalogoActivo().isEmpty());
    }

    // guardarTipoPrueba

    @Test
    void guardarTipoPruebaCreaYDevuelveUnaCopia() {
        when(repositorio.buscarPorCodigo("TAC-CRA")).thenReturn(Optional.empty());
        when(repositorio.guardar(any())).thenAnswer(returnsFirstArg());
        PruebaCatalogoDTO dto = dto();

        PruebaCatalogoDTO guardada = servicio.guardarTipoPrueba(dto);

        verify(repositorio).guardar(captor.capture());
        assertNotSame(dto, guardada);
        assertEquals("tp-tac", guardada.getId());
        assertEquals(20, guardada.getDuracionEstimadaMinutos());
        dto.setNombre("Cambiado después");
        assertEquals("TAC craneal", captor.getValue().nombre());
    }

    @Test
    void guardarTipoPruebaActualizaSiElCodigoEsDelMismoId() {
        when(repositorio.buscarPorCodigo("TAC-CRA")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", true)));
        when(repositorio.guardar(any())).thenAnswer(returnsFirstArg());
        PruebaCatalogoDTO dto = dto();
        dto.setNombre("TAC craneal sin contraste");

        assertEquals("TAC craneal sin contraste", servicio.guardarTipoPrueba(dto).getNombre());
    }

    @Test
    void guardarTipoPruebaRechazaCodigoDeOtroTipo() {
        when(repositorio.buscarPorCodigo("TAC-CRA")).thenReturn(Optional.of(registro("tp-otro", "TAC-CRA", true)));

        assertThrows(IllegalStateException.class, () -> servicio.guardarTipoPrueba(dto()));
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void guardarTipoPruebaRechazaNulo() {
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(null));
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaExigeIdCodigoYNombre() {
        for (String vacio : new String[] {null, "", " "}) {
            PruebaCatalogoDTO sinId = dto();
            sinId.setId(vacio);
            PruebaCatalogoDTO sinCodigo = dto();
            sinCodigo.setCodigo(vacio);
            PruebaCatalogoDTO sinNombre = dto();
            sinNombre.setNombre(vacio);

            assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(sinId));
            assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(sinCodigo));
            assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(sinNombre));
        }
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaExigeModalidad() {
        PruebaCatalogoDTO dto = dto();
        dto.setModalidad(null);

        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(dto));
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaRechazaDuracionFueraDeRango() {
        PruebaCatalogoDTO cero = dto();
        cero.setDuracionEstimadaMinutos(0);
        PruebaCatalogoDTO negativa = dto();
        negativa.setDuracionEstimadaMinutos(-5);
        PruebaCatalogoDTO excesiva = dto();
        excesiva.setDuracionEstimadaMinutos(CatalogoConfiguracionServiceImpl.DURACION_MAXIMA_MINUTOS + 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(cero));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(negativa));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(excesiva));
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaAceptaLosLimitesDeDuracion() {
        when(repositorio.guardar(any())).thenAnswer(returnsFirstArg());
        PruebaCatalogoDTO minima = dto();
        minima.setDuracionEstimadaMinutos(CatalogoConfiguracionServiceImpl.DURACION_MINIMA_MINUTOS);
        PruebaCatalogoDTO maxima = dto();
        maxima.setDuracionEstimadaMinutos(CatalogoConfiguracionServiceImpl.DURACION_MAXIMA_MINUTOS);

        assertEquals(1, servicio.guardarTipoPrueba(minima).getDuracionEstimadaMinutos());
        assertEquals(480, servicio.guardarTipoPrueba(maxima).getDuracionEstimadaMinutos());
    }

    @Test
    void guardarTipoPruebaRmSinConsentimientoIncumpleRn04() {
        PruebaCatalogoDTO rm = dto();
        rm.setModalidad(ModalidadPrueba.RM);
        rm.setRequiereConsentimientoInformado(false);

        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(rm));
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaConContrasteSinConsentimientoIncumpleRn04() {
        PruebaCatalogoDTO contraste = dto();
        contraste.setRequiereContraste(true);
        contraste.setRequiereConsentimientoInformado(false);

        assertThrows(IllegalArgumentException.class, () -> servicio.guardarTipoPrueba(contraste));
        verifyNoInteractions(repositorio);
    }

    @Test
    void guardarTipoPruebaRmYContrasteConConsentimientoCumplenRn04() {
        when(repositorio.guardar(any())).thenAnswer(returnsFirstArg());
        PruebaCatalogoDTO rm = dto();
        rm.setModalidad(ModalidadPrueba.RM);
        rm.setRequiereConsentimientoInformado(true);
        PruebaCatalogoDTO contraste = dto();
        contraste.setRequiereContraste(true);
        contraste.setRequiereConsentimientoInformado(true);

        assertEquals(ModalidadPrueba.RM, servicio.guardarTipoPrueba(rm).getModalidad());
        assertTrue(servicio.guardarTipoPrueba(contraste).isRequiereContraste());
    }

    // desactivarTipoPrueba

    @Test
    void desactivarTipoPruebaActivaHaceBajaLogica() {
        when(repositorio.buscarPorId("tp-tac")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", true)));

        assertTrue(servicio.desactivarTipoPrueba("tp-tac"));
        verify(repositorio).guardar(captor.capture());
        assertFalse(captor.getValue().activa());
        assertEquals("TAC-CRA", captor.getValue().codigo());
    }

    @Test
    void desactivarTipoPruebaYaInactivaDevuelveFalse() {
        when(repositorio.buscarPorId("tp-tac")).thenReturn(Optional.of(registro("tp-tac", "TAC-CRA", false)));

        assertFalse(servicio.desactivarTipoPrueba("tp-tac"));
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void desactivarTipoPruebaInexistenteLanzaExcepcion() {
        when(repositorio.buscarPorId("nada")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.desactivarTipoPrueba("nada"));
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void desactivarTipoPruebaRechazaIdNuloOVacio() {
        assertThrows(IllegalArgumentException.class, () -> servicio.desactivarTipoPrueba(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.desactivarTipoPrueba(" "));
        verifyNoInteractions(repositorio);
    }

    private static PruebaCatalogoDTO dto() {
        return new PruebaCatalogoDTO("tp-tac", "TAC-CRA", "TAC craneal", ModalidadPrueba.TAC, 20,
                false, false, "Sin preparación", false, true);
    }

    private static TipoPruebaRegistro registro(String id, String codigo, boolean activa) {
        return new TipoPruebaRegistro(id, codigo, "TAC craneal", ModalidadPrueba.TAC, 20,
                false, false, "Sin preparación", false, activa);
    }
}
