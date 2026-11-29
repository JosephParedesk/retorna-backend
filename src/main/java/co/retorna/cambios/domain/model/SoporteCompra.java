package co.retorna.cambios.domain.model;

/** R06/R16: sin factura ni certificado de cambio la solicitud no procede. */
public enum SoporteCompra {
    FACTURA, CERTIFICADO, NINGUNO;

    public static SoporteCompra desde(String valor) {
        return valueOf(valor.toUpperCase());
    }

    public String etiqueta() {
        return name().toLowerCase();
    }

    public boolean esValido() {
        return this != NINGUNO;
    }
}
