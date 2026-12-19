package cl.ext_flores_galvez.album.controller;

import cl.ext_flores_galvez.album.dto.AlbumRequest;
import cl.ext_flores_galvez.album.dto.AlbumResponse;
import cl.ext_flores_galvez.album.dto.AlbumResumenResponse;
import cl.ext_flores_galvez.album.service.AlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de álbumes de láminas.
 */
@RestController
@RequestMapping("/api/albumes")
@Tag(name = "Álbumes", description = "Operaciones CRUD y resumen de progreso de álbumes")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /**
     * Lista todos los álbumes registrados.
     *
     * @return lista de álbumes
     */
    @GetMapping
    @Operation(summary = "Listar álbumes", description = "Obtiene todos los álbumes registrados en el sistema")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public ResponseEntity<List<AlbumResponse>> listarTodos() {
        return ResponseEntity.ok(albumService.listarTodos());
    }

    /**
     * Obtiene un álbum por su identificador.
     *
     * @param id identificador del álbum
     * @return datos del álbum encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener álbum por ID", description = "Busca un álbum específico por su identificador")
    @ApiResponse(responseCode = "200", description = "Álbum encontrado")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<AlbumResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.obtenerPorId(id));
    }

    /**
     * Crea un nuevo álbum.
     *
     * @param request datos del álbum a crear
     * @return álbum creado con código HTTP 201
     */
    @PostMapping
    @Operation(summary = "Crear álbum", description = "Registra un nuevo álbum validando sus campos")
    @ApiResponse(responseCode = "201", description = "Álbum creado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    public ResponseEntity<AlbumResponse> crear(@Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.crear(request));
    }

    /**
     * Actualiza un álbum existente.
     *
     * @param id identificador del álbum
     * @param request nuevos datos del álbum
     * @return álbum actualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar álbum", description = "Modifica los datos de un álbum existente")
    @ApiResponse(responseCode = "200", description = "Álbum actualizado correctamente")
    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<AlbumResponse> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.ok(albumService.actualizar(id, request));
    }

    /**
     * Elimina un álbum y todas sus láminas asociadas.
     *
     * @param id identificador del álbum
     * @return respuesta sin contenido (204)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar álbum", description = "Elimina un álbum y sus láminas asociadas")
    @ApiResponse(responseCode = "204", description = "Álbum eliminado correctamente")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        albumService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene el resumen de progreso de un álbum (esperadas, obtenidas, faltantes, repetidas y porcentaje).
     *
     * @param id identificador del álbum
     * @return resumen estadístico del álbum
     */
    @GetMapping("/{id}/resumen")
    @Operation(summary = "Resumen del álbum", description = "Calcula láminas esperadas, obtenidas, faltantes, repetidas y porcentaje completado")
    @ApiResponse(responseCode = "200", description = "Resumen generado correctamente")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<AlbumResumenResponse> obtenerResumen(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.obtenerResumen(id));
    }
}
