package cl.ext_flores_galvez.album.repository;

import cl.ext_flores_galvez.album.model.Lamina;
import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para consultas CRUD y de estado sobre {@link Lamina}.
 */
public interface LaminaRepository extends JpaRepository<Lamina, Long> {

    /** Lista todas las laminas de un album ordenadas por numero. */
    List<Lamina> findByAlbumIdOrderByNumeroAsc(Long albumId);

    /** Lista las laminas de un album filtradas por tipo. */
    List<Lamina> findByAlbumIdAndTipoOrderByNumeroAsc(Long albumId, TipoLamina tipo);

    /** Lista las laminas de un album filtradas por saga de Saint Seiya. */
    List<Lamina> findByAlbumIdAndSagaOrderByNumeroAsc(Long albumId, SagaSaintSeiya saga);

    /** Lista las laminas de un album filtradas por tipo y saga. */
    List<Lamina> findByAlbumIdAndTipoAndSagaOrderByNumeroAsc(Long albumId, TipoLamina tipo, SagaSaintSeiya saga);

    /** Lista las laminas repetidas de un album ({@code cantidad > 1}). */
    List<Lamina> findByAlbumIdAndCantidadGreaterThanOrderByNumeroAsc(Long albumId, Integer cantidadMinima);

    /** Busca una lamina especifica por album y numero. */
    Optional<Lamina> findByAlbumIdAndNumero(Long albumId, Integer numero);

    /** Verifica si existe una lamina con el numero indicado dentro del album. */
    boolean existsByAlbumIdAndNumero(Long albumId, Integer numero);
}
