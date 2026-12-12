package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.ports.IHceClient;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador simulado hacia la Historia Clínica Electrónica (HCE) del SESCAM
 * conforme a HL7 v2.x / FHIR R4. Implementa {@link IHceClient} (RNF-03 / RNF-09).
 */
public class HceClientAdapter extends AbstractSistemaExternoAdapter implements IHceClient {

    public static final String HEALTH_CHECK_CIP = "HEALTH_CHECK_CIP";

    private final Map<String, String> antecedentesPorCip = new ConcurrentHashMap<>();

    public HceClientAdapter() {
        this(null);
    }

    public HceClientAdapter(IConfiguracionIntegracionRepository configuracionRepository) {
        super("HCE", configuracionRepository);
        antecedentesPorCip.put(HEALTH_CHECK_CIP, "HCE_OPERATIVA");
    }

    public void registrarAntecedentes(String cipPaciente, String resumenClinico) {
        if (cipPaciente == null || cipPaciente.isBlank() || resumenClinico == null) {
            throw new IllegalArgumentException("El CIP y el resumen de antecedentes son obligatorios");
        }
        antecedentesPorCip.put(cipPaciente.trim(), resumenClinico);
    }

    @Override
    public boolean publicarInformeEnHce(InformeRadiologicoDTO informe) {
        verificarConectividadSimulada();
        return informe != null && informe.getId() != null && !informe.getId().isBlank();
    }

    @Override
    public String consultarAntecedentesAlergiasHce(String cipPaciente) {
        verificarConectividadSimulada();
        if (cipPaciente == null || cipPaciente.isBlank()) {
            return null;
        }
        return antecedentesPorCip.getOrDefault(cipPaciente.trim(), "SIN_ANTECEDENTES_REGISTRADOS");
    }
}
