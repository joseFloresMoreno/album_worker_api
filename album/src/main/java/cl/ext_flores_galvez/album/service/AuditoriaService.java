package cl.ext_flores_galvez.album.service;

import cl.ext_flores_galvez.album.config.AuditConfig;
import cl.ext_flores_galvez.album.dto.AuditoriaLogResponse;
import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.model.AuditoriaLog;
import cl.ext_flores_galvez.album.repository.AuditoriaLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio centralizado para registrar y consultar la bitacora de auditoria.
 * <p>
 * Solo permite inserciones y lecturas (sin borrado fisico) para garantizar
 * la trazabilidad completa de los cambios realizados en la coleccion.
 */
@Service
@Transactional(readOnly = true)
public class AuditoriaService {

    private final AuditoriaLogRepository auditoriaLogRepository;

    public AuditoriaService(AuditoriaLogRepository auditoriaLogRepository) {
        this.auditoriaLogRepository = auditoriaLogRepository;
    }

    /**
     * Registra un evento en la bitacora de auditoria identificando al usuario actual.
     *
     * @param entidad nombre de la entidad afectada
     * @param entidadId identificador del registro afectado (puede ser {@code null})
     * @param accion tipo de operacion ejecutada
     * @param detalle resumen descriptivo del cambio
     */
    @Transactional(rollbackFor = Exception.class)
    public void registrar(String entidad, Long entidadId, AccionAuditoria accion, String detalle) {
        String usuario = AuditConfig.obtenerUsuarioActual();
        String detalleAcotado = detalle.length() > 500 ? detalle.substring(0, 500) : detalle;
        auditoriaLogRepository.save(new AuditoriaLog(entidad, entidadId, accion, usuario, detalleAcotado));
    }

    /**
     * Consulta los eventos registrados aplicando filtros opcionales por entidad y accion.
     *
     * @param entidad filtro opcional por nombre de entidad (ej. {@code Album}, {@code Lamina})
     * @param accion filtro opcional por tipo de accion
     * @return listado de eventos ordenados desde el mas reciente
     */
    public List<AuditoriaLogResponse> consultar(String entidad, AccionAuditoria accion) {
        List<AuditoriaLog> logs;
        boolean tieneEntidad = entidad != null && !entidad.isBlank();

        if (tieneEntidad && accion != null) {
            logs = auditoriaLogRepository.findByEntidadIgnoreCaseAndAccionOrderByFechaHoraDesc(entidad.trim(), accion);
        } else if (tieneEntidad) {
            logs = auditoriaLogRepository.findByEntidadIgnoreCaseOrderByFechaHoraDesc(entidad.trim());
        } else if (accion != null) {
            logs = auditoriaLogRepository.findByAccionOrderByFechaHoraDesc(accion);
        } else {
            logs = auditoriaLogRepository.findAllByOrderByFechaHoraDesc();
        }

        return logs.stream().map(AuditoriaLogResponse::fromEntity).toList();
    }
}
