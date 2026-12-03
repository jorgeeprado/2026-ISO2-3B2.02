package es.uclm.esi.iso2.sescam.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO que representa el estado de conectividad, latencia y cumplimiento de SLA
 * de un sistema hospitalario externo integrado con el SESCAM (CU-20 / RF-20 / RNF-04).
 */
public class EstadoIntegracionDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sistema;
    private boolean disponible;
    private String estado;
    private long latenciaMs;
    private boolean cumpleSla;
    private String mensajeDetalle;
    private LocalDateTime fechaComprobacion;

    public EstadoIntegracionDTO() {
    }

    public EstadoIntegracionDTO(String sistema, boolean disponible, String estado, long latenciaMs,
                                boolean cumpleSla, String mensajeDetalle, LocalDateTime fechaComprobacion) {
        this.sistema = sistema;
        this.disponible = disponible;
        this.estado = estado;
        this.latenciaMs = latenciaMs;
        this.cumpleSla = cumpleSla;
        this.mensajeDetalle = mensajeDetalle;
        this.fechaComprobacion = fechaComprobacion;
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        this.sistema = sistema;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getLatenciaMs() {
        return latenciaMs;
    }

    public void setLatenciaMs(long latenciaMs) {
        this.latenciaMs = latenciaMs;
    }

    public boolean isCumpleSla() {
        return cumpleSla;
    }

    public void setCumpleSla(boolean cumpleSla) {
        this.cumpleSla = cumpleSla;
    }

    public String getMensajeDetalle() {
        return mensajeDetalle;
    }

    public void setMensajeDetalle(String mensajeDetalle) {
        this.mensajeDetalle = mensajeDetalle;
    }

    public LocalDateTime getFechaComprobacion() {
        return fechaComprobacion;
    }

    public void setFechaComprobacion(LocalDateTime fechaComprobacion) {
        this.fechaComprobacion = fechaComprobacion;
    }
}
