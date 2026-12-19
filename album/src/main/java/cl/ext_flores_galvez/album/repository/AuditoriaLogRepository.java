package cl.ext_flores_galvez.album.repository;

import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.model.AuditoriaLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA de solo lectura y registro para {@link AuditoriaLog}.
 */
public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {

    /** Retorna todo el historial ordenado desde el evento mas reciente. */
    List<AuditoriaLog> findAllByOrderByFechaHoraDesc();

    /** Filtra el historial por entidad afectada. */
    List<AuditoriaLog> findByEntidadIgnoreCaseOrderByFechaHoraDesc(String entidad);

    /** Filtra el historial por tipo de accion. */
    List<AuditoriaLog> findByAccionOrderByFechaHoraDesc(AccionAuditoria accion);

    /** Filtra el historial por entidad y accion. */
    List<AuditoriaLog> findByEntidadIgnoreCaseAndAccionOrderByFechaHoraDesc(String entidad, AccionAuditoria accion);
}
