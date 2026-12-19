package cl.ext_flores_galvez.album.dto;

import cl.ext_flores_galvez.album.model.SagaSaintSeiya;
import cl.ext_flores_galvez.album.model.TipoLamina;

/**
 * DTO que representa una lamina faltante dentro de un album.
 * <p>
 * Si la lamina aun no ha sido registrada en base de datos, los campos
 * {@code nombre}, {@code tipo} y {@code saga} se devuelven como {@code null}.
 */
public record LaminaFaltanteResponse(
    Integer numero,
    String nombre,
    TipoLamina tipo,
    SagaSaintSeiya saga,
    String motivo
) {
}
