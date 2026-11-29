package co.retorna.cambios.domain.modelo;

import java.math.BigDecimal;

/**
 * Seccion 3.5 del documento.
 *
 * @param ventasIncrementalesNecesarias unidades adicionales al mes que sostienen
 *                                      la politica de primer cambio sin costo
 */
public record ResumenFinanciero(
        double cambiosAprobados,
        BigDecimal costoLogisticaInversa,
        BigDecimal perdidaPorMerma,
        BigDecimal costoTotalPeriodo,
        BigDecimal costoPrimerCambioGratis,
        double ventasIncrementalesNecesarias) {
}
