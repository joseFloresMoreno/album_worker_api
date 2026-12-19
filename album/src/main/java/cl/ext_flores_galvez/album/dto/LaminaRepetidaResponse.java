package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;

/**
 * DTO que representa una lamina repetida y la cantidad de copias sobrantes.
 */
public record LaminaRepetidaResponse(
    Long id,
    Integer numero,
    String nombre,
    TipoLamina tipo,
    SagaSaintSeiya saga,
    Integer cantidadTotal,
    Integer cantidadRepetidas
) {
}
