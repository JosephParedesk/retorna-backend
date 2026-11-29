package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;

/**
 * R26: la falta de stock no rechaza la solicitud, cambia lo que se le puede
 * ofrecer al cliente.
 */
public final class CondicionStockTalla implements CondicionAprobacion {

    @Override
    public String id() {
        return "R26";
    }

    @Override
    public String descripcion() {
        return "Sin stock en la talla destino se ofrece nota credito u otra referencia";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        if (solicitud.varianteDestino() == null) {
            return aprobacion.anotando(this, "devolucion sin talla destino: no aplica verificacion de stock");
        }
        if (solicitud.varianteDestino().hayStock()) {
            return aprobacion.anotando(this, "talla " + solicitud.varianteDestino().talla()
                    + " con stock disponible: cambio confirmado");
        }
        return aprobacion.anotando(this, "sin stock en la talla " + solicitud.varianteDestino().talla()
                + ": se ofrece nota credito o cambio a otra referencia");
    }
}
