package co.retorna.cambios.infrastructure.persistence;

import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.TipoProducto;
import co.retorna.cambios.domain.model.Variante;
import co.retorna.cambios.domain.port.CatalogoRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCatalogoRepository implements CatalogoRepository {

    /** Las tallas se ordenan como se usan, no como las ordena el alfabeto. */
    private static final String ORDEN_TALLAS =
            "FIELD(talla, 'XS', 'S', 'M', 'L', 'XL', '28', '30', '32', '34', '36')";

    private final JdbcClient jdbc;

    public JdbcCatalogoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Producto> listar() {
        Map<String, List<Variante>> variantes = variantesPorProducto();
        return jdbc.sql("SELECT * FROM producto ORDER BY referencia")
                .query((fila, numero) -> producto(fila, variantes))
                .list();
    }

    @Override
    public Optional<Producto> buscarPorVariante(String varianteId) {
        Optional<String> productoId = jdbc.sql("SELECT producto_id FROM variante WHERE id = ?")
                .param(varianteId)
                .query(String.class)
                .optional();
        if (productoId.isEmpty()) {
            return Optional.empty();
        }
        Map<String, List<Variante>> variantes = variantesPorProducto();
        return jdbc.sql("SELECT * FROM producto WHERE id = ?")
                .param(productoId.get())
                .query((fila, numero) -> producto(fila, variantes))
                .optional();
    }

    /**
     * Todas las variantes de una vez: son un centenar de filas y evita la
     * consulta por producto que convertiria un listado en veinte viajes.
     */
    private Map<String, List<Variante>> variantesPorProducto() {
        record Fila(String productoId, Variante variante) {
        }
        return jdbc.sql("SELECT * FROM variante ORDER BY " + ORDEN_TALLAS)
                .query((fila, numero) -> new Fila(fila.getString("producto_id"),
                        new Variante(fila.getString("id"), fila.getString("talla"),
                                fila.getString("color"), fila.getInt("stock"))))
                .list().stream()
                .collect(Collectors.groupingBy(Fila::productoId,
                        Collectors.mapping(Fila::variante, Collectors.toList())));
    }

    private static Producto producto(java.sql.ResultSet fila, Map<String, List<Variante>> variantes)
            throws java.sql.SQLException {
        String id = fila.getString("id");
        return new Producto(id,
                fila.getString("referencia"),
                fila.getString("nombre"),
                TipoProducto.desde(fila.getString("tipo")),
                fila.getString("categoria"),
                fila.getString("genero"),
                fila.getBigDecimal("precio"),
                fila.getBigDecimal("precio_original"),
                fila.getString("imagen_url"),
                fila.getBoolean("promocional"),
                fila.getBoolean("personalizada"),
                variantes.getOrDefault(id, List.of()));
    }
}
