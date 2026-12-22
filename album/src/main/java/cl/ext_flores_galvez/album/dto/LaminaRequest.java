package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear o actualizar una lamina individual.
 */
public record LaminaRequest(
    @Schema(description = "Número de la lámina dentro del álbum", example = "1")
    @NotNull(message = "El numero de lamina es obligatorio")
    @Min(value = 1, message = "El numero de lamina debe ser mayor o igual a 1")
    Integer numero,

    @Schema(description = "Nombre del personaje o escena de la lámina", example = "Seiya de Pegaso")
    @NotBlank(message = "El nombre de la lamina es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    String nombre,

    @Schema(description = "Tipo de lámina", example = "HOLOGRAFICA")
    @NotNull(message = "El tipo de lamina es obligatorio")
    TipoLamina tipo,

    @Schema(description = "Saga o facción de Saint Seiya", example = "BRONCE")
    @NotNull(message = "La saga de Saint Seiya es obligatoria")
    SagaSaintSeiya saga,

    @Schema(description = "URL o nombre de archivo de la imagen", example = "seiya-pegaso.png")
    @Size(max = 300, message = "La ruta o URL de imagen no puede superar los 300 caracteres")
    String imagen,

    @Schema(description = "Cantidad de ejemplares obtenidos", example = "2")
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Max(value = 999, message = "La cantidad no puede superar 999 ejemplares")
    Integer cantidad
) {
}
