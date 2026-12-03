package es.uclm.esi.iso2.sescam.informes.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria thread-safe del repositorio de informes radiológicos (CU-09).
 * Realiza copias defensivas para evitar mutaciones externas no controladas sobre el almacén.
 */
public class InformeRadiologicoRepositoryInMemory implements IInformeRadiologicoRepository {

    private final Map<String, InformeRadiologicoDTO> storage = new ConcurrentHashMap<>();

    @Override
    public InformeRadiologicoDTO guardar(InformeRadiologicoDTO informe) {
        if (informe == null) {
            throw new IllegalArgumentException("El informe radiológico no puede ser nulo");
        }
        if (informe.getId() == null || informe.getId().isBlank()) {
            throw new IllegalArgumentException("El identificador del informe radiológico es obligatorio");
        }
        InformeRadiologicoDTO copia = copiar(informe);
        storage.put(copia.getId(), copia);
        return copiar(copia);
    }

    @Override
    public Optional<InformeRadiologicoDTO> buscarPorId(String informeId) {
        if (informeId == null || informeId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(informeId)).map(InformeRadiologicoRepositoryInMemory::copiar);
    }

    @Override
    public List<InformeRadiologicoDTO> buscarPorPacienteId(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            return List.of();
        }
        return storage.values().stream()
                .filter(inf -> pacienteId.equals(inf.getPacienteId()))
                .map(InformeRadiologicoRepositoryInMemory::copiar)
                .toList();
    }

    @Override
    public List<InformeRadiologicoDTO> buscarPorCitaId(String citaId) {
        if (citaId == null || citaId.isBlank()) {
            return List.of();
        }
        return storage.values().stream()
                .filter(inf -> citaId.equals(inf.getCitaId()))
                .map(InformeRadiologicoRepositoryInMemory::copiar)
                .toList();
    }

    @Override
    public List<InformeRadiologicoDTO> listarTodos() {
        return storage.values().stream()
                .map(InformeRadiologicoRepositoryInMemory::copiar)
                .toList();
    }

    @Override
    public void limpiar() {
        storage.clear();
    }

    private static InformeRadiologicoDTO copiar(InformeRadiologicoDTO src) {
        return new InformeRadiologicoDTO(
                src.getId(),
                src.getCitaId(),
                src.getPacienteId(),
                src.getMedicoPrescriptorId(),
                src.getMedicoRadiologoId(),
                src.getStudyInstanceUID(),
                src.getFechaCreacion(),
                src.getFechaFirma(),
                src.getHallazgos(),
                src.getConclusionDiagnostica(),
                src.isHallazgoCritico(),
                src.getEstado(),
                src.getFirmaDigitalHash()
        );
    }
}
