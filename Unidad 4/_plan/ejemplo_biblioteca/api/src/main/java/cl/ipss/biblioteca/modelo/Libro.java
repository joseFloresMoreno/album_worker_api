package cl.ipss.biblioteca.modelo;

import jakarta.persistence.*;

@Entity
public class Libro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String autor;

    protected Libro() {}
    public Libro(String titulo, String autor) { this.titulo = titulo; this.autor = autor; }
    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
}
