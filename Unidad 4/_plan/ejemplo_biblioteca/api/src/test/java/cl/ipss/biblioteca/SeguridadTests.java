package cl.ipss.biblioteca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cl.ipss.biblioteca.modelo.UsuarioRepository;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadTests {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;

    String login(String email, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + pass + "\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(body);
        assertThat(m.find()).isTrue();
        assertThat(body).doesNotContain("FACTOR_");
        System.out.println("RESPUESTA LOGIN " + email + ": " + body.substring(0, Math.min(90, body.length())) + "...");
        return m.group(1);
    }

    @Test void hashGuardadoEsBcryptConPrefijo() {
        String hash = usuarios.findByEmail("admin@ipss.cl").get().getPasswordHash();
        System.out.println("HASH: " + hash);
        assertThat(hash).startsWith("{bcrypt}$2a$10$").doesNotContain("Admin123!");
    }

    @Test void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/libros")).andExpect(status().isUnauthorized())
           .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")));
    }

    @Test void passwordIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"ana@ipss.cl\",\"password\":\"mala\"}"))
           .andExpect(status().isUnauthorized());
    }

    @Test void userLeePeroNoBorra() throws Exception {
        String t = login("ana@ipss.cl", "Ana12345!");
        mvc.perform(get("/api/libros").header("Authorization", "Bearer " + t))
           .andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").value("Java a fondo"));
        mvc.perform(delete("/api/libros/1").header("Authorization", "Bearer " + t))
           .andExpect(status().isForbidden());
    }

    @Test void adminBorra() throws Exception {
        String t = login("admin@ipss.cl", "Admin123!");
        mvc.perform(delete("/api/libros/2").header("Authorization", "Bearer " + t))
           .andExpect(status().isNoContent());
    }

    @Test void tokenAlteradoDevuelve401() throws Exception {
        String t = login("ana@ipss.cl", "Ana12345!");
        String alterado = t.substring(0, t.length() - 3) + "abc";
        mvc.perform(get("/api/libros").header("Authorization", "Bearer " + alterado))
           .andExpect(status().isUnauthorized());
    }

    @Test void corsPermiteViteYRechazaOtroOrigen() throws Exception {
        mvc.perform(options("/api/libros").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET"))
           .andExpect(status().isOk())
           .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options("/api/libros").header("Origin", "http://malicioso.com")
                .header("Access-Control-Request-Method", "GET"))
           .andExpect(status().isForbidden());
    }
}
