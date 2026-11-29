package co.retorna.cambios.domain.model;

/** R30: lo que la bodega concluye tras revisar fisicamente la unidad. */
public enum ResultadoInspeccion {
    VENDIBLE, MERMA;

    public static ResultadoInspeccion desde(String valor) {
        return valueOf(valor.toUpperCase());
    }

    public String etiqueta() {
        return name().toLowerCase();
    }

    /** El movimiento de inventario que genera la inspeccion. */
    public String tipoMovimiento() {
        return this == VENDIBLE ? "reintegro" : "merma";
    }
}
