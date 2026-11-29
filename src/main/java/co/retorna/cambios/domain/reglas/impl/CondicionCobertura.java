package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.PoliticaCambios;

/**
 * R12 / R27: la recogida en tienda en 24 h existe solo donde hay red propia.
 * Fuera de esas ciudades la solicitud se degrada a domicilio antes de que se
 * calcule el costo, no despues.
 */
public final class CondicionCobertura implements CondicionAprobacion {

    @Override
    public String id() {
        return "R12";
    }

    @Override
    public String descripcion() {
        return "Recogida en tienda en 24 h solo en ciudades con red propia";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        if (PoliticaCambios.ciudadTieneTienda(solicitud.ciudad())) {
            return aprobacion.anotando(this, "ciudad con cobertura: recogida en tienda disponible en 24 h");
        }
        return aprobacion
                .conModalidad(Modalidad.DOMICILIO)
                .anotando(this, "ciudad sin cobertura: solo disponible envio a domicilio");
    }
}
