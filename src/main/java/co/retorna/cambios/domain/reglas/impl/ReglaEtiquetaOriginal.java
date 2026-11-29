package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/** R05 / R18: sin la etiqueta original la unidad no se puede reintegrar. */
public final class ReglaEtiquetaOriginal implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R05";
    }

    @Override
    public String descripcion() {
        return "La prenda debe conservar la etiqueta original";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        return solicitud.etiquetaOriginal()
                ? Optional.empty()
                : Optional.of("no conserva la etiqueta original");
    }
}
