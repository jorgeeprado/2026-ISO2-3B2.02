package es.uclm.esi.iso2.sescam.usuarios.dominio;

/**
 * Excepción de seguridad lanzada cuando un usuario sin el rol autorizado (ADMIN_SISTEMA para
 * administración/monitorización de conectores externos según RNF-05) intenta ejecutar una operación restringida.
 */
public class AccesoDenegadoIntegracionException extends IntegracionExternaException {

    private static final long serialVersionUID = 1L;

    public AccesoDenegadoIntegracionException(String mensaje) {
        super(mensaje);
    }
}
