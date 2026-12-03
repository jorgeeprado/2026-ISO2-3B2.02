package es.uclm.esi.iso2.sescam.common.interfaces;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de servicios del Módulo 3 (modulo-realizacion-informes-dicom).
 * Responsable: Jorge Prado Novillo.
 * Casos de uso: CU-03, CU-09, CU-10, CU-22.
 */
public interface IRealizacionInformesService {

    /**
     * Consulta el historial longitudinal de pruebas e informes validados de un paciente (CU-03 / RF-03).
     */
    List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId);

    /**
     * Consulta el historial longitudinal de pruebas e informes validados verificando identidad y rol RBAC (CU-03 / RN-05 / RNF-05).
     */
    default List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId, String usuarioSolicitanteId) {
        return consultarHistorialPruebas(pacienteId);
    }

    /**
     * Registra un borrador de informe clínico asociado a una prueba (CU-09 / RF-09).
     */
    InformeRadiologicoDTO crearInforme(InformeRadiologicoDTO informe);

    /**
     * Consulta un informe radiológico por su identificador único.
     */
    InformeRadiologicoDTO consultarInforme(String informeId);

    /**
     * Valida y firma digitalmente un informe radiológico (CU-09 / RF-09).
     * Si contiene un hallazgo crítico inesperado, disparará alerta prioritaria (CU-24).
     */
    InformeRadiologicoDTO firmarInformeDigitalmente(String informeId, String medicoRadiologoId, String firmaDigitalHash);

    /**
     * Recupera la serie de imágenes DICOM desde el PACS para el visor clínico con auditoría de acceso (CU-09 / RNF-02 / RN-07).
     */
    default byte[] cargarSerieDicomVisor(String studyInstanceUID, String usuarioId, String pacienteId) {
        throw new UnsupportedOperationException("El visor DICOM no está soportado por esta implementación");
    }

    /**
     * Registra la realización efectiva de una prueba diagnóstica (CU-10 / RF-10).
     * Requiere verificación previa del consentimiento informado según RN-04 / CU-22.
     */
    RegistroRealizacionDTO registrarRealizacionPrueba(RegistroRealizacionDTO registro);

    /**
     * Registra la realización efectiva indicando contexto de paciente, tipo de prueba y modalidad RM (CU-10 / RN-04).
     */
    default RegistroRealizacionDTO registrarRealizacionPrueba(RegistroRealizacionDTO registro,
                                                              String pacienteId,
                                                              String tipoPruebaId,
                                                              boolean esResonanciaMagnetica) {
        return registrarRealizacionPrueba(registro);
    }

    /**
     * Consulta el registro de realización asociado a una cita médica (CU-10).
     */
    default Optional<RegistroRealizacionDTO> consultarRegistroPorCita(String citaId) {
        return Optional.empty();
    }

    /**
     * Consulta el registro de realización asociado a un StudyInstanceUID de PACS (CU-10).
     */
    default Optional<RegistroRealizacionDTO> consultarRegistroPorStudyInstanceUID(String studyInstanceUID) {
        return Optional.empty();
    }

    /**
     * Recoge la firma digital del consentimiento informado y el checklist de seguridad (CU-22 / RF-22 / RN-04).
     */
    ConsentimientoDTO firmarConsentimientoInformado(ConsentimientoDTO consentimiento);

    /**
     * Verifica si un paciente cuenta con consentimiento y seguridad validados para una prueba (RN-04).
     */
    boolean validarConsentimientoPrevio(String pacienteId, String tipoPruebaId);
}

