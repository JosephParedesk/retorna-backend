package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.PoliticaCambios;

/**
 * Seccion 3.5: C(u) = recogida + despacho + inspeccion + reacondicionamiento.
 * No es una politica publicada sino el costo que Lumbre asume por cada cambio
 * aprobado; se anota para que quede en la traza y alimente los indicadores.
 */
public final class CondicionCostoOperativo implements CondicionAprobacion {

    @Override
    public String id() {
        return "C(u)";
    }

    @Override
    public String descripcion() {
        return "Costo interno del cambio: recogida, despacho, inspeccion y reacondicionamiento";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        return aprobacion.anotando(this, "costo logistico interno estimado: $"
                + PoliticaCambios.COSTO_TOTAL_CAMBIO.toBigInteger());
    }
}
