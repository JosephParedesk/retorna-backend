package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/** R04 / R17: la prenda debe volver sin uso. */
public final class ReglaEstadoPrenda implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R04";
    }

    @Override
    public String descripcion() {
        return "La prenda debe estar sin uso";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        return solicitud.sinUso()
                ? Optional.empty()
                : Optional.of("la prenda no esta en estado sin uso");
    }
}
