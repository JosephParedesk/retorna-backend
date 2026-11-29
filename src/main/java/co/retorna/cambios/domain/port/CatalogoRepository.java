package co.retorna.cambios.domain.port;

import co.retorna.cambios.domain.model.Producto;
import java.util.List;
import java.util.Optional;

/** Puerto de salida hacia el catalogo persistido. */
public interface CatalogoRepository {

    List<Producto> listar();

    /** Devuelve el producto dueno de la variante, con todas sus tallas cargadas. */
    Optional<Producto> buscarPorVariante(String varianteId);
}
