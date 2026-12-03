package es.uclm.esi.iso2.sescam.catalogo.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;

import java.util.List;
import java.util.Objects;

/**
 * Controlador de presentación del CU-17 para el Administrador del Sistema.
 * Delega en el contrato del catálogo; las validaciones las hace el dominio.
 */
public class CatalogoConfiguracionController {

    private final ICatalogoConfiguracionService catalogoService;

    public CatalogoConfiguracionController(ICatalogoConfiguracionService catalogoService) {
        this.catalogoService = Objects.requireNonNull(catalogoService,
                "El servicio del catálogo no puede ser nulo");
    }

    public PruebaCatalogoDTO obtenerTipoPrueba(String idOCodigo) {
        return catalogoService.obtenerTipoPrueba(idOCodigo);
    }

    public List<PruebaCatalogoDTO> listarCatalogoActivo() {
        return catalogoService.listarCatalogoActivo();
    }

    public PruebaCatalogoDTO guardarTipoPrueba(PruebaCatalogoDTO prueba) {
        return catalogoService.guardarTipoPrueba(prueba);
    }

    public boolean desactivarTipoPrueba(String id) {
        return catalogoService.desactivarTipoPrueba(id);
    }
}
