package co.retorna.cambios.domain.model;

import java.math.BigDecimal;

/** R13/R14: costos de envio publicados por Lumbre. */
public enum Modalidad {
    DOMICILIO(7_000),
    RECOGIDA_TIENDA(5_000);

    private final BigDecimal costo;

    Modalidad(int costo) {
        this.costo = BigDecimal.valueOf(costo);
    }

    public static Modalidad desde(String valor) {
        return valueOf(valor.toUpperCase());
    }

    public String etiqueta() {
        return name().toLowerCase();
    }

    public BigDecimal costo() {
        return costo;
    }
}
