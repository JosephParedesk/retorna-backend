package co.retorna.cambios.domain.reglas;

import java.util.Optional;

/**
 * Condicion que una solicitud debe superar para ser procedente. Es el punto de
 * extension del motor: agregar una politica nueva es agregar una clase, no
 * tocar el motor ni los casos de uso.
 */
public interface ReglaElegibilidad {

    /** Identificador de la regla en la Tabla 3 del documento (R01..R30). */
    String id();

    String descripcion();

    /**
     * @return vacio si la solicitud supera la regla; si no, el motivo del rechazo
     *         redactado para el cliente.
     */
    Optional<String> aplica(ContextoSolicitud solicitud);
}
