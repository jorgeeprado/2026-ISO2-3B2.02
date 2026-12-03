package es.uclm.esi.iso2.sescam.usuarios.dominio;

/**
 * Excepción de negocio base controlada para errores producidos durante la integración
 * interoperable con sistemas hospitalarios externos (CU-20 / RNF-09).
 */
public class IntegracionExternaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IntegracionExternaException(String mensaje) {
        super(mensaje);
    }

    public IntegracionExternaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
