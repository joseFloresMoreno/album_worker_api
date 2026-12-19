package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.Lamina;
import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import java.time.LocalDateTime;

/**
 * DTO de salida con la informacion detallada de una lamina y sus metadatos de auditoria.
 */
public record LaminaResponse(
    Long id,
    Long albumId,
    Integer numero,
    String nombre,
    TipoLamina tipo,
    SagaSaintSeiya saga,
    String imagen,
    Integer cantidad,
    String estado,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {
    /** Convierte una entidad {@link Lamina} a su representacion DTO. */
    public static LaminaResponse fromEntity(Lamina lamina) {
        String estado;
        if (lamina.getCantidad() == 0) {
            estado = "FALTANTE";
        } else if (lamina.getCantidad() > 1) {
            estado = "REPETIDA";
        } else {
            estado = "OBTENIDA";
        }

        return new LaminaResponse(
            lamina.getId(),
            lamina.getAlbum().getId(),
            lamina.getNumero(),
            lamina.getNombre(),
            lamina.getTipo(),
            lamina.getSaga(),
            lamina.getImagen(),
            lamina.getCantidad(),
            estado,
            lamina.getCreatedAt(),
            lamina.getUpdatedAt(),
            lamina.getCreatedBy(),
            lamina.getUpdatedBy()
        );
    }
}
