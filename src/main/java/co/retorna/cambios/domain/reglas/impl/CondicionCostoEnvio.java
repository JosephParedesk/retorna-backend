package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import java.math.BigDecimal;

/**
 * R07 / R13 / R14 / R21: el primer cambio del item no le cuesta al cliente; a
 * partir del segundo paga la tarifa de la modalidad que quede vigente.
 */
public final class CondicionCostoEnvio implements CondicionAprobacion {

    @Override
    public String id() {
        return "R07";
    }

    @Override
    public String descripcion() {
        return "Primer cambio sin costo de envio; reincidente paga la tarifa de su modalidad";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        if (solicitud.cambiosPrevios() == 0) {
            return aprobacion.conCosto(BigDecimal.ZERO)
                    .anotando(this, "primer cambio del item: envio sin costo");
        }
        BigDecimal costo = aprobacion.modalidad().costo();
        return aprobacion.conCosto(costo)
                .anotando(this, "cambio reincidente (" + solicitud.cambiosPrevios()
                        + " previo(s)): envio estandar por " + aprobacion.modalidad().etiqueta()
                        + " de $" + costo.toBigInteger());
    }
}
