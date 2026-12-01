package es.uclm.esi.iso2.sescam.notificaciones.dominio;

/**
 * El repositorio o un puerto externo necesario no está configurado o ha fallado (RNF-07). El mensaje es
 * apto para el usuario; el detalle técnico se conserva solo como causa.
 */
public class ServicioNoDisponibleException extends IllegalStateException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }

    public ServicioNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
