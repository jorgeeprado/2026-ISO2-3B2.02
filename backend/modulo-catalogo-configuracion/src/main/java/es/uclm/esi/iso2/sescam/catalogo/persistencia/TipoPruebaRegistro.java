package es.uclm.esi.iso2.sescam.catalogo.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;

/**
 * Tipo de prueba tal como se guarda en el catálogo (CU-17).
 * Es inmutable para que un DTO devuelto no pueda modificar el catálogo.
 */
public record TipoPruebaRegistro(String id,
                                 String codigo,
                                 String nombre,
                                 ModalidadPrueba modalidad,
                                 int duracionEstimadaMinutos,
                                 boolean requiereContraste,
                                 boolean requiereConsentimientoInformado,
                                 String instruccionesPreparacion,
                                 boolean admiteSeguimientoPeriodico,
                                 boolean activa) {

    /** Crea un registro copiando los valores del DTO. */
    public static TipoPruebaRegistro desde(PruebaCatalogoDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El tipo de prueba no puede ser nulo");
        }
        return new TipoPruebaRegistro(dto.getId(), dto.getCodigo(), dto.getNombre(), dto.getModalidad(),
                dto.getDuracionEstimadaMinutos(), dto.isRequiereContraste(),
                dto.isRequiereConsentimientoInformado(), dto.getInstruccionesPreparacion(),
                dto.isAdmiteSeguimientoPeriodico(), dto.isActiva());
    }

    /** Devuelve un DTO nuevo con los valores del registro. */
    public PruebaCatalogoDTO aDto() {
        return new PruebaCatalogoDTO(id, codigo, nombre, modalidad, duracionEstimadaMinutos, requiereContraste,
                requiereConsentimientoInformado, instruccionesPreparacion, admiteSeguimientoPeriodico, activa);
    }

    /** Devuelve una copia del registro dada de baja. */
    public TipoPruebaRegistro desactivado() {
        return new TipoPruebaRegistro(id, codigo, nombre, modalidad, duracionEstimadaMinutos, requiereContraste,
                requiereConsentimientoInformado, instruccionesPreparacion, admiteSeguimientoPeriodico, false);
    }
}
