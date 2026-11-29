package co.retorna.cambios.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record Pedido(String id, String clienteId, LocalDate fecha, String canal, List<ItemPedido> items) {

    public BigDecimal total() {
        return items.stream()
                .map(item -> item.precio().multiply(BigDecimal.valueOf(item.cantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
