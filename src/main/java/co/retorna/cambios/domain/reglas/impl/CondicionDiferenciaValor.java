package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.reglas.Aprobacion;
import co.retorna.cambios.domain.reglas.CondicionAprobacion;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import java.math.BigDecimal;

/**
 * R23 / R24 / R25: misma referencia y mismo valor no mueve dinero; hacia abajo
 * genera nota credito y hacia arriba se cobra la diferencia antes del despacho.
 */
public final class CondicionDiferenciaValor implements CondicionAprobacion {

    @Override
    public String id() {
        return "R23";
    }

    @Override
    public String descripcion() {
        return "Diferencia de valor: nota credito a favor o cobro antes del despacho";
    }

    @Override
    public Aprobacion aplicar(ContextoSolicitud solicitud, Aprobacion aprobacion) {
        BigDecimal diferencia = solicitud.valorDestino().subtract(solicitud.valorOrigen());
        int signo = diferencia.signum();
        if (signo == 0) {
            return aprobacion.anotando(this, "mismo valor: cambio sin diferencia de pago");
        }
        if (signo < 0) {
            return aprobacion.anotando(this, "saldo a favor del cliente: nota credito por $"
                    + diferencia.abs().toBigInteger());
        }
        return aprobacion.anotando(this, "diferencia a cargo del cliente: $"
                + diferencia.toBigInteger() + " antes del despacho");
    }
}
