package es.uclm.esi.iso2.sescam.catalogo.dominio;

import es.uclm.esi.iso2.sescam.catalogo.persistencia.ITipoPruebaRepository;
import es.uclm.esi.iso2.sescam.catalogo.persistencia.TipoPruebaRegistro;
import es.uclm.esi.iso2.sescam.common.dto.PruebaCatalogoDTO;
import es.uclm.esi.iso2.sescam.common.enums.ModalidadPrueba;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Controlador de dominio del CU-17: alta, modificación, consulta y baja lógica
 * de los tipos de prueba del catálogo de radiodiagnóstico.
 */
public class CatalogoConfiguracionServiceImpl implements ICatalogoConfiguracionService {

    public static final int DURACION_MINIMA_MINUTOS = 1;
    public static final int DURACION_MAXIMA_MINUTOS = 480;

    private final ITipoPruebaRepository repositorio;

    public CatalogoConfiguracionServiceImpl(ITipoPruebaRepository repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio del catálogo no puede ser nulo");
    }

    /** Busca por id y, si no existe, por código. Devuelve también las inactivas, o null si no existe. */
    @Override
    public PruebaCatalogoDTO obtenerTipoPrueba(String tipoPruebaId) {
        validarTexto(tipoPruebaId, "El id o código del tipo de prueba es obligatorio");
        return repositorio.buscarPorId(tipoPruebaId)
                .or(() -> repositorio.buscarPorCodigo(tipoPruebaId))
                .map(TipoPruebaRegistro::aDto)
                .orElse(null);
    }

    @Override
    public List<PruebaCatalogoDTO> listarCatalogoActivo() {
        return repositorio.listarTodos().stream()
                .filter(TipoPruebaRegistro::activa)
                .sorted(Comparator.comparing(TipoPruebaRegistro::codigo))
                .map(TipoPruebaRegistro::aDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // synchronized para que la comprobación del código y el guardado no se intercalen
    @Override
    public synchronized PruebaCatalogoDTO guardarTipoPrueba(PruebaCatalogoDTO prueba) {
        validar(prueba);
        repositorio.buscarPorCodigo(prueba.getCodigo())
                .filter(otra -> !otra.id().equals(prueba.getId()))
                .ifPresent(otra -> {
                    throw new IllegalStateException("El código " + prueba.getCodigo()
                            + " ya lo usa el tipo de prueba " + otra.id());
                });
        return repositorio.guardar(TipoPruebaRegistro.desde(prueba)).aDto();
    }

    @Override
    public synchronized boolean desactivarTipoPrueba(String tipoPruebaId) {
        validarTexto(tipoPruebaId, "El id del tipo de prueba es obligatorio");
        TipoPruebaRegistro registro = repositorio.buscarPorId(tipoPruebaId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el tipo de prueba: " + tipoPruebaId));
        if (!registro.activa()) {
            return false;
        }
        repositorio.guardar(registro.desactivado());
        return true;
    }

    private static void validar(PruebaCatalogoDTO prueba) {
        if (prueba == null) {
            throw new IllegalArgumentException("El tipo de prueba no puede ser nulo");
        }
        validarTexto(prueba.getId(), "El id del tipo de prueba es obligatorio");
        validarTexto(prueba.getCodigo(), "El código del tipo de prueba es obligatorio");
        validarTexto(prueba.getNombre(), "El nombre del tipo de prueba es obligatorio");
        if (prueba.getModalidad() == null) {
            throw new IllegalArgumentException("La modalidad es obligatoria");
        }
        int duracion = prueba.getDuracionEstimadaMinutos();
        if (duracion < DURACION_MINIMA_MINUTOS || duracion > DURACION_MAXIMA_MINUTOS) {
            throw new IllegalArgumentException("La duración debe estar entre " + DURACION_MINIMA_MINUTOS
                    + " y " + DURACION_MAXIMA_MINUTOS + " minutos");
        }
        boolean exigeConsentimiento = prueba.getModalidad() == ModalidadPrueba.RM || prueba.isRequiereContraste();
        if (exigeConsentimiento && !prueba.isRequiereConsentimientoInformado()) {
            throw new IllegalArgumentException("Las pruebas de RM o con contraste requieren consentimiento informado (RN-04)");
        }
    }

    private static void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
