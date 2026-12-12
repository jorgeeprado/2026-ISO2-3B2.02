package es.uclm.esi.iso2.sescam.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO que encapsula los parámetros de configuración de conexión hacia un sistema
 * hospitalario externo (SSO Corporativo, Admisión/HIS, RIS/PACS o HCE) para CU-20 / RF-20.
 */
public class ConfiguracionSistemaExternoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String sistema;
    private String endpointUrl;
    private String protocolo;
    private String identificadorCliente;
    private String credencial;
    private int timeoutMs;
    private boolean habilitado;
    private LocalDateTime ultimaActualizacion;

    public ConfiguracionSistemaExternoDTO() {
    }

    public ConfiguracionSistemaExternoDTO(String id, String sistema, String endpointUrl, String protocolo,
                                          String identificadorCliente, String credencial, int timeoutMs,
                                          boolean habilitado, LocalDateTime ultimaActualizacion) {
        this.id = id;
        this.sistema = sistema;
        this.endpointUrl = endpointUrl;
        this.protocolo = protocolo;
        this.identificadorCliente = identificadorCliente;
        this.credencial = credencial;
        this.timeoutMs = timeoutMs;
        this.habilitado = habilitado;
        this.ultimaActualizacion = ultimaActualizacion;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        this.sistema = sistema;
    }

    public String getEndpointUrl() {
        return endpointUrl;
    }

    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
    }

    public String getIdentificadorCliente() {
        return identificadorCliente;
    }

    public void setIdentificadorCliente(String identificadorCliente) {
        this.identificadorCliente = identificadorCliente;
    }

    public String getCredencial() {
        return credencial;
    }

    public void setCredencial(String credencial) {
        this.credencial = credencial;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }

    public LocalDateTime getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }
}
