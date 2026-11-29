package co.retorna.cambios.domain.model;

/** Combinacion talla/color de una referencia; es lo que realmente se vende. */
public record Variante(String id, String talla, String color, int stock) {

    /** R26: sin stock en la talla destino se ofrece nota credito u otra referencia. */
    public boolean hayStock() {
        return stock > 0;
    }
}
