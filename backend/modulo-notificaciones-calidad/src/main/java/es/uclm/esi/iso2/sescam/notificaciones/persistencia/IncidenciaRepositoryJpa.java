package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import java.util.List;
import java.util.Objects;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador Spring Data JPA de incidencias y encuestas (D-010). */
@Repository
@Primary
public class IncidenciaRepositoryJpa implements IIncidenciaRepository {

    private final IncidenciaJpaRepository repository;

    public IncidenciaRepositoryJpa(IncidenciaJpaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "El repositorio JPA no puede ser nulo");
    }

    @Override
    @Transactional
    public Incidencia guardar(Incidencia incidencia) {
        Objects.requireNonNull(incidencia, "La incidencia no puede ser nula");
        return repository.save(IncidenciaEntity.desde(incidencia)).aDominio();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidencia> buscarPorPaciente(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El id del paciente es obligatorio");
        }
        return repository.findByPacienteIdOrderByFechaRegistroAsc(pacienteId).stream()
                .map(IncidenciaEntity::aDominio)
                .toList();
    }

    @Override
    @Transactional
    public void limpiar() {
        repository.deleteAll();
    }
}
