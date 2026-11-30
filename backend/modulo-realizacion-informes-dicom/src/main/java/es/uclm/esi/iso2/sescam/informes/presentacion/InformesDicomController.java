package es.uclm.esi.iso2.sescam.informes.presentacion;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;
import es.uclm.esi.iso2.sescam.informes.dominio.InformeClinicoServiceImpl;

import java.util.Objects;

/**
 * Controlador de presentación para la elaboración, firma digital de informes radiológicos
 * y carga de estudios en el visor DICOM (CU-09).
 */
public class InformesDicomController {

    private final IRealizacionInformesService realizacionInformesService;
    private final InformeClinicoServiceImpl informeClinicoService;

    public InformesDicomController(IRealizacionInformesService realizacionInformesService,
                                   InformeClinicoServiceImpl informeClinicoService) {
        this.realizacionInformesService = Objects.requireNonNull(
                realizacionInformesService, "El servicio de realización e informes no puede ser nulo");
        this.informeClinicoService = Objects.requireNonNull(
                informeClinicoService, "El servicio de informes clínicos no puede ser nulo");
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
        return informeClinicoService.cargarSerieDicomVisor(studyInstanceUID, usuarioId, pacienteId);
    }
}
