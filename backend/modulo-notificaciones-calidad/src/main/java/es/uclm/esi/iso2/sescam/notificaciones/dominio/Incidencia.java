package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import java.util.Objects;

/**
 * Incidencia asistencial o encuesta de satisfacción registrada (CU-04 / RF-04).
 *
 * <p>Es inmutable y entrega copias defensivas del DTO. Una encuesta se distingue porque lleva
 * puntuación de satisfacción y no lleva {@link TipoIncidencia} (D-042).</p>
 */
public final class Incidencia {

    private final IncidenciaDTO dto;
    private final String registradaPor;

    /**
     * @param dto datos de la incidencia o encuesta, con identificador ya asignado
     * @param registradaPor usuario que la registró, o {@code null} si llegó por el contrato común,
     *                      que no transporta la identidad del solicitante
     */
    public Incidencia(IncidenciaDTO dto, String registradaPor) {
        Objects.requireNonNull(dto, "La incidencia no puede ser nula");
        Objects.requireNonNull(dto.getId(), "El id de la incidencia no puede ser nulo");
        this.dto = copiar(dto);
        this.registradaPor = registradaPor;
    }

    public IncidenciaDTO getDto() {
        return copiar(dto);
    }

    public String getId() {
        return dto.getId();
    }

    public String getRegistradaPor() {
        return registradaPor;
    }

    public boolean esEncuesta() {
        return dto.getPuntuacionSatisfaccion() != null;
    }

    /** Indica si el registro contiene datos clínicos y, por tanto, exige auditoría (RN-07 / RNF-06). */
    public boolean afectaDatosClinicos() {
        return esTipoClinico(dto.getTipo());
    }

    static boolean esTipoClinico(TipoIncidencia tipo) {
        return tipo == TipoIncidencia.CLINICA || tipo == TipoIncidencia.REACCION_ADVERSA_CONTRASTE;
    }

    private static IncidenciaDTO copiar(IncidenciaDTO origen) {
        return new IncidenciaDTO(
                origen.getId(),
                origen.getPacienteId(),
                origen.getCitaId(),
                origen.getTipo(),
                origen.getDescripcion(),
                origen.getPuntuacionSatisfaccion(),
                origen.getFechaRegistro());
    }
}
