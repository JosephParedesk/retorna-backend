package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/**
 * R11: lo comprado en dia sin IVA solo se cambia por la misma referencia y el
 * mismo valor, para que el beneficio tributario no se traslade a otro articulo.
 */
public final class ReglaDiaSinIva implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R11";
    }

    @Override
    public String descripcion() {
        return "Compra en dia sin IVA: solo cambio por la misma referencia y el mismo valor";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        if (!solicitud.diaSinIva() || (solicitud.mismaReferencia() && solicitud.mismoValor())) {
            return Optional.empty();
        }
        return Optional.of("compra de dia sin IVA: solo se admite cambio por la misma referencia y valor");
    }
}
