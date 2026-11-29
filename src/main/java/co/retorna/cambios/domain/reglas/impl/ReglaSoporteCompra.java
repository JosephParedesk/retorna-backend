package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/** R06 / R16: factura o certificado de cambio; no hay tercera opcion. */
public final class ReglaSoporteCompra implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R06";
    }

    @Override
    public String descripcion() {
        return "Debe presentarse factura o certificado de cambio";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        return solicitud.soporte().esValido()
                ? Optional.empty()
                : Optional.of("no cuenta con factura ni certificado de cambio");
    }
}
