package cl.ext_flores_galvez.album.exception;

/**
 * Excepcion lanzada cuando se incumple una regla de negocio o validacion cruzada.
 */
public class BusinessException extends RuntimeException {

    /**
     * Crea una nueva excepcion de regla de negocio.
     *
     * @param message descripcion clara del incumplimiento
     */
    public BusinessException(String message) {
        super(message);
    }
}
