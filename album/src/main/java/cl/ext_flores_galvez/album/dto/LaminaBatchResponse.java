package cl.ext_flores_galvez.album.dto;

import java.util.List;

/**
 * DTO de respuesta tras ejecutar una carga masiva de laminas.
 */
public record LaminaBatchResponse(
    Long albumId,
    int procesadas,
    int creadas,
    int actualizadas,
    List<LaminaResponse> laminas
) {
}
