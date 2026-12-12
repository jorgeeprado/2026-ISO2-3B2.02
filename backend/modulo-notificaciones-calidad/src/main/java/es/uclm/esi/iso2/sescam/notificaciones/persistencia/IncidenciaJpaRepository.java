package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidenciaJpaRepository extends JpaRepository<IncidenciaEntity, String> {

    List<IncidenciaEntity> findByPacienteIdOrderByFechaRegistroAsc(String pacienteId);
}
