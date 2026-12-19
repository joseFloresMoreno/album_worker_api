package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear o actualizar una lamina individual.
 */
public record LaminaRequest(
    @NotNull(message = "El numero de lamina es obligatorio")
    @Min(value = 1, message = "El numero de lamina debe ser mayor o igual a 1")
    Integer numero,

    @NotBlank(message = "El nombre de la lamina es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    String nombre,

    @NotNull(message = "El tipo de lamina es obligatorio")
    TipoLamina tipo,

    @NotNull(message = "La saga de Saint Seiya es obligatoria")
    SagaSaintSeiya saga,

    @Size(max = 300, message = "La ruta o URL de imagen no puede superar los 300 caracteres")
    String imagen,

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Max(value = 999, message = "La cantidad no puede superar 999 ejemplares")
    Integer cantidad
) {
}
