package cl.ipss.biblioteca.web;

import java.time.Instant;
import java.util.List;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record LoginRequest(String email, String password) {}
    public record TokenResponse(String token, List<String> roles) {}

    private final AuthenticationManager authManager;
    private final JwtEncoder encoder;
    public AuthController(AuthenticationManager authManager, JwtEncoder encoder) {
        this.authManager = authManager; this.encoder = encoder;
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(UsernamePasswordAuthenticationToken
            .unauthenticated(req.email(), req.password()));    // 401 si falla
        List<String> roles = rolesDe(auth);                    // ["ADMIN"]
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(auth.getName())
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(900))          // 15 minutos
            .claim("roles", roles).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, roles);
    }

    private static List<String> rolesDe(Authentication auth) {
        return auth.getAuthorities().stream()
            .map(a -> a.getAuthority())
            .filter(a -> a.startsWith("ROLE_"))   // Security 7 agrega también FACTOR_PASSWORD
            .map(a -> a.substring(5)).toList();
    }
}
