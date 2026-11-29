package co.retorna.cambios.domain.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Ecuaciones de la seccion 3 del documento. */
class ModeloDinamicoTest {

    private final ModeloDinamico modelo = new ModeloDinamico();
    private final ParametrosModelo parametros = ParametrosModelo.porDefecto();

    @Test
    void las_solicitudes_aprobadas_arrancan_tras_el_desfase() {
        ProyeccionFlujo proyeccion = modelo.proyectar(parametros, 30);

        // A(t) = e * tau * S(t - L): antes del dia L no hay ventas con desfase.
        assertEquals(0.0, proyeccion.solicitudesAprobadas().get(parametros.diasDesfase()), 1e-9);
        assertEquals(0.85 * 0.08 * 1_000,
                proyeccion.solicitudesAprobadas().get(parametros.diasDesfase() + 1), 1e-9);
    }

    @Test
    void ningun_compartimento_queda_negativo() {
        ProyeccionFlujo p = modelo.proyectar(parametros, 90);

        assertTrue(p.inventarioVendible().stream().allMatch(v -> v >= 0));
        assertTrue(p.enPoderDelCliente().stream().allMatch(v -> v >= 0));
        assertTrue(p.enTransitoInverso().stream().allMatch(v -> v >= 0));
        assertTrue(p.merma().stream().allMatch(v -> v >= 0));
    }

    @Test
    void las_ventas_incrementales_van_en_unidades_no_en_pesos() {
        ResumenFinanciero resumen = modelo.resumir(modelo.proyectar(parametros, 30), parametros);

        // Cada unidad deja m * v = 0.35 * 85.000 = 29.750 de margen; el costo de
        // recogida dividido por ese margen tiene que dar unidades, no pesos.
        double esperado = resumen.costoPrimerCambioGratis().doubleValue() / (0.35 * 85_000);
        assertEquals(esperado, resumen.ventasIncrementalesNecesarias(), 1e-6);
        assertTrue(resumen.ventasIncrementalesNecesarias() < resumen.cambiosAprobados(),
                "cubrir la recogida de un cambio cuesta menos que vender una prenda entera");
    }

    @Test
    void con_reintegro_total_no_hay_merma_ni_perdida() {
        ParametrosModelo sinMerma = new ParametrosModelo(1_000, 0.08, 0.85, 5, 1.0,
                BigDecimal.valueOf(85_000), 0.35);

        ResumenFinanciero resumen = modelo.resumir(modelo.proyectar(sinMerma, 30), sinMerma);

        assertEquals(0, BigDecimal.ZERO.compareTo(resumen.perdidaPorMerma()));
    }

    @Test
    void rechaza_parametros_fuera_de_rango() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosModelo(1_000, 1.5, 0.85, 5, 0.9, BigDecimal.TEN, 0.35));
    }
}
