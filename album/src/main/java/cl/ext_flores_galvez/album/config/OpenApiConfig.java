package cl.ext_flores_galvez.album.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de documentacion interactiva OpenAPI / Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Define la informacion general de la API visible en Swagger UI.
     *
     * @return especificacion OpenAPI personalizada
     */
    @Bean
    public OpenAPI albumOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("API REST - Álbum de Láminas Saint Seiya")
                .version("1.0.0")
                .description("""
                    Sistema de gestión de colecciones de láminas de álbumes (Examen Transversal IF205IINF).
                    Temática: Saint Seiya — Sagas clásicas (Bronce, Plata, Oro, Asgard/Odín, Poseidón y Hades, sin OVAs).
                    Incluye CRUD completo, carga masiva, foto opcional por lámina, seguimiento de faltantes/repetidas,
                    validaciones Jakarta y auditoría en tiempo real (use la cabecera opcional `X-Usuario`).
                    """)
                .contact(new Contact()
                    .name("José Flores y Jonathan Gálvez")
                    .email("soporte@ext-flores-galvez.cl")));
    }
}
