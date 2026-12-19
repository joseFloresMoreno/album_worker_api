package cl.ext_flores_galvez.album.dto;

/**
 * DTO de resumen estadistico del avance de un album.
 */
public record AlbumResumenResponse(
    Long albumId,
    String nombreAlbum,
    int totalLaminas,
    int laminasObtenidas,
    int laminasFaltantes,
    int laminasConRepetidas,
    int totalEjemplaresRepetidos,
    double porcentajeCompletado
) {
}
