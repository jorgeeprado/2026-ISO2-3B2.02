package es.uclm.esi.iso2.sescam.notificaciones.dominio;

/** La operación exige un usuario identificado y no se ha indicado ninguno. */
public class UsuarioNoIdentificadoException extends SecurityException {

    public UsuarioNoIdentificadoException() {
        super("Debe identificarse para realizar esta operación");
    }
}
