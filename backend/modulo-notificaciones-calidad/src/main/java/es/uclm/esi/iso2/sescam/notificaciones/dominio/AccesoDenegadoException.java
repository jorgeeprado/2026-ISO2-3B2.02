package es.uclm.esi.iso2.sescam.notificaciones.dominio;

/** El usuario está identificado pero la matriz RBAC no le autoriza la operación (RNF-05). */
public class AccesoDenegadoException extends SecurityException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
