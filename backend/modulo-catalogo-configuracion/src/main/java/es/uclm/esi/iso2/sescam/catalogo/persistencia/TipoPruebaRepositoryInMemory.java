package es.uclm.esi.iso2.sescam.catalogo.persistencia;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria (DAO simulado) del catálogo de tipos de prueba.
 */
public class TipoPruebaRepositoryInMemory implements ITipoPruebaRepository {

    private final Map<String, TipoPruebaRegistro> almacenamiento = new ConcurrentHashMap<>();

    @Override
    public TipoPruebaRegistro guardar(TipoPruebaRegistro registro) {
        if (registro == null || registro.id() == null) {
            throw new IllegalArgumentException("El tipo de prueba y su id no pueden ser nulos");
        }
        almacenamiento.put(registro.id(), registro);
        return registro;
    }

    @Override
    public Optional<TipoPruebaRegistro> buscarPorId(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(almacenamiento.get(id));
    }

    @Override
    public Optional<TipoPruebaRegistro> buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        return almacenamiento.values().stream()
                .filter(r -> codigo.equals(r.codigo()))
                .findFirst();
    }

    @Override
    public List<TipoPruebaRegistro> listarTodos() {
        return List.copyOf(almacenamiento.values());
    }
}
