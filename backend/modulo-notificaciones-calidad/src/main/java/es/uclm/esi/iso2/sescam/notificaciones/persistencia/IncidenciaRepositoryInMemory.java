package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Adaptador en memoria y seguro para concurrencia, para pruebas aisladas (D-010). */
public class IncidenciaRepositoryInMemory implements IIncidenciaRepository {

    private final ConcurrentMap<String, Incidencia> incidencias = new ConcurrentHashMap<>();

    @Override
    public Incidencia guardar(Incidencia incidencia) {
        Objects.requireNonNull(incidencia, "La incidencia no puede ser nula");
        // Incidencia es inmutable y copia el DTO al leerlo, así que puede almacenarse directamente.
        incidencias.put(incidencia.getId(), incidencia);
        return incidencia;
    }

    @Override
    public List<Incidencia> buscarPorPaciente(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El id del paciente es obligatorio");
        }
        return incidencias.values().stream()
                .filter(incidencia -> pacienteId.equals(incidencia.getDto().getPacienteId()))
                .sorted(Comparator.comparing(incidencia -> incidencia.getDto().getFechaRegistro()))
                .toList();
    }

    @Override
    public void limpiar() {
        incidencias.clear();
    }
}
