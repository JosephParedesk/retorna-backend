package co.retorna.cambios.web.dto;

import co.retorna.cambios.application.ConsultarPedidos.PedidoConSolicitudes;
import co.retorna.cambios.domain.model.ItemPedido;
import co.retorna.cambios.domain.model.Pedido;
import co.retorna.cambios.domain.model.SolicitudCambio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record PedidoDto(
        String id,
        LocalDate fecha,
        String canal,
        BigDecimal total,
        List<ItemDto> items) {

    public static PedidoDto de(Pedido pedido) {
        return de(new PedidoConSolicitudes(pedido, List.of()));
    }

    public static PedidoDto de(PedidoConSolicitudes consultado) {
        Map<String, List<SolicitudCambio>> porItem = consultado.solicitudes().stream()
                .collect(Collectors.groupingBy(SolicitudCambio::itemPedidoId));
        Pedido pedido = consultado.pedido();
        return new PedidoDto(pedido.id(), pedido.fecha(), pedido.canal(), pedido.total(),
                pedido.items().stream()
                        .map(item -> ItemDto.de(item, porItem.getOrDefault(item.id(), List.of())))
                        .toList());
    }

    public record ItemDto(
            String id,
            ProductoDto producto,
            String varianteId,
            String talla,
            String color,
            int cantidad,
            BigDecimal precio,
            int cambiosPrevios,
            List<SolicitudDto> solicitudes) {

        static ItemDto de(ItemPedido item, List<SolicitudCambio> solicitudes) {
            return new ItemDto(item.id(), ProductoDto.de(item.producto()), item.variante().id(),
                    item.variante().talla(), item.variante().color(), item.cantidad(), item.precio(),
                    item.cambiosPrevios(), solicitudes.stream().map(SolicitudDto::de).toList());
        }
    }
}
