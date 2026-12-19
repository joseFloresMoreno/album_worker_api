package cl.ext_flores_galvez.album.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Configuracion de auditoria automatica con Spring Data JPA.
 * <p>
 * Habilita el poblado automatico de {@code createdAt}, {@code updatedAt},
 * {@code createdBy} y {@code updatedBy} en las entidades que heredan de
 * {@link cl.ext_flores_galvez.album.model.AuditoriaBase}.
 * <p>
 * Como la API no utiliza JWT, el autor se obtiene desde la cabecera HTTP
 * opcional {@code X-Usuario}. Si no se envia, se registra como
 * {@code "coleccionista-local"}.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    /** Nombre de la cabecera HTTP usada para identificar al usuario en auditoria. */
    public static final String HEADER_USUARIO = "X-Usuario";

    /** Valor por defecto cuando la peticion no incluye la cabecera {@code X-Usuario}. */
    public static final String USUARIO_DEFECTO = "coleccionista-local";

    /**
     * Resuelve el identificador del usuario actual para auditoria JPA.
     *
     * @return proveedor de auditor actual
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of(obtenerUsuarioActual());
    }

    /**
     * Extrae el nombre de usuario desde la cabecera {@code X-Usuario} de la peticion HTTP activa.
     *
     * @return usuario limpio y acotado a 80 caracteres, o {@link #USUARIO_DEFECTO}
     */
    public static String obtenerUsuarioActual() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            String header = servletAttrs.getRequest().getHeader(HEADER_USUARIO);
            if (header != null && !header.isBlank()) {
                String limpio = header.trim();
                return limpio.length() > 80 ? limpio.substring(0, 80) : limpio;
            }
        }
        return USUARIO_DEFECTO;
    }
}
