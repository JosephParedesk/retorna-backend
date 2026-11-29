package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;

/** R10: lo comprado en tienda fisica se reintegra en especie, no en dinero. */
public final class CondicionCanalCompra implements CondicionAprobacion {

    private static final String CANAL_PRESENCIAL = "tienda";

    @Override
    public String id() {
        return "R10";
    }

    @Override
    public String descripcion() {
        return "Compra presencial: reintegro en especie, sin devolucion de dinero";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        return CANAL_PRESENCIAL.equalsIgnoreCase(solicitud.canalCompra())
                ? aprobacion.anotando(this, "compra presencial: el reintegro se hace en especie")
                : aprobacion.anotando(this, "compra en linea: aplica devolucion de dinero o cambio");
    }
}
