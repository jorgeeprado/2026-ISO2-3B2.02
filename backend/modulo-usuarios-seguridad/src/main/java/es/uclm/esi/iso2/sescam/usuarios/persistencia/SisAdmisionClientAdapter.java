package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.PacienteDTO;
import es.uclm.esi.iso2.sescam.common.ports.ISisAdmisionClient;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador simulado hacia el Sistema de Gestión de Pacientes y Admisión (SisAdmision / HIS)
 * mediante mensajería simulada HL7 ADT / FHIR. Implementa {@link ISisAdmisionClient} (RNF-03 / RNF-09).
 */
public class SisAdmisionClientAdapter extends AbstractSistemaExternoAdapter implements ISisAdmisionClient {

    public static final String HEALTH_CHECK_CIP = "HEALTH_CHECK_CIP";

    private final Map<String, PacienteDTO> censoMaestro = new ConcurrentHashMap<>();

    public SisAdmisionClientAdapter() {
        this(null);
    }

    public SisAdmisionClientAdapter(IConfiguracionIntegracionRepository configuracionRepository) {
        super("ADMISION", configuracionRepository);
        precargarCensoBase();
    }

    private void precargarCensoBase() {
        censoMaestro.put(HEALTH_CHECK_CIP, new PacienteDTO(
                "PROBE-ADM", HEALTH_CHECK_CIP, "00000000T", "Sonda", "Admision",
                LocalDate.of(1990, 1, 1), "600000000", "admision-probe@sescam.es", true));
        censoMaestro.put("CIP123456", new PacienteDTO(
                "PAC-001", "CIP123456", "12345678Z", "María", "López García",
                LocalDate.of(1985, 4, 15), "611223344", "maria.lopez@sescam.es", true));
    }

    public void registrarPacienteEnCenso(PacienteDTO paciente) {
        if (paciente == null || paciente.getCip() == null || paciente.getCip().isBlank()) {
            throw new IllegalArgumentException("El paciente y su CIP son obligatorios en el censo de Admisión");
        }
        censoMaestro.put(paciente.getCip().trim().toUpperCase(Locale.ROOT), paciente);
    }

    @Override
    public PacienteDTO sincronizarCensoPaciente(String cip) {
        verificarConectividadSimulada();
        if (cip == null || cip.isBlank()) {
            return null;
        }
        return censoMaestro.get(cip.trim().toUpperCase(Locale.ROOT));
    }
}
