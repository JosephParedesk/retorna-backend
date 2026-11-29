package co.retorna.cambios.domain.model;

public enum MotivoCambio {
    TALLA, NO_ME_GUSTO, DEFECTO, GARANTIA;

    public static MotivoCambio desde(String valor) {
        return valueOf(valor.toUpperCase());
    }

    public String etiqueta() {
        return name().toLowerCase();
    }

    /** R22: la garantia por defecto de fabrica no esta sujeta a la ventana. */
    public boolean esGarantia() {
        return this == GARANTIA || this == DEFECTO;
    }
}
