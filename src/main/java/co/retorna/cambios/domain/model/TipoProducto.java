package co.retorna.cambios.domain.model;

/** Distincion que usan las politicas de ventana: prendas y calzado no vencen igual. */
public enum TipoProducto {
    PRENDA, CALZADO;

    public static TipoProducto desde(String valor) {
        return valueOf(valor.toUpperCase());
    }

    public String etiqueta() {
        return name().toLowerCase();
    }
}
