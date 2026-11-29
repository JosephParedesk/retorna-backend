package co.retorna.cambios.domain.model;

public enum EstadoSolicitud {
    APROBADA, RECHAZADA, EN_TRANSITO, INSPECCIONADA;

    public String etiqueta() {
        return name().toLowerCase();
    }
}
