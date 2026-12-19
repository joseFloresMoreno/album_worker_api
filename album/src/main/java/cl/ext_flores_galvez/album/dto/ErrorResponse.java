package cl.ext_flores_galvez.album.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato estandarizado de error devuelto por la API ante fallos de validacion o negocio.
 */
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> fieldErrors
) {
}
