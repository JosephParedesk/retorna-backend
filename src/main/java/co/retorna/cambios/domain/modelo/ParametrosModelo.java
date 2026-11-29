package co.retorna.cambios.domain.modelo;

import java.math.BigDecimal;

/**
 * Tabla 4 del documento. Los valores publicados por Lumbre viven en
 * {@code PoliticaCambios}; aqui solo estan los supuestos academicos que el
 * tablero deja mover.
 *
 * @param ventasDiarias       S, unidades vendidas por dia
 * @param tasaSolicitud       tau, proporcion de ventas que genera solicitud
 * @param tasaElegibilidad    e, proporcion de solicitudes que supera las reglas
 * @param diasDesfase         L, dias entre entrega y solicitud
 * @param proporcionReintegro rho, proporcion inspeccionada que vuelve a ser vendible
 * @param valorPrenda         v, valor comercial promedio de una unidad
 * @param margenGanancia      m, margen comercial estimado
 */
public record ParametrosModelo(
        int ventasDiarias,
        double tasaSolicitud,
        double tasaElegibilidad,
        int diasDesfase,
        double proporcionReintegro,
        BigDecimal valorPrenda,
        double margenGanancia) {

    public ParametrosModelo {
        if (ventasDiarias < 0) {
            throw new IllegalArgumentException("las ventas diarias no pueden ser negativas");
        }
        if (diasDesfase < 0) {
            throw new IllegalArgumentException("el desfase L no puede ser negativo");
        }
        exigirProporcion(tasaSolicitud, "tasaSolicitud");
        exigirProporcion(tasaElegibilidad, "tasaElegibilidad");
        exigirProporcion(proporcionReintegro, "proporcionReintegro");
        exigirProporcion(margenGanancia, "margenGanancia");
    }

    public static ParametrosModelo porDefecto() {
        return new ParametrosModelo(1_000, 0.08, 0.85, 5, 0.90, BigDecimal.valueOf(85_000), 0.35);
    }

    private static void exigirProporcion(double valor, String nombre) {
        if (valor < 0 || valor > 1) {
            throw new IllegalArgumentException(nombre + " debe estar entre 0 y 1");
        }
    }
}
