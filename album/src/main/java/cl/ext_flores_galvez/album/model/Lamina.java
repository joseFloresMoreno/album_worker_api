package cl.ext_flores_galvez.album.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Entidad que representa una lamina perteneciente a un {@link Album}.
 * <p>
 * Mantiene una restriccion unica por {@code (album_id, numero)} para evitar
 * registros duplicados: el stock de repetidas se gestiona mediante {@code cantidad}.
 * Cuando {@code cantidad == 1}, la lamina esta completa; cuando {@code cantidad > 1},
 * existen {@code cantidad - 1} repetidas.
 */
@Entity
@Table(
    name = "laminas",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_lamina_album_numero", columnNames = {"album_id", "numero"})
    }
)
public class Lamina extends AuditoriaBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoLamina tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SagaSaintSeiya saga;

    @Column(length = 300)
    private String imagen;

    @Column(nullable = false)
    private Integer cantidad;

    /** Constructor requerido por JPA. */
    public Lamina() {
    }

    /**
     * Crea una lamina asociada a un album.
     *
     * @param album album al que pertenece la lamina
     * @param numero numero correlativo dentro del album (entre 1 y {@code totalLaminas})
     * @param nombre nombre del personaje o escena
     * @param tipo tipo o rareza de la lamina
     * @param saga saga canonica de Saint Seiya (sin OVAs)
     * @param imagen URL o nombre de archivo de la foto opcional
     * @param cantidad cantidad de copias que posee el coleccionista ({@code >= 0})
     */
    public Lamina(Album album, Integer numero, String nombre, TipoLamina tipo,
                  SagaSaintSeiya saga, String imagen, Integer cantidad) {
        this.album = album;
        this.numero = numero;
        this.nombre = nombre;
        this.tipo = tipo;
        this.saga = saga;
        this.imagen = imagen;
        this.cantidad = cantidad;
    }

    public Long getId() {
        return id;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoLamina getTipo() {
        return tipo;
    }

    public void setTipo(TipoLamina tipo) {
        this.tipo = tipo;
    }

    public SagaSaintSeiya getSaga() {
        return saga;
    }

    public void setSaga(SagaSaintSeiya saga) {
        this.saga = saga;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
