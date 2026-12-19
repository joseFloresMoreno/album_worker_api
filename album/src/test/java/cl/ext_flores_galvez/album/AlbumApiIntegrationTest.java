package cl.ext_flores_galvez.album;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración de la API REST de álbumes, láminas y auditoría.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AlbumApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void flujoCompletoAlbumLaminasYAuditoria() throws Exception {
        // 1. Crear álbum (201)
        String nombreUnico = "Álbum Test Integración " + System.currentTimeMillis();
        String albumJson = """
                {
                  "nombre": "%s",
                  "editorial": "Panini",
                  "fechaLanzamiento": "2025-01-15",
                  "totalLaminas": 5,
                  "descripcion": "Álbum de prueba"
                }
                """.formatted(nombreUnico);

        MvcResult createResult = mockMvc.perform(post("/api/albumes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Usuario", "TestRunner")
                        .content(albumJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value(nombreUnico))
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        long albumId = Long.parseLong(body.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        // 2. Carga masiva de láminas (batch)
        String batchJson = """
                {
                  "laminas": [
                    { "numero": 1, "nombre": "Seiya", "tipo": "HOLOGRAFICA", "saga": "BRONCE", "cantidad": 2 },
                    { "numero": 2, "nombre": "Shiryu", "tipo": "COMUN", "saga": "BRONCE", "cantidad": 1 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/albumes/" + albumId + "/laminas/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(batchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creadas").value(2));

        // 3. Consultar faltantes (deben faltar 3, 4 y 5)
        mockMvc.perform(get("/api/albumes/" + albumId + "/laminas/faltantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // 4. Consultar repetidas (lámina 1 con cantidadRepetidas = 1)
        mockMvc.perform(get("/api/albumes/" + albumId + "/laminas/repetidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].cantidadRepetidas").value(1));

        // 5. Consultar resumen del álbum
        mockMvc.perform(get("/api/albumes/" + albumId + "/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLaminas").value(5))
                .andExpect(jsonPath("$.laminasObtenidas").value(2))
                .andExpect(jsonPath("$.laminasFaltantes").value(3));

        // 6. Consultar auditoría
        mockMvc.perform(get("/api/auditoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entidad").exists());

        // 7. Eliminar álbum (204)
        mockMvc.perform(delete("/api/albumes/" + albumId))
                .andExpect(status().isNoContent());
    }

    @Test
    void validacion400YNoEncontrado404() throws Exception {
        // Validación 400: nombre vacío y totalLaminas negativo
        String invalidAlbum = """
                {
                  "nombre": "",
                  "totalLaminas": -1
                }
                """;

        mockMvc.perform(post("/api/albumes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidAlbum))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());

        // No encontrado 404
        mockMvc.perform(get("/api/albumes/999999"))
                .andExpect(status().isNotFound());
    }
}
