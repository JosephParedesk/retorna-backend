package co.retorna.cambios.web.dto;

import co.retorna.cambios.domain.modelo.ParametrosModelo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

/** Supuestos de la Tabla 4 que el tablero deja mover. */
public record SimulacionRequest(
        @Min(0) int ventasDiarias,
        double tasaSolicitud,
        double tasaElegibilidad,
        @Min(0) int diasDesfase,
        double proporcionReintegro,
        BigDecimal valorPrenda,
        double margenGanancia,
        @Min(1) @Max(365) Integer dias) {

    public ParametrosModelo aDominio() {
        return new ParametrosModelo(ventasDiarias, tasaSolicitud, tasaElegibilidad, diasDesfase,
                proporcionReintegro, valorPrenda, margenGanancia);
    }

    public int horizonte() {
        return dias == null ? 30 : dias;
    }
}
