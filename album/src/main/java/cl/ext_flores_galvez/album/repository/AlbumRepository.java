package cl.ext_flores_galvez.album.repository;

import cl.ext_flores_galvez.album.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para la gestion de persistencia de {@link Album}.
 */
public interface AlbumRepository extends JpaRepository<Album, Long> {

    /**
     * Verifica si ya existe un album con el mismo nombre (sin distinguir mayusculas).
     *
     * @param nombre nombre del album a verificar
     * @return {@code true} si existe un album con ese nombre
     */
    boolean existsByNombreIgnoreCase(String nombre);
}
