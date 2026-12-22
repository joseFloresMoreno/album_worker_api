package cl.ext_flores_galvez.album.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO de entrada para crear o actualizar un album.
 */
public record AlbumRequest(
    @Schema(description = "Nombre del álbum", example = "Saint Seiya: La Saga del Santuario")
    @NotBlank(message = "El nombre del album es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    String nombre,

    @Schema(description = "URL o ruta de la portada del álbum", example = "https://ejemplo.cl/portada-saint-seiya.jpg")
    @Size(max = 300, message = "La ruta o URL de imagen no puede superar los 300 caracteres")
    String imagen,

    @Schema(description = "Fecha de lanzamiento del álbum", example = "2025-05-10")
    @NotNull(message = "La fecha de lanzamiento es obligatoria")
    @PastOrPresent(message = "La fecha de lanzamiento no puede ser futura")
    LocalDate fechaLanzamiento,

    @Schema(description = "Editorial del álbum", example = "Panini")
    @Size(max = 100, message = "La editorial no puede superar los 100 caracteres")
    String editorial,

    @Schema(description = "Cantidad total de láminas del álbum", example = "120")
    @NotNull(message = "El total de laminas es obligatorio")
    @Min(value = 1, message = "El album debe tener al menos 1 lamina")
    @Max(value = 2000, message = "El album no puede superar las 2000 laminas")
    Integer totalLaminas,

    @Schema(description = "Descripción breve del álbum", example = "Álbum coleccionable oficial de Los Caballeros del Zodiaco")
    @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
    String descripcion
) {
}
