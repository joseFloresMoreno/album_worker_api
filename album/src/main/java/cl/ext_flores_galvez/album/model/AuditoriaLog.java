package cl.ext_flores_galvez.album.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Bitacora inmutable (append-only) de auditoria para rastrear cambios en tiempo real.
 * <p>
 * Esta entidad no expone operaciones de modificacion ni eliminacion fisica para
 * preservar la integridad del historial de operaciones.
 */
@Entity
@Table(
    name = "auditoria_log",
    indexes = {
        @Index(name = "idx_auditoria_entidad", columnList = "entidad, entidad_id"),
        @Index(name = "idx_auditoria_fecha", columnList = "fecha_hora")
    }
)
public class AuditoriaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private AccionAuditoria accion;

    @Column(nullable = false, length = 80)
    private String usuario;

    @Column(nullable = false, length = 500)
    private String detalle;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    /** Constructor requerido por JPA. */
    protected AuditoriaLog() {
    }

    /**
     * Crea un nuevo registro de auditoria con la marca de tiempo actual.
     *
     * @param entidad nombre de la entidad afectada (ej. {@code "Album"}, {@code "Lamina"})
     * @param entidadId identificador del registro afectado (puede ser {@code null} en lotes)
     * @param accion tipo de operacion ejecutada
     * @param usuario identificador del usuario que ejecuto la accion
     * @param detalle descripcion breve del cambio realizado
     */
    public AuditoriaLog(String entidad, Long entidadId, AccionAuditoria accion, String usuario, String detalle) {
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.accion = accion;
        this.usuario = usuario;
        this.detalle = detalle;
        this.fechaHora = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEntidad() {
        return entidad;
    }

    public Long getEntidadId() {
        return entidadId;
    }

    public AccionAuditoria getAccion() {
        return accion;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getDetalle() {
        return detalle;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
