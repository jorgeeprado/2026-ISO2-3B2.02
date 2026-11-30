package es.uclm.esi.iso2.sescam.integracion;

import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.dto.PruebaDiagnosticaDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.interfaces.CatalogoService;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador puente temporal en la raíz de composición entre {@link ICatalogoConfiguracionService}
 * (contrato canónico usado por Frontend y Módulo 7) y {@link CatalogoService} (Módulo 6 actual),
 * preservando intacto el módulo de catálogo hasta que se cierre su convergencia en #6.
 */
public class CatalogoConfiguracionBridgeAdapter implements ICatalogoConfiguracionService {

    private final CatalogoService catalogoDelegate;
    private final Map<String, PruebaCatalogoDTO> metadatosCatalogo = new ConcurrentHashMap<>();

    public CatalogoConfiguracionBridgeAdapter(CatalogoService catalogoDelegate) {
        this.catalogoDelegate = Objects.requireNonNull(catalogoDelegate, "El servicio de catalogo no puede ser nulo");
    }

    @Override
    public PruebaCatalogoDTO obtenerTipoPrueba(String tipoPruebaId) {
        if (tipoPruebaId == null || tipoPruebaId.isBlank()) {
            return null;
        }
        PruebaCatalogoDTO meta = metadatosCatalogo.get(tipoPruebaId);
        if (meta != null) {
            return meta;
        }
        PruebaDiagnosticaDTO basica = catalogoDelegate.obtenerPruebaPorId(tipoPruebaId);
        return basica != null ? desdeDiagnostica(basica) : null;
    }

    @Override
    public List<PruebaCatalogoDTO> listarCatalogoActivo() {
        return catalogoDelegate.listarTodasLasPruebas().stream()
                .map(basica -> {
                    PruebaCatalogoDTO meta = metadatosCatalogo.get(basica.idPrueba());
                    return meta != null ? meta : desdeDiagnostica(basica);
                })
                .filter(PruebaCatalogoDTO::isActiva)
                .toList();
    }

    @Override
    public PruebaCatalogoDTO guardarTipoPrueba(PruebaCatalogoDTO prueba) {
        Objects.requireNonNull(prueba, "La prueba del catalogo no puede ser nula");
        if (prueba.getId() == null || prueba.getId().isBlank()) {
            throw new IllegalArgumentException("El identificador de la prueba de catalogo es obligatorio");
        }
        ModalidadPrueba modalidad = prueba.getModalidad() != null ? prueba.getModalidad() : ModalidadPrueba.RX;
        PruebaDiagnosticaDTO dtoBase = new PruebaDiagnosticaDTO(
                prueba.getId(),
                prueba.getNombre() != null ? prueba.getNombre() : prueba.getId(),
                modalidad.name(),
                prueba.getDuracionEstimadaMinutos(),
                prueba.isRequiereContraste());
        catalogoDelegate.registrarPrueba(dtoBase);

        PruebaCatalogoDTO almacenada = new PruebaCatalogoDTO(
                prueba.getId(),
                prueba.getCodigo() != null ? prueba.getCodigo() : prueba.getId(),
                dtoBase.nombre(),
                modalidad,
                prueba.getDuracionEstimadaMinutos(),
                prueba.isRequiereContraste(),
                prueba.isRequiereConsentimientoInformado(),
                prueba.getInstruccionesPreparacion(),
                prueba.isAdmiteSeguimientoPeriodico(),
                prueba.isActiva());
        metadatosCatalogo.put(almacenada.getId(), almacenada);
        return almacenada;
    }

    @Override
    public boolean desactivarTipoPrueba(String tipoPruebaId) {
        PruebaCatalogoDTO actual = obtenerTipoPrueba(tipoPruebaId);
        if (actual != null) {
            actual.setActiva(false);
            metadatosCatalogo.put(actual.getId(), actual);
        }
        return catalogoDelegate.eliminarPrueba(tipoPruebaId);
    }

    private static PruebaCatalogoDTO desdeDiagnostica(PruebaDiagnosticaDTO basica) {
        ModalidadPrueba modalidad;
        try {
            modalidad = ModalidadPrueba.valueOf(basica.modalidad().trim().toUpperCase());
        } catch (Exception e) {
            modalidad = ModalidadPrueba.RX;
        }
        return new PruebaCatalogoDTO(
                basica.idPrueba(),
                basica.idPrueba(),
                basica.nombre(),
                modalidad,
                basica.duracionMinutos(),
                basica.requiereContraste(),
                basica.requiereContraste() || modalidad == ModalidadPrueba.RM,
                basica.requiereContraste() ? "Ayuno previo de 4h" : "Sin preparacion especial",
                true,
                true);
    }
}
