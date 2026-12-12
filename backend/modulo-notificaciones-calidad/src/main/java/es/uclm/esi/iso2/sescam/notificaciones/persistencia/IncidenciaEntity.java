package es.uclm.esi.iso2.sescam.notificaciones.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.Incidencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidencias_encuestas", indexes = {
        @Index(name = "idx_incidencia_paciente_fecha", columnList = "paciente_id, fecha_registro")
})
public class IncidenciaEntity {

    @Id
    private String id;

    @Column(name = "paciente_id", nullable = false)
    private String pacienteId;

    @Column(name = "cita_id")
    private String citaId;

    /** Nulo en las encuestas de satisfacción. */
    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private TipoIncidencia tipo;

    @Column(length = 2000)
    private String descripcion;

    /** Nulo en las incidencias. */
    @Column(name = "puntuacion_satisfaccion")
    private Integer puntuacionSatisfaccion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "registrada_por")
    private String registradaPor;

    protected IncidenciaEntity() {}

    static IncidenciaEntity desde(Incidencia incidencia) {
        IncidenciaDTO dto = incidencia.getDto();
        IncidenciaEntity entity = new IncidenciaEntity();
        entity.id = dto.getId();
        entity.pacienteId = dto.getPacienteId();
        entity.citaId = dto.getCitaId();
        entity.tipo = dto.getTipo();
        entity.descripcion = dto.getDescripcion();
        entity.puntuacionSatisfaccion = dto.getPuntuacionSatisfaccion();
        entity.fechaRegistro = dto.getFechaRegistro();
        entity.registradaPor = incidencia.getRegistradaPor();
        return entity;
    }

    Incidencia aDominio() {
        return new Incidencia(
                new IncidenciaDTO(
                        id, pacienteId, citaId, tipo, descripcion, puntuacionSatisfaccion, fechaRegistro),
                registradaPor);
    }
}
