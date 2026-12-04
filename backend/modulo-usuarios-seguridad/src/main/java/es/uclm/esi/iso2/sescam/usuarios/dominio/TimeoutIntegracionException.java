package es.uclm.esi.iso2.sescam.usuarios.dominio;

/**
 * Excepción de negocio controlada lanzada cuando la comunicación con un sistema externo
 * supera su umbral máximo de respuesta (en particular RNF-04 <= 300 ms para SSO corporativo).
 */
public class TimeoutIntegracionException extends IntegracionExternaException {

    private static final long serialVersionUID = 1L;

    public TimeoutIntegracionException(String mensaje) {
        super(mensaje);
    }

    public TimeoutIntegracionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
