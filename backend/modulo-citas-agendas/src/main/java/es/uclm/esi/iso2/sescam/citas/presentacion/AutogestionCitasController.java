package es.uclm.esi.iso2.sescam.citas.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.ICitasAgendasService;

import java.util.List;
import java.util.Objects;

/**
 * Controlador de presentación del CU-01 para el Paciente (y Médico por RN-05):
 * consulta de citas propias, confirmación de asistencia y solicitud de cambio o cancelación (RN-02).
 */
public class AutogestionCitasController {

    private final ICitasAgendasService autogestionCitasService;

    public AutogestionCitasController(ICitasAgendasService autogestionCitasService) {
        this.autogestionCitasService = Objects.requireNonNull(autogestionCitasService,
                "El servicio de autogestión de citas no puede ser nulo");
    }

    public CitaDTO consultarCita(String citaId) {
        return autogestionCitasService.consultarCita(citaId);
    }

    public List<CitaDTO> listarCitasPorPaciente(String pacienteId) {
        return autogestionCitasService.listarCitasPorPaciente(pacienteId);
    }

    public boolean confirmarCita(String citaId) {
        return autogestionCitasService.confirmarCita(citaId);
    }

    public CitaDTO solicitarCambioCita(String citaId, String motivoCambio) {
        return autogestionCitasService.solicitarCambioCita(citaId, motivoCambio);
    }

    public boolean solicitarCancelacionCita(String citaId, String motivoCancelacion) {
        return autogestionCitasService.solicitarCancelacionCita(citaId, motivoCancelacion);
    }
}
