package es.uclm.esi.iso2.sescam.informes.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación en memoria del repositorio de consentimientos informados (simulación DAO).
 * Mantiene orden cronológico de inserción/actualización de forma segura entre hilos para que
 * prevalezca siempre la última firma registrada para un paciente y tipo de prueba (CU-22 / RN-04).
 */
public class ConsentimientoRepositoryInMemory implements IConsentimientoRepository {

    private final Map<String, ConsentimientoDTO> storage = new LinkedHashMap<>();

    @Override
    public ConsentimientoDTO guardar(ConsentimientoDTO consentimiento) {
        if (consentimiento == null) {
            throw new IllegalArgumentException("El consentimiento no puede ser nulo");
        }
        if (consentimiento.getId() == null || consentimiento.getId().isBlank()) {
            throw new IllegalArgumentException("El identificador del consentimiento es obligatorio");
        }
        ConsentimientoDTO copia = copiar(consentimiento);
        synchronized (storage) {
            storage.remove(copia.getId());
            storage.put(copia.getId(), copia);
        }
        return copiar(copia);
    }

    @Override
    public Optional<ConsentimientoDTO> buscarPorId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        synchronized (storage) {
            return Optional.ofNullable(storage.get(id)).map(ConsentimientoRepositoryInMemory::copiar);
        }
    }

    @Override
    public Optional<ConsentimientoDTO> buscarPorPacienteYPrueba(String pacienteId, String tipoPruebaId) {
        if (pacienteId == null || tipoPruebaId == null) {
            return Optional.empty();
        }
        synchronized (storage) {
            return storage.values().stream()
                    .filter(c -> pacienteId.equals(c.getPacienteId()) && tipoPruebaId.equals(c.getTipoPruebaId()))
                    .reduce((first, second) -> second) // Orden de inserción garantizado por LinkedHashMap
                    .map(ConsentimientoRepositoryInMemory::copiar);
        }
    }

    @Override
    public List<ConsentimientoDTO> listarPorPaciente(String pacienteId) {
        if (pacienteId == null) {
            return List.of();
        }
        synchronized (storage) {
            return storage.values().stream()
                    .filter(c -> pacienteId.equals(c.getPacienteId()))
                    .map(ConsentimientoRepositoryInMemory::copiar)
                    .collect(Collectors.toList());
        }
    }

    @Override
    public boolean existeConsentimientoValido(String pacienteId, String tipoPruebaId) {
        return buscarPorPacienteYPrueba(pacienteId, tipoPruebaId)
                .map(c -> c.isFirmado() && c.isChecklistSeguridadCompletado())
                .orElse(false);
    }

    @Override
    public void limpiar() {
        synchronized (storage) {
            storage.clear();
        }
    }

    private static ConsentimientoDTO copiar(ConsentimientoDTO src) {
        return new ConsentimientoDTO(
                src.getId(),
                src.getPacienteId(),
                src.getTipoPruebaId(),
                src.getFechaFirma(),
                src.isFirmado(),
                src.isChecklistSeguridadCompletado(),
                src.isAlergiaContrasteYodado(),
                src.isPortaMarcapasosOImplanteMetalico(),
                src.getValorFiltradoGlomerular(),
                src.getFirmaDigitalHash()
        );
    }
}

