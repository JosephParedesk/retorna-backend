package co.retorna.cambios.domain.modelo;

import java.util.List;

/**
 * Series diarias de los cinco compartimentos de la seccion 3.1. Cada lista
 * tiene {@code dias + 1} elementos: el estado inicial y el de cada dia.
 */
public record ProyeccionFlujo(
        int dias,
        List<Double> inventarioVendible,
        List<Double> enPoderDelCliente,
        List<Double> enTransitoInverso,
        List<Double> enInspeccion,
        List<Double> merma,
        List<Double> solicitudesAprobadas,
        List<Double> ventas) {
}
