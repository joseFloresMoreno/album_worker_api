package cl.ext_flores_galvez.album.controller;

import cl.ext_flores_galvez.album.dto.*;
import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import cl.ext_flores_galvez.album.service.LaminaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controlador REST para la gestión de láminas, carga masiva, fotos, faltantes y repetidas.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Láminas", description = "CRUD de láminas, carga masiva, fotos, faltantes y repetidas")
public class LaminaController {

    private final LaminaService laminaService;

    public LaminaController(LaminaService laminaService) {
        this.laminaService = laminaService;
    }

    /**
     * Lista las láminas de un álbum con filtros opcionales por tipo y saga.
     *
     * @param albumId identificador del álbum
     * @param tipo filtro opcional por tipo de lámina
     * @param saga filtro opcional por saga
     * @return lista de láminas del álbum
     */
    @GetMapping("/albumes/{albumId}/laminas")
    @Operation(summary = "Listar láminas de un álbum", description = "Obtiene las láminas del álbum con filtros opcionales por tipo y saga")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<List<LaminaResponse>> listarPorAlbum(
            @PathVariable Long albumId,
            @RequestParam(required = false) TipoLamina tipo,
            @RequestParam(required = false) SagaSaintSeiya saga) {
        return ResponseEntity.ok(laminaService.listarPorAlbum(albumId, tipo, saga));
    }

    /**
     * Obtiene una lámina por su identificador.
     *
     * @param id identificador de la lámina
     * @return datos de la lámina
     */
    @GetMapping("/laminas/{id}")
    @Operation(summary = "Obtener lámina por ID", description = "Busca una lámina específica por su identificador")
    @ApiResponse(responseCode = "200", description = "Lámina encontrada")
    @ApiResponse(responseCode = "404", description = "Lámina no encontrada")
    public ResponseEntity<LaminaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(laminaService.obtenerPorId(id));
    }

    /**
     * Agrega una nueva lámina a un álbum.
     *
     * @param albumId identificador del álbum
     * @param request datos de la lámina
     * @return lámina creada con código HTTP 201
     */
    @PostMapping("/albumes/{albumId}/laminas")
    @Operation(summary = "Crear lámina en álbum", description = "Agrega una nueva lámina validando rango de número y unicidad")
    @ApiResponse(responseCode = "201", description = "Lámina creada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<LaminaResponse> crear(@PathVariable Long albumId,
                                                @Valid @RequestBody LaminaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(laminaService.crear(albumId, request));
    }

    /**
     * Realiza la carga masiva de un listado de láminas en una sola transacción.
     *
     * @param albumId identificador del álbum
     * @param request listado de láminas a cargar
     * @return resumen de láminas creadas y actualizadas
     */
    @PostMapping("/albumes/{albumId}/laminas/batch")
    @Operation(summary = "Carga masiva de láminas", description = "Inserta o acumula cantidades de múltiples láminas en una transacción")
    @ApiResponse(responseCode = "200", description = "Carga masiva procesada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos en el lote")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<LaminaBatchResponse> cargarLote(@PathVariable Long albumId,
                                                          @Valid @RequestBody LaminaBatchRequest request) {
        return ResponseEntity.ok(laminaService.cargarLote(albumId, request));
    }

    /**
     * Actualiza los datos o cantidad de una lámina existente.
     *
     * @param id identificador de la lámina
     * @param request nuevos datos de la lámina
     * @return lámina actualizada
     */
    @PutMapping("/laminas/{id}")
    @Operation(summary = "Actualizar lámina", description = "Modifica los datos o la cantidad de una lámina existente")
    @ApiResponse(responseCode = "200", description = "Lámina actualizada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Lámina no encontrada")
    public ResponseEntity<LaminaResponse> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody LaminaRequest request) {
        return ResponseEntity.ok(laminaService.actualizar(id, request));
    }

    /**
     * Elimina una lámina por su identificador.
     *
     * @param id identificador de la lámina
     * @return respuesta sin contenido (204)
     */
    @DeleteMapping("/laminas/{id}")
    @Operation(summary = "Eliminar lámina", description = "Elimina una lámina del sistema")
    @ApiResponse(responseCode = "204", description = "Lámina eliminada correctamente")
    @ApiResponse(responseCode = "404", description = "Lámina no encontrada")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        laminaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Sube una foto opcional (PNG, JPG, WEBP) para una lámina.
     *
     * @param id identificador de la lámina
     * @param archivo archivo de imagen
     * @return lámina actualizada con el nombre de la foto
     */
    @PostMapping(value = "/laminas/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir foto de lámina", description = "Asocia una imagen PNG/JPG/WEBP (máx. 5 MB) a una lámina")
    @ApiResponse(responseCode = "200", description = "Foto subida correctamente")
    @ApiResponse(responseCode = "400", description = "Archivo inválido o demasiado grande")
    @ApiResponse(responseCode = "404", description = "Lámina no encontrada")
    public ResponseEntity<LaminaResponse> subirFoto(@PathVariable Long id,
                                                    @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(laminaService.subirFoto(id, archivo));
    }

    /**
     * Descarga o visualiza la foto asociada a una lámina.
     *
     * @param id identificador de la lámina
     * @return recurso binario de la imagen
     */
    @GetMapping("/laminas/{id}/foto")
    @Operation(summary = "Obtener foto de lámina", description = "Descarga o muestra la foto cargada para la lámina")
    @ApiResponse(responseCode = "200", description = "Foto encontrada")
    @ApiResponse(responseCode = "404", description = "Lámina o foto no encontrada")
    public ResponseEntity<Resource> obtenerFoto(@PathVariable Long id) {
        Resource recurso = laminaService.obtenerFoto(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + recurso.getFilename() + "\"")
                .body(recurso);
    }

    /**
     * Lista los números de láminas faltantes de un álbum.
     *
     * @param albumId identificador del álbum
     * @return listado de láminas faltantes
     */
    @GetMapping("/albumes/{albumId}/laminas/faltantes")
    @Operation(summary = "Listar láminas faltantes", description = "Calcula todas las láminas entre 1 y totalLaminas que faltan o tienen cantidad 0")
    @ApiResponse(responseCode = "200", description = "Listado de faltantes generado")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<List<LaminaFaltanteResponse>> listarFaltantes(@PathVariable Long albumId) {
        return ResponseEntity.ok(laminaService.listarFaltantes(albumId));
    }

    /**
     * Lista las láminas repetidas de un álbum con su cantidad repetida.
     *
     * @param albumId identificador del álbum
     * @return listado de láminas repetidas
     */
    @GetMapping("/albumes/{albumId}/laminas/repetidas")
    @Operation(summary = "Listar láminas repetidas", description = "Lista las láminas con cantidad mayor a 1 e indica cantidadRepetidas")
    @ApiResponse(responseCode = "200", description = "Listado de repetidas generado")
    @ApiResponse(responseCode = "404", description = "Álbum no encontrado")
    public ResponseEntity<List<LaminaRepetidaResponse>> listarRepetidas(@PathVariable Long albumId) {
        return ResponseEntity.ok(laminaService.listarRepetidas(albumId));
    }
}
