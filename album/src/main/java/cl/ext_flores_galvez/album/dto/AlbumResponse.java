package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.Album;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de salida con la informacion completa de un album y sus metadatos de auditoria.
 */
public record AlbumResponse(
    Long id,
    String nombre,
    String imagen,
    LocalDate fechaLanzamiento,
    String editorial,
    Integer totalLaminas,
    String descripcion,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {
    /** Convierte una entidad {@link Album} a su representacion DTO. */
    public static AlbumResponse fromEntity(Album album) {
        return new AlbumResponse(
            album.getId(),
            album.getNombre(),
            album.getImagen(),
            album.getFechaLanzamiento(),
            album.getEditorial(),
            album.getTotalLaminas(),
            album.getDescripcion(),
            album.getCreatedAt(),
            album.getUpdatedAt(),
            album.getCreatedBy(),
            album.getUpdatedBy()
        );
    }
}
