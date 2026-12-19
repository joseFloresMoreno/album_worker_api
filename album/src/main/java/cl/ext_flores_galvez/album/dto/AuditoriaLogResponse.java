package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.model.AuditoriaLog;
import java.time.LocalDateTime;

/**
 * DTO de salida para consultar registros de la bitacora de auditoria.
 */
public record AuditoriaLogResponse(
    Long id,
    String entidad,
    Long entidadId,
    AccionAuditoria accion,
    String usuario,
    String detalle,
    LocalDateTime fechaHora
) {
    /** Convierte una entidad {@link AuditoriaLog} a su representacion DTO. */
    public static AuditoriaLogResponse fromEntity(AuditoriaLog log) {
        return new AuditoriaLogResponse(
            log.getId(),
            log.getEntidad(),
            log.getEntidadId(),
            log.getAccion(),
            log.getUsuario(),
            log.getDetalle(),
            log.getFechaHora()
        );
    }
}
