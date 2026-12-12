package es.uclm.esi.iso2.sescam.informes.dominio;

import es.uclm.esi.iso2.sescam.common.dto.ConsentimientoDTO;
import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;
import es.uclm.esi.iso2.sescam.common.dto.RegistroRealizacionDTO;
import es.uclm.esi.iso2.sescam.common.interfaces.IRealizacionInformesService;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación principal del contrato IRealizacionInformesService para el Módulo 3.
 * Evoluciona de forma incremental según el Proceso Unificado de Desarrollo (PUD):
 * - Iteración 11 (v0.4.0): CU-22 (Consentimiento informado y checklist de seguridad).
 * - Iteración 12 (v0.4.0): CU-10 (Realización de prueba, incidencias e integración PACS).
 * - Iteración 15 (v0.4.0): CU-09 (Informes clínicos, visor DICOM, auditoría y alerta CU-24).
 * - Iteración 16 (v0.4.0): CU-03 (Historial longitudinal).
 */
public class RealizacionInformesService implements IRealizacionInformesService {

    private final ConsentimientoService consentimientoService;
    private final RealizacionPruebasServiceImpl realizacionPruebasService;
    private final InformeClinicoServiceImpl informeClinicoService;

    public RealizacionInformesService(ConsentimientoService consentimientoService) {
        this(consentimientoService, null, null);
    }

    public RealizacionInformesService(ConsentimientoService consentimientoService,
                                      RealizacionPruebasServiceImpl realizacionPruebasService) {
        this(consentimientoService, realizacionPruebasService, null);
    }

    public RealizacionInformesService(ConsentimientoService consentimientoService,
                                      RealizacionPruebasServiceImpl realizacionPruebasService,
                                      InformeClinicoServiceImpl informeClinicoService) {
        this.consentimientoService = Objects.requireNonNull(consentimientoService, "El servicio de consentimiento no puede ser nulo");
        this.realizacionPruebasService = realizacionPruebasService;
        this.informeClinicoService = informeClinicoService;
    }

    @Override
    public ConsentimientoDTO firmarConsentimientoInformado(ConsentimientoDTO consentimiento) {
        return consentimientoService.firmarConsentimiento(consentimiento);
    }

    @Override
    public boolean validarConsentimientoPrevio(String pacienteId, String tipoPruebaId) {
        return consentimientoService.validarConsentimientoPrevio(pacienteId, tipoPruebaId);
    }

    @Override
    public RegistroRealizacionDTO registrarRealizacionPrueba(RegistroRealizacionDTO registro) {
        return exigirServicioRealizacion().registrarRealizacionPrueba(registro);
    }

    @Override
    public RegistroRealizacionDTO registrarRealizacionPrueba(RegistroRealizacionDTO registro,
                                                              String pacienteId,
                                                              String tipoPruebaId,
                                                              boolean esResonanciaMagnetica) {
        return exigirServicioRealizacion().registrarRealizacion(registro, pacienteId, tipoPruebaId, esResonanciaMagnetica);
    }

    @Override
    public Optional<RegistroRealizacionDTO> consultarRegistroPorCita(String citaId) {
        return exigirServicioRealizacion().consultarPorCitaId(citaId);
    }

    @Override
    public Optional<RegistroRealizacionDTO> consultarRegistroPorStudyInstanceUID(String studyInstanceUID) {
        return exigirServicioRealizacion().consultarPorStudyInstanceUID(studyInstanceUID);
    }

    @Override
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId) {
        return exigirServicioInformes().consultarHistorialPruebas(pacienteId);
    }

    @Override
    public List<InformeRadiologicoDTO> consultarHistorialPruebas(String pacienteId, String usuarioSolicitanteId) {
        return exigirServicioInformes().consultarHistorialPruebas(pacienteId, usuarioSolicitanteId);
    }

    @Override
    public InformeRadiologicoDTO crearInforme(InformeRadiologicoDTO informe) {
        return exigirServicioInformes().crearInforme(informe);
    }

    @Override
    public InformeRadiologicoDTO consultarInforme(String informeId) {
        return exigirServicioInformes().consultarInforme(informeId);
    }

    @Override
    public InformeRadiologicoDTO firmarInformeDigitalmente(String informeId, String medicoRadiologoId, String firmaDigitalHash) {
        return exigirServicioInformes().firmarInformeDigitalmente(informeId, medicoRadiologoId, firmaDigitalHash);
    }

    @Override
    public byte[] cargarSerieDicomVisor(String studyInstanceUID, String usuarioId, String pacienteId) {
        return exigirServicioInformes().cargarSerieDicomVisor(studyInstanceUID, usuarioId, pacienteId);
    }

    private RealizacionPruebasServiceImpl exigirServicioRealizacion() {
        if (realizacionPruebasService == null) {
            throw new UnsupportedOperationException("El servicio de realización de pruebas no ha sido inyectado");
        }
        return realizacionPruebasService;
    }

    private InformeClinicoServiceImpl exigirServicioInformes() {
        if (informeClinicoService == null) {
            throw new UnsupportedOperationException("El servicio de informes clínicos no ha sido inyectado");
        }
        return informeClinicoService;
    }
}
