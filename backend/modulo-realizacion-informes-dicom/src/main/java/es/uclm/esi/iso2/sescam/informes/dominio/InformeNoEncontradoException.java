package es.uclm.esi.iso2.sescam.informes.dominio;

/**
 * Excepción de dominio lanzada cuando no existe el informe radiológico solicitado.
 */
public class InformeNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InformeNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
