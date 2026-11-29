package co.retorna.cambios.domain.reglas;

/**
 * Regla que no rechaza, sino que fija las condiciones de una solicitud ya
 * aprobada: costo de envio, modalidad disponible, diferencia de valor o stock.
 */
public interface CondicionAprobacion {

    /** Identificador de la regla en la Tabla 3 del documento (R01..R30). */
    String id();

    String descripcion();

    Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion);
}
