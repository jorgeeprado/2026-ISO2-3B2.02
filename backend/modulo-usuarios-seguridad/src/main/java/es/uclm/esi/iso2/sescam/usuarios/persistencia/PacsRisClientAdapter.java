package es.uclm.esi.iso2.sescam.usuarios.persistencia;

import es.uclm.esi.iso2.sescam.common.ports.IPacsClient;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador simulado hacia la plataforma RIS/PACS (DICOM 3.0 / WADO-RS / QIDO-RS).
 * Implementa {@link IPacsClient} para comprobaciones de salud e interoperabilidad (RNF-03 / RNF-09).
 */
public class PacsRisClientAdapter extends AbstractSistemaExternoAdapter implements IPacsClient {

    public static final String HEALTH_CHECK_UID = "1.2.840.HEALTH.CHECK";

    private final Set<String> estudiosRegistrados = ConcurrentHashMap.newKeySet();

    public PacsRisClientAdapter() {
        this(null);
    }

    public PacsRisClientAdapter(IConfiguracionIntegracionRepository configuracionRepository) {
        super("PACS", configuracionRepository);
        estudiosRegistrados.add(HEALTH_CHECK_UID);
    }

    public void registrarEstudioDicom(String studyInstanceUID) {
        if (studyInstanceUID == null || studyInstanceUID.isBlank()) {
            throw new IllegalArgumentException("El StudyInstanceUID es obligatorio");
        }
        estudiosRegistrados.add(studyInstanceUID.trim());
    }

    @Override
    public boolean validarEstudioDicom(String studyInstanceUID) {
        verificarConectividadSimulada();
        if (studyInstanceUID == null || studyInstanceUID.isBlank()) {
            return false;
        }
        return estudiosRegistrados.contains(studyInstanceUID.trim());
    }

    @Override
    public byte[] recuperarSerieDicom(String studyInstanceUID) {
        verificarConectividadSimulada();
        if (!validarEstudioDicom(studyInstanceUID)) {
            throw new IllegalArgumentException("Estudio DICOM no encontrado en PACS: " + studyInstanceUID);
        }
        return ("DICOM-SERIES-" + studyInstanceUID.trim()).getBytes(StandardCharsets.UTF_8);
    }
}
