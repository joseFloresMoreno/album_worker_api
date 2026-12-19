package cl.ipss.biblioteca.web;

import cl.ipss.biblioteca.modelo.*;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/libros")
public class LibroController {
    public record LibroDTO(Long id, String titulo, String autor) {}

    private final LibroRepository repo;
    public LibroController(LibroRepository repo) { this.repo = repo; }

    @GetMapping
    public List<LibroDTO> listar() {
        return repo.findAll().stream()
            .map(l -> new LibroDTO(l.getId(), l.getTitulo(), l.getAutor())).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
