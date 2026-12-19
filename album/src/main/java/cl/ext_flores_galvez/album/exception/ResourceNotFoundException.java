package cl.ext_flores_galvez.album.exception;

/**
 * Excepcion lanzada cuando un recurso solicitado no existe en la base de datos.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Crea una nueva excepcion de recurso no encontrado.
     *
     * @param message mensaje descriptivo del recurso faltante
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
