package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.NuevoPedido;
import co.retorna.cambios.domain.model.Pedido;
import co.retorna.cambios.domain.port.PedidoRepository;

public class RegistrarPedido {

    private final PedidoRepository pedidos;

    public RegistrarPedido(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    public Pedido ejecutar(NuevoPedido nuevo) {
        return pedidos.registrar(nuevo);
    }
}
