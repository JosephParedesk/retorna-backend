package co.retorna.cambios.web.dto;

import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.Variante;
import java.math.BigDecimal;
import java.util.List;

public record ProductoDto(
        String id,
        String referencia,
        String nombre,
        String tipo,
        String categoria,
        String genero,
        BigDecimal precio,
        BigDecimal precioOriginal,
        String imagenUrl,
        boolean promocional,
        List<VarianteDto> variantes) {

    public static ProductoDto de(Producto producto) {
        return new ProductoDto(producto.id(), producto.referencia(), producto.nombre(),
                producto.tipo().etiqueta(), producto.categoria(), producto.genero(),
                producto.precio(), producto.precioOriginal(), producto.imagenUrl(),
                producto.promocional(), producto.variantes().stream().map(VarianteDto::de).toList());
    }

    public record VarianteDto(String id, String talla, String color, int stock) {

        static VarianteDto de(Variante variante) {
            return new VarianteDto(variante.id(), variante.talla(), variante.color(), variante.stock());
        }
    }
}
