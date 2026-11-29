package co.retorna.cambios.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record Producto(
        String id,
        String referencia,
        String nombre,
        TipoProducto tipo,
        String categoria,
        String genero,
        BigDecimal precio,
        BigDecimal precioOriginal,
        String imagenUrl,
        boolean promocional,
        boolean personalizada,
        List<Variante> variantes) {
}
