package co.retorna.cambios.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Intencion de compra, antes de existir en la base.
 *
 * <p>La fecha es explicita a proposito: el cronometro de la ventana de cambio
 * corre desde ella, y poder registrar un pedido con fecha pasada es lo que
 * permite ejercitar las reglas de vencimiento contra datos reales en vez de
 * simular los dias transcurridos.
 */
public record NuevoPedido(String clienteEmail, LocalDate fecha, String canal, List<Linea> lineas) {

    public record Linea(String varianteId, int cantidad) {
    }

    public NuevoPedido {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("un pedido necesita al menos una linea");
        }
        if (lineas.stream().anyMatch(linea -> linea.cantidad() <= 0)) {
            throw new IllegalArgumentException("la cantidad de cada linea debe ser mayor que cero");
        }
    }
}
