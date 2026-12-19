package cl.ipss.biblioteca.seguridad;

import cl.ipss.biblioteca.modelo.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class JpaUserDetailsService implements UserDetailsService {
    private final UsuarioRepository repo;
    public JpaUserDetailsService(UsuarioRepository repo) { this.repo = repo; }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return repo.findByEmail(email)
            .map(u -> User.withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .roles(u.getRol())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException(email));
    }
}
