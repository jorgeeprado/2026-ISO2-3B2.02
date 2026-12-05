package es.uclm.esi.iso2.sescam.informes.dominio;

/**
 * Excepción de negocio lanzada cuando el identificador de estudio DICOM (StudyInstanceUID)
 * no existe o no supera la validación en el servidor central RIS/PACS.
 * <p>
 * Es un dato de entrada no válido, por lo que extiende {@link IllegalArgumentException}
 * (como {@code PacienteNoEncontradoException}): la capa cliente la traduce a un error 400
 * sin depender de esta clase concreta (RNF-09).
 */
public class EstudioDicomNoValidoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public EstudioDicomNoValidoException(String mensaje) {
        super(mensaje);
    }
}

