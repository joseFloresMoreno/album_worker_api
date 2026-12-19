package cl.ext_flores_galvez.album.service;

import cl.ext_flores_galvez.album.dto.LaminaBatchRequest;
import cl.ext_flores_galvez.album.dto.LaminaBatchResponse;
import cl.ext_flores_galvez.album.dto.LaminaFaltanteResponse;
import cl.ext_flores_galvez.album.dto.LaminaRepetidaResponse;
import cl.ext_flores_galvez.album.dto.LaminaRequest;
import cl.ext_flores_galvez.album.dto.LaminaResponse;
import cl.ext_flores_galvez.album.exception.BusinessException;
import cl.ext_flores_galvez.album.exception.ResourceNotFoundException;
import cl.ext_flores_galvez.album.model.AccionAuditoria;
import cl.ext_flores_galvez.album.model.Album;
import cl.ext_flores_galvez.album.model.Lamina;
import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import cl.ext_flores_galvez.album.repository.LaminaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio de negocio para la gestion CRUD, carga masiva, fotos,
 * laminas faltantes y laminas repetidas.
 */
@Service
@Transactional(readOnly = true)
public class LaminaService {

    private final LaminaRepository laminaRepository;
    private final AlbumService albumService;
    private final FileStorageService fileStorageService;
    private final AuditoriaService auditoriaService;

    public LaminaService(LaminaRepository laminaRepository,
                         AlbumService albumService,
                         FileStorageService fileStorageService,
                         AuditoriaService auditoriaService) {
        this.laminaRepository = laminaRepository;
        this.albumService = albumService;
        this.fileStorageService = fileStorageService;
        this.auditoriaService = auditoriaService;
    }

    /** Lista las laminas de un album con filtros opcionales por tipo y saga. */
    public List<LaminaResponse> listarPorAlbum(Long albumId, TipoLamina tipo, SagaSaintSeiya saga) {
        albumService.buscarEntidad(albumId);
        List<Lamina> laminas;

        if (tipo != null && saga != null) {
            laminas = laminaRepository.findByAlbumIdAndTipoAndSagaOrderByNumeroAsc(albumId, tipo, saga);
        } else if (tipo != null) {
            laminas = laminaRepository.findByAlbumIdAndTipoOrderByNumeroAsc(albumId, tipo);
        } else if (saga != null) {
            laminas = laminaRepository.findByAlbumIdAndSagaOrderByNumeroAsc(albumId, saga);
        } else {
            laminas = laminaRepository.findByAlbumIdOrderByNumeroAsc(albumId);
        }

        return laminas.stream().map(LaminaResponse::fromEntity).toList();
    }

    /** Obtiene una lamina especifica por su identificador. */
    public LaminaResponse obtenerPorId(Long id) {
        return LaminaResponse.fromEntity(buscarEntidad(id));
    }

    /** Agrega una nueva lamina a un album validando rango de numeracion y unicidad. */
    @Transactional(rollbackFor = Exception.class)
    public LaminaResponse crear(Long albumId, LaminaRequest request) {
        Album album = albumService.buscarEntidad(albumId);
        validarNumeroEnRango(album, request.numero());

        if (laminaRepository.existsByAlbumIdAndNumero(albumId, request.numero())) {
            throw new BusinessException(
                "Ya existe la lamina #" + request.numero()
                + " en el album '" + album.getNombre()
                + "'. Use PUT para actualizar o POST /batch para sumar copias.");
        }

        Lamina lamina = new Lamina(
            album,
            request.numero(),
            request.nombre().trim(),
            request.tipo(),
            request.saga(),
            request.imagen(),
            request.cantidad()
        );
        Lamina guardada = laminaRepository.save(lamina);
        auditoriaService.registrar("Lamina", guardada.getId(), AccionAuditoria.CREAR,
            "Se registro la lamina #" + guardada.getNumero() + " (" + guardada.getNombre()
            + ", saga " + guardada.getSaga() + ") con cantidad=" + guardada.getCantidad() + ".");
        return LaminaResponse.fromEntity(guardada);
    }

    /**
     * Carga un listado de laminas en una sola transaccion.
     * <p>
     * Si el numero de lamina ya existe en el album, suma la {@code cantidad} recibida
     * a la cantidad existente y actualiza sus metadatos. Si no existe, la crea.
     */
    @Transactional(rollbackFor = Exception.class)
    public LaminaBatchResponse cargarLote(Long albumId, LaminaBatchRequest request) {
        Album album = albumService.buscarEntidad(albumId);
        int creadas = 0;
        int actualizadas = 0;
        List<LaminaResponse> resultado = new ArrayList<>();

        for (LaminaRequest item : request.laminas()) {
            validarNumeroEnRango(album, item.numero());

            Lamina lamina = laminaRepository.findByAlbumIdAndNumero(albumId, item.numero()).orElse(null);
            if (lamina == null) {
                lamina = new Lamina(
                    album,
                    item.numero(),
                    item.nombre().trim(),
                    item.tipo(),
                    item.saga(),
                    item.imagen(),
                    item.cantidad()
                );
                creadas++;
            } else {
                lamina.setNombre(item.nombre().trim());
                lamina.setTipo(item.tipo());
                lamina.setSaga(item.saga());
                if (item.imagen() != null && !item.imagen().isBlank()) {
                    lamina.setImagen(item.imagen());
                }
                lamina.setCantidad(lamina.getCantidad() + item.cantidad());
                actualizadas++;
            }

            Lamina guardada = laminaRepository.save(lamina);
            resultado.add(LaminaResponse.fromEntity(guardada));
        }

        auditoriaService.registrar("Lamina", albumId, AccionAuditoria.CARGA_MASIVA,
            "Carga masiva en album '" + album.getNombre() + "': "
            + resultado.size() + " procesadas (" + creadas + " creadas, " + actualizadas + " actualizadas).");

        return new LaminaBatchResponse(albumId, resultado.size(), creadas, actualizadas, resultado);
    }

