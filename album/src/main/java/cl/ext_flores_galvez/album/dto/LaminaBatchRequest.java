package cl.ext_flores_galvez.album.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * DTO de entrada para la carga masiva (batch) de laminas en un album.
 * <p>
 * Permite ingresar un listado validado de hasta 500 laminas en una sola peticion.
 */
public record LaminaBatchRequest(
    @NotEmpty(message = "El listado de laminas no puede estar vacio")
    @Size(max = 500, message = "No se pueden cargar mas de 500 laminas por lote")
    List<@Valid LaminaRequest> laminas
) {
}
