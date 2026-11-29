package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/** R09 / R20: una prenda personalizada no se puede revender, no admite cambio. */
public final class ReglaPersonalizacion implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R09";
    }

    @Override
    public String descripcion() {
        return "Las prendas personalizadas no admiten cambio ni devolucion";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        return solicitud.personalizada()
                ? Optional.of("la prenda es personalizada")
                : Optional.empty();
    }
}
