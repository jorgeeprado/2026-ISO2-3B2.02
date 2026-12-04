package es.uclm.esi.iso2.sescam.catalogo.persistencia;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia del catálogo de tipos de prueba (CU-17).
 * Los tipos de prueba no se borran: la baja es lógica.
 */
public interface ITipoPruebaRepository {

    /** Guarda o reemplaza el tipo de prueba con el mismo id. */
    TipoPruebaRegistro guardar(TipoPruebaRegistro registro);

    Optional<TipoPruebaRegistro> buscarPorId(String id);

    Optional<TipoPruebaRegistro> buscarPorCodigo(String codigo);

    /** Devuelve todos los tipos de prueba, activos e inactivos. */
    List<TipoPruebaRegistro> listarTodos();
}
