package co.retorna.cambios.domain.modelo;

import co.retorna.cambios.domain.reglas.PoliticaCambios;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo multicompartimento de la seccion 3.2, resuelto por diferencias finitas
 * con paso de un dia.
 *
 * <pre>
 *   A(t)   = e * tau * S(t - L)
 *   D(t+1) = D(t) - S(t) + rho * Q(t) + R(t)
 *   P(t+1) = P(t) + S(t) - A(t) - E(t)
 *   T(t+1) = T(t) + A(t) - G(t)
 *   Q(t+1) = G(t)
 *   M(t+1) = M(t) + (1 - rho) * Q(t)
 * </pre>
 *
 * <p>Supuestos de cierre que el documento no fija: la reposicion R(t) iguala las
 * ventas del dia (inventario objetivo estable), el vencimiento E(t) saca del
 * poder del cliente las unidades de la cohorte que no solicitaron cambio, y la
 * recepcion G(t) llega dos dias despues de la aprobacion.
 */
public final class ModeloDinamico {

    private static final int DIAS_EN_TRANSITO = 2;
    private static final int INVENTARIO_INICIAL_EN_DIAS = 5;

    public ProyeccionFlujo proyectar(ParametrosModelo p, int dias) {
        if (dias < 1) {
            throw new IllegalArgumentException("el horizonte debe ser de al menos un dia");
        }
        List<Double> vendible = nuevaSerie((double) INVENTARIO_INICIAL_EN_DIAS * p.ventasDiarias());
        List<Double> conCliente = nuevaSerie(0);
        List<Double> transito = nuevaSerie(0);
        List<Double> inspeccion = nuevaSerie(0);
        List<Double> merma = nuevaSerie(0);
        List<Double> aprobadas = nuevaSerie(0);
        List<Double> ventas = nuevaSerie(p.ventasDiarias());

        for (int t = 0; t < dias; t++) {
            double ventasHoy = p.ventasDiarias();
            double ventasConDesfase = t - p.diasDesfase() >= 0 ? ventas.get(t - p.diasDesfase()) : 0;
            double aprobadasHoy = p.tasaElegibilidad() * p.tasaSolicitud() * ventasConDesfase;
            double vencenHoy = ventasConDesfase * (1 - p.tasaSolicitud());
            double recibidasHoy = t - DIAS_EN_TRANSITO >= 0 ? aprobadas.get(t - DIAS_EN_TRANSITO) : 0;
            double reposicionHoy = ventasHoy;

            vendible.add(noNegativo(vendible.get(t) - ventasHoy
                    + p.proporcionReintegro() * inspeccion.get(t) + reposicionHoy));
            conCliente.add(noNegativo(conCliente.get(t) + ventasHoy - aprobadasHoy - vencenHoy));
            transito.add(noNegativo(transito.get(t) + aprobadasHoy - recibidasHoy));
            inspeccion.add(noNegativo(recibidasHoy));
            merma.add(noNegativo(merma.get(t) + (1 - p.proporcionReintegro()) * inspeccion.get(t)));
            aprobadas.add(aprobadasHoy);
            ventas.add(ventasHoy);
        }

        return new ProyeccionFlujo(dias, List.copyOf(vendible), List.copyOf(conCliente),
                List.copyOf(transito), List.copyOf(inspeccion), List.copyOf(merma),
                List.copyOf(aprobadas), List.copyOf(ventas));
    }

    public ResumenFinanciero resumir(ProyeccionFlujo proyeccion, ParametrosModelo p) {
        double totalAprobadas = sumar(proyeccion.solicitudesAprobadas());
        double totalInspeccionadas = sumar(proyeccion.enInspeccion());

        BigDecimal costoLogistica = PoliticaCambios.COSTO_TOTAL_CAMBIO
                .multiply(BigDecimal.valueOf(totalAprobadas));
        BigDecimal perdidaMerma = p.valorPrenda()
                .multiply(BigDecimal.valueOf((1 - p.proporcionReintegro()) * totalInspeccionadas));
        BigDecimal costoPrimerCambio = PoliticaCambios.COSTO_RECOGIDA
                .multiply(BigDecimal.valueOf(totalAprobadas));

        // m * dS >= suma A(t) * f(recogida). dS se expresa en unidades, asi que el
        // divisor es el margen que deja una unidad (m * v), no la tasa de margen:
        // dividir por m sola daria pesos de venta, no unidades.
        BigDecimal margenPorUnidad = p.valorPrenda().multiply(BigDecimal.valueOf(p.margenGanancia()));
        double ventasIncrementales = margenPorUnidad.signum() == 0
                ? Double.POSITIVE_INFINITY
                : costoPrimerCambio.doubleValue() / margenPorUnidad.doubleValue();

        return new ResumenFinanciero(totalAprobadas,
                redondear(costoLogistica), redondear(perdidaMerma),
                redondear(costoLogistica.add(perdidaMerma)), redondear(costoPrimerCambio),
                ventasIncrementales);
    }

    private static List<Double> nuevaSerie(double valorInicial) {
        List<Double> serie = new ArrayList<>();
        serie.add(valorInicial);
        return serie;
    }

    private static double noNegativo(double valor) {
        return Math.max(0, valor);
    }

    private static double sumar(List<Double> serie) {
        return serie.stream().mapToDouble(Double::doubleValue).sum();
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(0, RoundingMode.HALF_UP);
    }
}
