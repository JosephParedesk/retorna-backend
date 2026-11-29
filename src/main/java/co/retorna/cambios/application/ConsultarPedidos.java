package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.Pedido;
import co.retorna.cambios.domain.model.SolicitudCambio;
import co.retorna.cambios.domain.port.PedidoRepository;
import co.retorna.cambios.domain.port.SolicitudRepository;
import java.util.List;

/** Los pedidos de un cliente junto con las solicitudes que ya generaron. */
public class ConsultarPedidos {

    private final PedidoRepository pedidos;
    private final SolicitudRepository solicitudes;

    public ConsultarPedidos(PedidoRepository pedidos, SolicitudRepository solicitudes) {
        this.pedidos = pedidos;
        this.solicitudes = solicitudes;
    }

    public List<PedidoConSolicitudes> ejecutar(String clienteEmail) {
        return pedidos.listarPorCliente(clienteEmail).stream()
                .map(pedido -> new PedidoConSolicitudes(pedido, solicitudes.listarPorPedido(pedido.id())))
                .toList();
    }

    public record PedidoConSolicitudes(Pedido pedido, List<SolicitudCambio> solicitudes) {
    }
}
