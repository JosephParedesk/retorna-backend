package co.retorna.cambios.domain.port;

import co.retorna.cambios.domain.model.NuevoPedido;
import co.retorna.cambios.domain.model.Pedido;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository {

    Pedido registrar(NuevoPedido nuevo);

    List<Pedido> listarPorCliente(String clienteEmail);

    /** El pedido que contiene el item, con su fecha y canal: de ahi salen R01 y R10. */
    Optional<Pedido> buscarPorItem(String itemPedidoId);
}
