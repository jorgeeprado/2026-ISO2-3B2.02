package es.uclm.esi.iso2.sescam.informes.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;

import java.util.List;
import java.util.Objects;

/**
 * Controlador de presentación para la elaboración, firma digital de informes radiológicos,
 * carga de estudios en el visor DICOM (CU-09) y consulta del historial longitudinal (CU-03).
 * Depende exclusivamente de la interfaz {@link IRealizacionInformesService} (RNF-09).
 */
public class InformesDicomController {

    private final IRealizacionInformesService realizacionInformesService;

    public InformesDicomController(IRealizacionInformesService realizacionInformesService) {
        this.realizacionInformesService = Objects.requireNonNull(
                realizacionInformesService, "El servicio de realización e informes no puede ser nulo");
    }

    public InformeRadiologicoDTO crearBorradorInforme(InformeRadiologicoDTO informe) {
        return realizacionInformesService.crearInforme(informe);
    }

    public InformeRadiologicoDTO consultarInforme(String informeId) {
        return realizacionInformesService.consultarInforme(informeId);
    }

    public InformeRadiologicoDTO firmarInforme(String informeId, String medicoRadiologoId, String firmaDigitalHash) {
        return realizacionInformesService.firmarInformeDigitalmente(informeId, medicoRadiologoId, firmaDigitalHash);
    }

    public byte[] cargarEstudioEnVisorDicom(String studyInstanceUID, String usuarioId, String pacienteId) {
        return realizacionInformesService.cargarSerieDicomVisor(studyInstanceUID, usuarioId, pacienteId);
    }

    public List<InformeRadiologicoDTO> consultarHistorialPaciente(String pacienteId) {
        return realizacionInformesService.consultarHistorialPruebas(pacienteId);
    }

    public List<InformeRadiologicoDTO> consultarHistorialPacientePorUsuario(String pacienteId, String usuarioSolicitanteId) {
        return realizacionInformesService.consultarHistorialPruebas(pacienteId, usuarioSolicitanteId);
    }
}
