package cl.ext_flores_galvez.album.service;

import cl.ext_flores_galvez.album.dto.AlbumRequest;
import cl.ext_flores_galvez.album.dto.AlbumResponse;
import cl.ext_flores_galvez.album.dto.AlbumResumenResponse;
import cl.ext_flores_galvez.album.exception.BusinessException;
import cl.ext_flores_galvez.album.exception.ResourceNotFoundException;
import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.model.Album;
import cl.ext_flores_galvez.album.model.Lamina;
import cl.ext_flores_galvez.album.repository.AlbumRepository;
import cl.ext_flores_galvez.album.repository.LaminaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de negocio para la gestion CRUD de albumes y calculo de resumen de avance.
 */
@Service
@Transactional(readOnly = true)
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final LaminaRepository laminaRepository;
    private final AuditoriaService auditoriaService;

    public AlbumService(AlbumRepository albumRepository,
                        LaminaRepository laminaRepository,
                        AuditoriaService auditoriaService) {
        this.albumRepository = albumRepository;
        this.laminaRepository = laminaRepository;
        this.auditoriaService = auditoriaService;
    }

    /** Lista todos los albumes registrados. */
    public List<AlbumResponse> listarTodos() {
        return albumRepository.findAll().stream()
            .map(AlbumResponse::fromEntity)
            .toList();
    }

    /** Obtiene un album por su identificador. */
    public AlbumResponse obtenerPorId(Long id) {
        return AlbumResponse.fromEntity(buscarEntidad(id));
    }

    /** Crea un nuevo album validando que no exista otro con el mismo nombre. */
    @Transactional(rollbackFor = Exception.class)
    public AlbumResponse crear(AlbumRequest request) {
        String nombreLimpio = request.nombre().trim();
        if (albumRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new BusinessException("Ya existe un album con el nombre: " + nombreLimpio);
        }

        Album album = new Album(
            nombreLimpio,
            request.imagen(),
            request.fechaLanzamiento(),
            request.editorial(),
            request.totalLaminas(),
            request.descripcion()
        );
        Album guardado = albumRepository.save(album);
        auditoriaService.registrar("Album", guardado.getId(), AccionAuditoria.CREAR,
            "Se creo el album '" + guardado.getNombre() + "' con " + guardado.getTotalLaminas() + " laminas.");
        return AlbumResponse.fromEntity(guardado);
    }

    /** Actualiza los datos de un album existente. */
    @Transactional(rollbackFor = Exception.class)
    public AlbumResponse actualizar(Long id, AlbumRequest request) {
        Album album = buscarEntidad(id);
        String nombreLimpio = request.nombre().trim();

        if (!album.getNombre().equalsIgnoreCase(nombreLimpio)
                && albumRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new BusinessException("Ya existe otro album con el nombre: " + nombreLimpio);
        }

        // Validacion cruzada: no reducir totalLaminas por debajo del mayor numero ya registrado
        int maxNumeroActual = laminaRepository.findByAlbumIdOrderByNumeroAsc(id).stream()
            .mapToInt(Lamina::getNumero)
            .max()
            .orElse(0);
        if (request.totalLaminas() < maxNumeroActual) {
            throw new BusinessException(
                "No se puede reducir totalLaminas a " + request.totalLaminas()
                + " porque ya existe la lamina #" + maxNumeroActual);
        }

        album.setNombre(nombreLimpio);
        album.setImagen(request.imagen());
        album.setFechaLanzamiento(request.fechaLanzamiento());
        album.setEditorial(request.editorial());
        album.setTotalLaminas(request.totalLaminas());
        album.setDescripcion(request.descripcion());

        Album actualizado = albumRepository.save(album);
        auditoriaService.registrar("Album", actualizado.getId(), AccionAuditoria.ACTUALIZAR,
            "Se actualizo el album '" + actualizado.getNombre() + "'.");
        return AlbumResponse.fromEntity(actualizado);
    }

    /** Elimina un album y todas sus laminas asociadas. */
    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Album album = buscarEntidad(id);
        String nombre = album.getNombre();
        albumRepository.delete(album);
        auditoriaService.registrar("Album", id, AccionAuditoria.ELIMINAR,
            "Se elimino el album '" + nombre + "' y sus laminas asociadas.");
    }

    /**
     * Calcula el resumen estadistico del album: obtenidas, faltantes, repetidas y porcentaje.
     *
     * @param id identificador del album
     * @return metricas de avance de la coleccion
     */
    public AlbumResumenResponse obtenerResumen(Long id) {
        Album album = buscarEntidad(id);
        List<Lamina> laminas = laminaRepository.findByAlbumIdOrderByNumeroAsc(id);

        int total = album.getTotalLaminas();
        int obtenidas = (int) laminas.stream().filter(l -> l.getCantidad() >= 1).count();
        int faltantes = Math.max(0, total - obtenidas);
        int conRepetidas = (int) laminas.stream().filter(l -> l.getCantidad() > 1).count();
        int totalEjemplaresRepetidos = laminas.stream()
            .filter(l -> l.getCantidad() > 1)
            .mapToInt(l -> l.getCantidad() - 1)
            .sum();

        double porcentaje = total > 0
            ? Math.round(((double) obtenidas * 100.0 / total) * 100.0) / 100.0
            : 0.0;

        return new AlbumResumenResponse(
            album.getId(),
            album.getNombre(),
            total,
            obtenidas,
            faltantes,
            conRepetidas,
            totalEjemplaresRepetidos,
            porcentaje
        );
    }

    /** Busca la entidad {@link Album} o lanza {@link ResourceNotFoundException}. */
    public Album buscarEntidad(Long id) {
        return albumRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontro el album con ID: " + id));
    }
}
