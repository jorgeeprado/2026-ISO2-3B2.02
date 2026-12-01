package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import java.util.List;

/** Abstracción de persistencia de incidencias y encuestas (CU-04), en términos del dominio. */
public interface IIncidenciaRepository {

    Incidencia guardar(Incidencia incidencia);

    /** Devuelve las incidencias y encuestas del paciente, de la más antigua a la más reciente. */
    List<Incidencia> buscarPorPaciente(String pacienteId);

    void limpiar();
}
