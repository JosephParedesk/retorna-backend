package co.retorna.cambios.web.dto;

import co.retorna.cambios.domain.model.ResultadoInspeccion;
import jakarta.validation.constraints.NotBlank;

public record InspeccionRequest(
        @NotBlank(message = "falta el resultado de la inspeccion") String resultado) {

    public ResultadoInspeccion aDominio() {
        return ResultadoInspeccion.desde(resultado);
    }
}
