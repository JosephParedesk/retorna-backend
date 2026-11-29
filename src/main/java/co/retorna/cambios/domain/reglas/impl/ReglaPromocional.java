package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/**
 * R08 / R19: lo promocional o de obsequio solo vuelve por garantia. R22 deja
 * pasar el defecto de fabrica precisamente por esta puerta.
 */
public final class ReglaPromocional implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R08";
    }

    @Override
    public String descripcion() {
        return "Articulo promocional u obsequio: solo procede por garantia";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        return solicitud.promocional() && !solicitud.motivo().esGarantia()
                ? Optional.of("articulo promocional u obsequio sin motivo de garantia")
                : Optional.empty();
    }
}
