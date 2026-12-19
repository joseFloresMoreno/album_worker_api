package cl.ext_flores_galvez.album.controller;

import cl.ext_flores_galvez.album.dto.AuditoriaLogResponse;
import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST de solo lectura para consultar el historial de auditoría.
 */
@RestController
@RequestMapping("/api/auditoria")
@Tag(name = "Auditoría", description = "Consulta en tiempo real del registro de auditoría")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    /**
     * Consulta los registros de auditoría con filtros opcionales por entidad y acción.
     *
     * @param entidad nombre de la entidad (ej. Album, Lamina)
     * @param accion tipo de acción ejecutada
     * @return historial de eventos de auditoría
     */
    @GetMapping
    @Operation(summary = "Consultar auditoría", description = "Obtiene el historial de operaciones registradas en tiempo real")
    @ApiResponse(responseCode = "200", description = "Historial obtenido correctamente")
    public ResponseEntity<List<AuditoriaLogResponse>> consultar(
            @RequestParam(required = false) String entidad,
            @RequestParam(required = false) AccionAuditoria accion) {
        return ResponseEntity.ok(auditoriaService.consultar(entidad, accion));
    }
}
