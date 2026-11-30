package es.uclm.esi.iso2.sescam.informes.persistencia;

import es.uclm.esi.iso2.sescam.common.dto.InformeRadiologicoDTO;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia para informes radiológicos diagnósticos (CU-09 / CU-03).
 */
public interface IInformeRadiologicoRepository {

    InformeRadiologicoDTO guardar(InformeRadiologicoDTO informe);

    Optional<InformeRadiologicoDTO> buscarPorId(String informeId);

    List<InformeRadiologicoDTO> buscarPorPacienteId(String pacienteId);

    List<InformeRadiologicoDTO> buscarPorCitaId(String citaId);

    List<InformeRadiologicoDTO> listarTodos();

    void limpiar();
}
