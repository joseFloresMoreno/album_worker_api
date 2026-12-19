package cl.ipss.biblioteca.modelo;

import jakarta.persistence.*;

@Entity
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String passwordHash;   // nunca la contraseña en texto plano
    @Column(nullable = false)
    private String rol;            // "USER" o "ADMIN"

    protected Usuario() {}
    public Usuario(String email, String passwordHash, String rol) {
        this.email = email; this.passwordHash = passwordHash; this.rol = rol;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRol() { return rol; }
}
