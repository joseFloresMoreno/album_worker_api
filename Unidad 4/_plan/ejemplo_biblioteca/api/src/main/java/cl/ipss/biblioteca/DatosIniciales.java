package cl.ipss.biblioteca;

import cl.ipss.biblioteca.modelo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final LibroRepository libros;
    private final PasswordEncoder encoder;

    public DatosIniciales(UsuarioRepository u, LibroRepository l, PasswordEncoder e) {
        usuarios = u; libros = l; encoder = e;
    }

    @Override
    public void run(String... args) {
        usuarios.save(new Usuario("admin@ipss.cl", encoder.encode("Admin123!"), "ADMIN"));
        usuarios.save(new Usuario("ana@ipss.cl", encoder.encode("Ana12345!"), "USER"));
        libros.save(new Libro("Java a fondo", "Pablo Sznajdleder"));
        libros.save(new Libro("Seguridad en aplicaciones Web Java", "José Manuel Ortega Candel"));
        System.out.println("Hash guardado de admin: " + usuarios.findByEmail("admin@ipss.cl").get().getPasswordHash());
    }
}
