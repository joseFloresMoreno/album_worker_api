package cl.ext_flores_galvez.album.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un album de laminas coleccionables.
 * <p>
 * Hereda de {@link AuditoriaBase} para registrar automaticamente fechas y autores
 * de creacion y modificacion.
 */
@Entity
@Table(name = "albumes")
public class Album extends AuditoriaBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 300)
    private String imagen;

    @Column(name = "fecha_lanzamiento", nullable = false)
    private LocalDate fechaLanzamiento;

    @Column(length = 100)
    private String editorial;

    @Column(name = "total_laminas", nullable = false)
    private Integer totalLaminas;

    @Column(length = 500)
    private String descripcion;

    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lamina> laminas = new ArrayList<>();

    /** Constructor requerido por JPA. */
    public Album() {
    }

    /**
     * Crea un album con sus datos principales.
     *
     * @param nombre titulo del album
     * @param imagen URL o ruta opcional de la portada
     * @param fechaLanzamiento fecha de lanzamiento del album
     * @param editorial editorial o marca distribuidora
     * @param totalLaminas cantidad total de laminas que componen la coleccion
     * @param descripcion descripcion opcional del album
     */
    public Album(String nombre, String imagen, LocalDate fechaLanzamiento,
                 String editorial, Integer totalLaminas, String descripcion) {
        this.nombre = nombre;
        this.imagen = imagen;
        this.fechaLanzamiento = fechaLanzamiento;
        this.editorial = editorial;
        this.totalLaminas = totalLaminas;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public LocalDate getFechaLanzamiento() {
        return fechaLanzamiento;
    }

    public void setFechaLanzamiento(LocalDate fechaLanzamiento) {
        this.fechaLanzamiento = fechaLanzamiento;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public Integer getTotalLaminas() {
        return totalLaminas;
    }

    public void setTotalLaminas(Integer totalLaminas) {
        this.totalLaminas = totalLaminas;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Lamina> getLaminas() {
        return laminas;
    }
}
