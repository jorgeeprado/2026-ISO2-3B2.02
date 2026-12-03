package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.ConfiguracionSistemaExternoDTO;
import java.util.Objects;
import java.util.Optional;

/**
 * Clase base abstracta para los adaptadores simulados hacia sistemas hospitalarios externos (Patrón Adapter).
 * Centraliza la validación de configuración activa en repositorio y la simulación controlada de fallos
 * o latencia de red para pruebas aisladas sin dependencias externas (RNF-09 / RNF-10).
 */
public abstract class AbstractSistemaExternoAdapter {

    private final String sistemaClave;
    private final IConfiguracionIntegracionRepository configuracionRepository;
    private volatile boolean simularIndisponible;
    private volatile boolean simularTimeout;
    private volatile long latenciaSimuladaMs;

    protected AbstractSistemaExternoAdapter(String sistemaClave,
                                            IConfiguracionIntegracionRepository configuracionRepository) {
        this.sistemaClave = Objects.requireNonNull(sistemaClave, "La clave del sistema externo es obligatoria");
        this.configuracionRepository = configuracionRepository;
    }

    /**
     * Ejecuta las comprobaciones previas de configuración habilitada, simulación de indisponibilidad,
     * timeout y retardo controlado antes de resolver la invocación al sistema externo simulado.
     */
    protected void verificarConectividadSimulada() {
        if (configuracionRepository != null) {
            Optional<ConfiguracionSistemaExternoDTO> cfgOpt =
                    configuracionRepository.buscarConfiguracionPorSistema(sistemaClave);
            if (cfgOpt.isPresent()) {
                ConfiguracionSistemaExternoDTO cfg = cfgOpt.get();
                if (!cfg.isHabilitado()) {
                    throw new IllegalStateException("El conector " + sistemaClave + " está deshabilitado");
                }
                if (cfg.getEndpointUrl() == null || cfg.getEndpointUrl().isBlank()) {
                    throw new IllegalStateException("No existe endpoint configurado para " + sistemaClave);
                }
            }
        }

        if (simularIndisponible) {
            throw new IllegalStateException("El sistema externo " + sistemaClave + " no se encuentra disponible");
        }
        if (simularTimeout) {
            throw new IllegalStateException("Timeout al esperar respuesta de " + sistemaClave);
        }
        if (latenciaSimuladaMs > 0) {
            try {
                Thread.sleep(latenciaSimuladaMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Comunicación interrumpida con " + sistemaClave, ex);
            }
        }
    }

    public String getSistemaClave() {
        return sistemaClave;
    }

    public boolean isSimularIndisponible() {
        return simularIndisponible;
    }

    public void setSimularIndisponible(boolean simularIndisponible) {
        this.simularIndisponible = simularIndisponible;
    }

    public boolean isSimularTimeout() {
        return simularTimeout;
    }

    public void setSimularTimeout(boolean simularTimeout) {
        this.simularTimeout = simularTimeout;
    }

    public long getLatenciaSimuladaMs() {
        return latenciaSimuladaMs;
    }

    public void setLatenciaSimuladaMs(long latenciaSimuladaMs) {
        if (latenciaSimuladaMs < 0) {
            throw new IllegalArgumentException("La latencia simulada no puede ser negativa");
        }
        this.latenciaSimuladaMs = latenciaSimuladaMs;
    }
}
