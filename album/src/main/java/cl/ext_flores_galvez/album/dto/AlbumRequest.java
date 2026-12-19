package cl.ext_flores_galvez.album.dto;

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
    @NotBlank(message = "El nombre del album es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    String nombre,

    @Size(max = 300, message = "La ruta o URL de imagen no puede superar los 300 caracteres")
    String imagen,

    @NotNull(message = "La fecha de lanzamiento es obligatoria")
    @PastOrPresent(message = "La fecha de lanzamiento no puede ser futura")
    LocalDate fechaLanzamiento,

    @Size(max = 100, message = "La editorial no puede superar los 100 caracteres")
    String editorial,

    @NotNull(message = "El total de laminas es obligatorio")
    @Min(value = 1, message = "El album debe tener al menos 1 lamina")
    @Max(value = 2000, message = "El album no puede superar las 2000 laminas")
    Integer totalLaminas,

    @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
    String descripcion
) {
}
