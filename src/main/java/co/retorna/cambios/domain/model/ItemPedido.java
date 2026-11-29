package co.retorna.cambios.domain.model;

import java.math.BigDecimal;

/**
 * Linea de un pedido. {@code cambiosPrevios} se deriva contando solicitudes ya
 * aprobadas sobre este mismo item: es lo que separa R07 (primer cambio sin
 * costo) de R21 (reincidente paga envio estandar).
 */
public record ItemPedido(
        String id,
        Producto producto,
        Variante variante,
        int cantidad,
        BigDecimal precio,
        int cambiosPrevios) {
}
