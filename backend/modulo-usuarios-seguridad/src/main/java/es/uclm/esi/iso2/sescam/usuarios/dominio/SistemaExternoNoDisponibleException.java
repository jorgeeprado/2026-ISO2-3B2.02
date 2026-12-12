package es.uclm.esi.iso2.sescam.usuarios.dominio;

/**
 * Excepción de negocio controlada lanzada cuando un sistema hospitalario externo
 * (SSO Corporativo, Admisión/HIS, RIS/PACS o HCE) se encuentra indisponible o deshabilitado (CU-20).
 */
public class SistemaExternoNoDisponibleException extends IntegracionExternaException {

    private static final long serialVersionUID = 1L;

    public SistemaExternoNoDisponibleException(String mensaje) {
        super(mensaje);
    }

    public SistemaExternoNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
