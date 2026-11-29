package co.retorna.cambios.domain.model;

import java.math.BigDecimal;

/**
 * Tabla 6 del documento, calculada sobre las transacciones reales de la base
 * de datos. Las tasas van en porcentaje (0-100).
 *
 * <p>{@code costoUnitarioCambio} es la tarifa C(u) de la seccion 3.5 y no
 * depende de los datos; {@code costoPorCambio} es lo que efectivamente costo
 * cada cambio atendido, incluida la perdida por merma.
 */
public record Indicadores(
        long unidadesVendidas,
        long solicitudes,
        long solicitudesAprobadas,
        long unidadesRecibidas,
        long unidadesVendibles,
        long unidadesMerma,
        double tasaCambio,
        double tasaElegibilidad,
        double tasaReintegro,
        double tasaMerma,
        BigDecimal costoUnitarioCambio,
        BigDecimal costoPorCambio,
        BigDecimal costoAcumulado,
        Double duracionCicloDias) {
}
