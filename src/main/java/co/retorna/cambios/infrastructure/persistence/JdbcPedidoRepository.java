package co.retorna.cambios.infrastructure.persistence;

import co.retorna.cambios.application.RecursoNoEncontrado;
import co.retorna.cambios.domain.model.ItemPedido;
import co.retorna.cambios.domain.model.NuevoPedido;
import co.retorna.cambios.domain.model.Pedido;
import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.Variante;
import co.retorna.cambios.domain.port.CatalogoRepository;
import co.retorna.cambios.domain.port.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcPedidoRepository implements PedidoRepository {

    private final JdbcClient jdbc;
    private final CatalogoRepository catalogo;

    public JdbcPedidoRepository(JdbcClient jdbc, CatalogoRepository catalogo) {
        this.jdbc = jdbc;
        this.catalogo = catalogo;
    }

    @Override
    @Transactional
    public Pedido registrar(NuevoPedido nuevo) {
        String clienteId = clienteId(nuevo.clienteEmail());
        Map<String, Producto> productosPorVariante = indicePorVariante();
        String pedidoId = UUID.randomUUID().toString();

        jdbc.sql("INSERT INTO pedido (id, cliente_id, fecha_pedido, canal) VALUES (?, ?, ?, ?)")
                .params(pedidoId, clienteId, nuevo.fecha(), nuevo.canal())
                .update();

        List<ItemPedido> items = new ArrayList<>();
        for (NuevoPedido.Linea linea : nuevo.lineas()) {
            Producto producto = productosPorVariante.get(linea.varianteId());
            if (producto == null) {
                throw new RecursoNoEncontrado("no existe la variante " + linea.varianteId());
            }
            String itemId = UUID.randomUUID().toString();
            // El precio se congela al comprar: el catalogo puede cambiar despues.
            BigDecimal precio = producto.precio();

            jdbc.sql("INSERT INTO item_pedido (id, pedido_id, variante_id, cantidad, precio) VALUES (?, ?, ?, ?, ?)")
                    .params(itemId, pedidoId, linea.varianteId(), linea.cantidad(), precio)
                    .update();
            items.add(new ItemPedido(itemId, producto, varianteDe(producto, linea.varianteId()),
                    linea.cantidad(), precio, 0));
        }

        return new Pedido(pedidoId, clienteId, nuevo.fecha(), nuevo.canal(), List.copyOf(items));
    }

    @Override
    public List<Pedido> listarPorCliente(String clienteEmail) {
        return armar(jdbc.sql("""
                        SELECT p.id, p.cliente_id, p.fecha_pedido, p.canal
                          FROM pedido p
                          JOIN cliente c ON c.id = p.cliente_id
                         WHERE c.email = ?
                         ORDER BY p.fecha_pedido DESC, p.id DESC""")
                .param(clienteEmail)
                .query(JdbcPedidoRepository::cabecera)
                .list());
    }

    @Override
    public Optional<Pedido> buscarPorItem(String itemPedidoId) {
        return armar(jdbc.sql("""
                        SELECT p.id, p.cliente_id, p.fecha_pedido, p.canal
                          FROM pedido p
                          JOIN item_pedido i ON i.pedido_id = p.id
                         WHERE i.id = ?""")
                .param(itemPedidoId)
                .query(JdbcPedidoRepository::cabecera)
                .list()).stream().findFirst();
    }

    private List<Pedido> armar(List<Cabecera> cabeceras) {
        if (cabeceras.isEmpty()) {
            return List.of();
        }
        Map<String, List<ItemPedido>> items = itemsDe(cabeceras.stream().map(Cabecera::id).toList());
        return cabeceras.stream()
                .map(c -> new Pedido(c.id(), c.clienteId(), c.fecha(), c.canal(),
                        items.getOrDefault(c.id(), List.of())))
                .toList();
    }

    /**
     * Los cambios previos no se guardan en una columna: se cuentan las
     * solicitudes ya aprobadas del item, que es lo que distingue R07 de R21.
     */
    private Map<String, List<ItemPedido>> itemsDe(List<String> pedidoIds) {
        Map<String, Producto> productosPorVariante = indicePorVariante();
        String marcadores = pedidoIds.stream().map(id -> "?").collect(Collectors.joining(", "));

        List<FilaItem> filas = jdbc.sql("""
                        SELECT i.pedido_id, i.id, i.variante_id, i.cantidad, i.precio,
                               (SELECT COUNT(*) FROM solicitud_cambio s
                                 WHERE s.item_pedido_id = i.id AND s.aprobada) AS cambios_previos
                          FROM item_pedido i
                         WHERE i.pedido_id IN (%s)
                         ORDER BY i.id""".formatted(marcadores))
                .params(pedidoIds)
                .query((fila, numero) -> new FilaItem(fila.getString("pedido_id"), fila.getString("id"),
                        fila.getString("variante_id"), fila.getInt("cantidad"),
                        fila.getBigDecimal("precio"), fila.getInt("cambios_previos")))
                .list();

        return filas.stream().collect(Collectors.groupingBy(FilaItem::pedidoId, LinkedHashMap::new,
                Collectors.mapping(fila -> {
                    Producto producto = productosPorVariante.get(fila.varianteId());
                    return new ItemPedido(fila.id(), producto, varianteDe(producto, fila.varianteId()),
                            fila.cantidad(), fila.precio(), fila.cambiosPrevios());
                }, Collectors.toList())));
    }

    private Map<String, Producto> indicePorVariante() {
        Map<String, Producto> indice = new LinkedHashMap<>();
        catalogo.listar().forEach(producto ->
                producto.variantes().forEach(variante -> indice.put(variante.id(), producto)));
        return indice;
    }

    private static Variante varianteDe(Producto producto, String varianteId) {
        return producto.variantes().stream()
                .filter(v -> v.id().equals(varianteId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontrado("no existe la variante " + varianteId));
    }

    private String clienteId(String email) {
        return jdbc.sql("SELECT id FROM cliente WHERE email = ?")
                .param(email)
                .query(String.class)
                .optional()
                .orElseThrow(() -> new RecursoNoEncontrado("no existe el cliente " + email));
    }

    private static Cabecera cabecera(java.sql.ResultSet fila, int numero) throws java.sql.SQLException {
        return new Cabecera(fila.getString("id"), fila.getString("cliente_id"),
                fila.getObject("fecha_pedido", LocalDate.class), fila.getString("canal"));
    }

    private record Cabecera(String id, String clienteId, LocalDate fecha, String canal) {
    }

    private record FilaItem(String pedidoId, String id, String varianteId, int cantidad,
                            BigDecimal precio, int cambiosPrevios) {
    }
}