    /** Actualiza los datos o la cantidad de una lamina existente. */
    @Transactional(rollbackFor = Exception.class)
    public LaminaResponse actualizar(Long id, LaminaRequest request) {
        Lamina lamina = buscarEntidad(id);
        Album album = lamina.getAlbum();
        validarNumeroEnRango(album, request.numero());

        if (!lamina.getNumero().equals(request.numero())
                && laminaRepository.existsByAlbumIdAndNumero(album.getId(), request.numero())) {
            throw new BusinessException("Ya existe otra lamina con el numero #" + request.numero() + " en este album");
        }

        int cantidadAnterior = lamina.getCantidad();
        lamina.setNumero(request.numero());
        lamina.setNombre(request.nombre().trim());
        lamina.setTipo(request.tipo());
        lamina.setSaga(request.saga());
        if (request.imagen() != null) {
            lamina.setImagen(request.imagen());
        }
        lamina.setCantidad(request.cantidad());

        Lamina actualizada = laminaRepository.save(lamina);
        auditoriaService.registrar("Lamina", actualizada.getId(), AccionAuditoria.ACTUALIZAR,
            "Se actualizo lamina #" + actualizada.getNumero() + " (" + actualizada.getNombre()
            + "): cantidad " + cantidadAnterior + " -> " + actualizada.getCantidad() + ".");
        return LaminaResponse.fromEntity(actualizada);
    }

    /** Elimina una lamina de la coleccion. */
    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Lamina lamina = buscarEntidad(id);
        String descripcion = "#" + lamina.getNumero() + " (" + lamina.getNombre() + ")";
        laminaRepository.delete(lamina);
        auditoriaService.registrar("Lamina", id, AccionAuditoria.ELIMINAR,
            "Se elimino la lamina " + descripcion + ".");
    }

    /** Sube o reemplaza la foto opcional de una lamina. */
    @Transactional(rollbackFor = Exception.class)
    public LaminaResponse subirFoto(Long id, MultipartFile archivo) {
        Lamina lamina = buscarEntidad(id);
        String filename = fileStorageService.guardarFoto(id, archivo);
        lamina.setImagen(filename);
        Lamina actualizada = laminaRepository.save(lamina);

        auditoriaService.registrar("Lamina", id, AccionAuditoria.SUBIR_FOTO,
            "Se cargo foto '" + filename + "' para la lamina #" + actualizada.getNumero() + ".");
        return LaminaResponse.fromEntity(actualizada);
    }

    /** Obtiene el recurso binario de la foto de una lamina. */
    public Resource obtenerFoto(Long id) {
        Lamina lamina = buscarEntidad(id);
        if (lamina.getImagen() == null || lamina.getImagen().isBlank()) {
            throw new ResourceNotFoundException("La lamina #" + lamina.getNumero() + " no tiene foto cargada");
        }
        return fileStorageService.cargarFoto(lamina.getImagen());
    }

    /**
     * Devuelve el listado completo de laminas faltantes de un album.
     * <p>
     * Incluye tanto los numeros entre {@code 1..totalLaminas} que aun no han sido registrados
     * como aquellos registrados con {@code cantidad == 0}.
     */
    public List<LaminaFaltanteResponse> listarFaltantes(Long albumId) {
        Album album = albumService.buscarEntidad(albumId);
        Map<Integer, Lamina> porNumero = laminaRepository.findByAlbumIdOrderByNumeroAsc(albumId).stream()
            .collect(Collectors.toMap(Lamina::getNumero, Function.identity()));

        List<LaminaFaltanteResponse> faltantes = new ArrayList<>();
        for (int numero = 1; numero <= album.getTotalLaminas(); numero++) {
            Lamina lamina = porNumero.get(numero);
            if (lamina == null) {
                faltantes.add(new LaminaFaltanteResponse(numero, null, null, null, "NO_REGISTRADA"));
            } else if (lamina.getCantidad() == 0) {
                faltantes.add(new LaminaFaltanteResponse(
                    numero, lamina.getNombre(), lamina.getTipo(), lamina.getSaga(), "CANTIDAD_CERO"));
            }
        }
        return faltantes;
    }

    /**
     * Devuelve el listado de laminas repetidas ({@code cantidad > 1}) incluyendo la cantidad sobrante.
     */
    public List<LaminaRepetidaResponse> listarRepetidas(Long albumId) {
        albumService.buscarEntidad(albumId);
        return laminaRepository.findByAlbumIdAndCantidadGreaterThanOrderByNumeroAsc(albumId, 1).stream()
            .map(l -> new LaminaRepetidaResponse(
                l.getId(),
                l.getNumero(),
                l.getNombre(),
                l.getTipo(),
                l.getSaga(),
                l.getCantidad(),
                l.getCantidad() - 1
            ))
            .toList();
    }

    private void validarNumeroEnRango(Album album, Integer numero) {
        if (numero < 1 || numero > album.getTotalLaminas()) {
            throw new BusinessException(
                "El numero de lamina #" + numero + " esta fuera del rango permitido (1 a "
                + album.getTotalLaminas() + ") para el album '" + album.getNombre() + "'.");
        }
    }

    private Lamina buscarEntidad(Long id) {
        return laminaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontro la lamina con ID: " + id));
    }
}
